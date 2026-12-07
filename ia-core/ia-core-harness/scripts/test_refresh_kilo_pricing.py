#!/usr/bin/env python3
"""Offline tests for refreshing Kilo's free-model price entry."""

import io
import json
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

from refresh_kilo_pricing import (
    CATALOG_URL,
    MODEL_ID,
    PriceRefreshError,
    _per_million,
    refresh_price_file,
    resolve_price_file,
)


class RefreshKiloPricingTest(unittest.TestCase):
    def setUp(self) -> None:
        self.temporary = tempfile.TemporaryDirectory(prefix="kilo-pricing-test-")
        self.addCleanup(self.temporary.cleanup)
        self.price_file = Path(self.temporary.name) / "alethe-prices.json"
        self.original_data = {
            "models": {
                "other/model": {"input": 1.25, "output": 6.5},
                MODEL_ID: {"input": 99, "output": 99},
            },
            "billing": {"copilot": "subscription"},
            "metadata": {"keep": True},
        }
        self.price_file.write_text(
            json.dumps(self.original_data), encoding="utf-8"
        )

    @staticmethod
    def catalog_body(
        *,
        is_free: bool = True,
        prompt: object = "0",
        completion: object = "0",
        include_prompt: bool = True,
        include_completion: bool = True,
        duplicate: bool = False,
    ) -> bytes:
        pricing = {}
        if include_prompt:
            pricing["prompt"] = prompt
        if include_completion:
            pricing["completion"] = completion
        model = {"id": MODEL_ID, "isFree": is_free, "pricing": pricing}
        return json.dumps(
            {
                "data": [model, model.copy()] if duplicate else [model]
            }
        ).encode("utf-8")

    def test_refreshes_free_model_from_mocked_kilo_catalog(self) -> None:
        response = io.BytesIO(self.catalog_body())
        with (
            patch("refresh_kilo_pricing.urlopen", return_value=response) as urlopen,
            patch("refresh_kilo_pricing._utc_today", return_value="2026-12-05"),
        ):
            refresh_price_file(self.price_file)

        request = urlopen.call_args.args[0]
        self.assertEqual(request.get_method(), "GET")
        self.assertEqual(request.full_url, CATALOG_URL)
        updated = json.loads(self.price_file.read_text(encoding="utf-8"))
        self.assertEqual(
            updated["models"]["kilo/kilo-auto/free"],
            {
                "input": 0,
                "output": 0,
                "source": CATALOG_URL,
                "asOf": "2026-12-05",
            },
        )
        self.assertNotIn(MODEL_ID, updated["models"])

    def test_rejects_bad_catalog_without_mutating_price_file(self) -> None:
        invalid_responses = (
            b"not json",
            json.dumps({"data": []}).encode("utf-8"),
            self.catalog_body(is_free=False),
            self.catalog_body(prompt="not-a-number"),
            self.catalog_body(prompt="NaN"),
            self.catalog_body(completion="Infinity"),
            self.catalog_body(prompt=float("nan")),
            self.catalog_body(prompt=0.000001),
            self.catalog_body(completion=0.000001),
            self.catalog_body(completion=True),
            self.catalog_body(include_prompt=False),
            self.catalog_body(include_completion=False),
            self.catalog_body(duplicate=True),
        )
        original_bytes = self.price_file.read_bytes()

        for body in invalid_responses:
            with self.subTest(body=body), patch(
                "refresh_kilo_pricing.urlopen", return_value=io.BytesIO(body)
            ):
                with self.assertRaises(PriceRefreshError):
                    refresh_price_file(self.price_file)
                self.assertEqual(self.price_file.read_bytes(), original_bytes)

    def test_preserves_other_models_billing_and_existing_metadata(self) -> None:
        with patch(
            "refresh_kilo_pricing.urlopen",
            return_value=io.BytesIO(self.catalog_body()),
        ):
            refresh_price_file(self.price_file)

        updated = json.loads(self.price_file.read_text(encoding="utf-8"))
        self.assertEqual(updated["models"]["other/model"], {"input": 1.25, "output": 6.5})
        self.assertEqual(updated["billing"], self.original_data["billing"])
        self.assertEqual(updated["metadata"], self.original_data["metadata"])

    def test_resolves_config_override_xdg_and_default_paths(self) -> None:
        home = Path("/home/test-user")
        self.assertEqual(
            resolve_price_file(
                {"ALETHE_CONFIG_DIR": "/custom/alethe", "XDG_CONFIG_HOME": "/ignored"},
                home=home,
            ),
            Path("/custom/alethe/alethe-prices.json"),
        )
        self.assertEqual(
            resolve_price_file({"XDG_CONFIG_HOME": "/xdg/config"}, home=home),
            Path("/xdg/config/alethe/alethe-prices.json"),
        )
        self.assertEqual(
            resolve_price_file({}, home=home),
            home / ".config" / "alethe" / "alethe-prices.json",
        )

    def test_converts_per_token_values_to_per_million(self) -> None:
        self.assertEqual(_per_million(0.000002), 2)
        self.assertEqual(_per_million(0), 0)


if __name__ == "__main__":
    unittest.main()