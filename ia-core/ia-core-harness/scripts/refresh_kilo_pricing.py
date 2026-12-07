#!/usr/bin/env python3
"""Refresh only Kilo's free-model entry in the global Alethe price file."""

import json
import os
import sys
import tempfile
from datetime import datetime, timezone
from decimal import Decimal, InvalidOperation
from pathlib import Path
from typing import Mapping
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen


CATALOG_URL = "https://ai-gateway.kilo.ai/api/v1/models"
MODEL_ID = "kilo-auto/free"
PRICE_KEY = "kilo/kilo-auto/free"
PRICE_FILE_NAME = "alethe-prices.json"
PER_MILLION = 1_000_000
REQUEST_TIMEOUT_SECONDS = 30


class PriceRefreshError(Exception):
    """Raised when the catalog or existing Alethe price file is invalid."""


def _expand_user_path(value: str, home: Path) -> Path:
    if value == "~":
        return home
    if value.startswith("~/"):
        return home / value[2:]
    return Path(value)


def resolve_price_file(
    environ: Mapping[str, str] | None = None,
    *,
    home: Path | None = None,
) -> Path:
    """Resolve the Alethe price file using override, XDG, then home defaults."""
    environment = os.environ if environ is None else environ
    user_home = Path.home() if home is None else Path(home)

    override = environment.get("ALETHE_CONFIG_DIR")
    if override is not None:
        if not override.strip():
            raise PriceRefreshError("ALETHE_CONFIG_DIR is set but empty")
        config_dir = _expand_user_path(override, user_home)
    else:
        xdg_config_home = environment.get("XDG_CONFIG_HOME")
        if xdg_config_home:
            config_dir = _expand_user_path(xdg_config_home, user_home) / "alethe"
        else:
            config_dir = user_home / ".config" / "alethe"

    return config_dir / PRICE_FILE_NAME


def _per_million(per_token_price: int | float | Decimal) -> int | float:
    if isinstance(per_token_price, bool) or not isinstance(
        per_token_price, (int, float, Decimal)
    ):
        raise PriceRefreshError("catalog pricing values must be numeric")

    try:
        decimal_price = Decimal(str(per_token_price))
    except InvalidOperation as error:
        raise PriceRefreshError(
            "catalog pricing values must be finite numbers"
        ) from error
    if not decimal_price.is_finite():
        raise PriceRefreshError("catalog pricing values must be finite numbers")

    per_million = decimal_price * PER_MILLION
    if per_million == per_million.to_integral_value():
        return int(per_million)
    return float(per_million)


def _utc_today() -> str:
    return datetime.now(timezone.utc).date().isoformat()


def _fetch_catalog() -> object:
    request = Request(
        CATALOG_URL,
        headers={"Accept": "application/json"},
        method="GET",
    )
    try:
        with urlopen(request, timeout=REQUEST_TIMEOUT_SECONDS) as response:
            return json.load(response)
    except (
        HTTPError,
        URLError,
        TimeoutError,
        OSError,
        UnicodeDecodeError,
        json.JSONDecodeError,
    ) as error:
        raise PriceRefreshError(f"failed to fetch or parse Kilo catalog: {error}") from error


def _catalog_model(payload: object) -> dict[str, object]:
    if isinstance(payload, list):
        entries = payload
    elif isinstance(payload, dict):
        entries = payload.get("data")
        if entries is None:
            entries = payload.get("models")
    else:
        entries = None

    if not isinstance(entries, list):
        raise PriceRefreshError("Kilo catalog response has no models list")

    matches = [
        entry
        for entry in entries
        if isinstance(entry, dict) and entry.get("id") == MODEL_ID
    ]
    if len(matches) != 1:
        raise PriceRefreshError(
            f"Kilo catalog must contain exactly one entry with id {MODEL_ID}"
        )

    model = matches[0]
    if model.get("isFree") is not True:
        raise PriceRefreshError(f"catalog entry {MODEL_ID} is not marked isFree=true")

    pricing = model.get("pricing")
    if not isinstance(pricing, dict):
        raise PriceRefreshError(f"catalog entry {MODEL_ID} has invalid pricing")

    prices: dict[str, Decimal] = {}
    for label in ("prompt", "completion"):
        if label not in pricing:
            raise PriceRefreshError(f"catalog {label} pricing must be numeric zero")
        value = pricing[label]
        if isinstance(value, bool) or not isinstance(value, (int, float, str)):
            raise PriceRefreshError(f"catalog {label} pricing must be numeric zero")
        try:
            decimal_price = Decimal(str(value))
        except InvalidOperation as error:
            raise PriceRefreshError(
                f"catalog {label} pricing must be numeric zero"
            ) from error
        if not decimal_price.is_finite() or decimal_price != 0:
            raise PriceRefreshError(f"catalog {label} pricing must be numeric zero")
        prices[label] = decimal_price

    return {
        "input": _per_million(prices["prompt"]),
        "output": _per_million(prices["completion"]),
        "source": CATALOG_URL,
        "asOf": _utc_today(),
    }


def _read_price_file(path: Path) -> dict[str, object]:
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, UnicodeDecodeError, json.JSONDecodeError) as error:
        raise PriceRefreshError(f"cannot read existing Alethe price file {path}: {error}") from error

    if not isinstance(data, dict) or not isinstance(data.get("models"), dict):
        raise PriceRefreshError(
            f"existing Alethe price file {path} has invalid models object"
        )
    return data


def _write_price_file(path: Path, data: dict[str, object]) -> None:
    temporary_path: Path | None = None
    try:
        mode = path.stat().st_mode
        with tempfile.NamedTemporaryFile(
            mode="w",
            encoding="utf-8",
            dir=path.parent,
            prefix=f".{path.name}.",
            suffix=".tmp",
            delete=False,
        ) as temporary_file:
            temporary_path = Path(temporary_file.name)
            json.dump(data, temporary_file, indent=2)
            temporary_file.write("\n")
        temporary_path.chmod(mode & 0o777)
        os.replace(temporary_path, path)
    except OSError as error:
        raise PriceRefreshError(f"cannot update Alethe price file {path}: {error}") from error
    finally:
        if temporary_path is not None and temporary_path.exists():
            temporary_path.unlink()


def refresh_price_file(path: Path) -> None:
    """Fetch and validate Kilo's catalog before atomically updating its entry."""
    price_entry = _catalog_model(_fetch_catalog())
    price_data = _read_price_file(path)
    models = price_data["models"]
    if not isinstance(models, dict):
        raise PriceRefreshError(
            f"existing Alethe price file {path} has invalid models object"
        )
    models.pop(MODEL_ID, None)
    models[PRICE_KEY] = price_entry
    _write_price_file(path, price_data)


def main() -> int:
    try:
        price_file = resolve_price_file()
        refresh_price_file(price_file)
    except PriceRefreshError as error:
        print(f"Error: {error}", file=sys.stderr)
        return 1

    print(f"Updated {PRICE_KEY} pricing in {price_file}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())