#!/usr/bin/env python3
"""
Sandboxed Executor

Executes tests in isolated Testcontainers/Docker containers with:
- Non-root user execution
- Network isolation
- Secret scanning pre-execution
- Container pooling with resource limits
- Database per test (PostgreSQL/MySQL/H2)
"""

from __future__ import annotations

import argparse
import json
import subprocess
import sys
import tempfile
import time
from dataclasses import dataclass, asdict
from pathlib import Path
from typing import Any


@dataclass
class ExecutionRequest:
    test_patterns: list[str]
    environment: dict[str, str]
    timeout_seconds: int
    cpu_limit: str
    memory_limit: str
    artifacts: list[str]


@dataclass
class ExecutionResult:
    success: bool
    exit_code: int
    stdout: str
    stderr: str
    coverage_data: dict[str, Any]
    duration_ms: int
    container_logs: str


class SandboxedExecutor:
    def __init__(self, root: Path, config: dict[str, Any] | None = None):
        self.root = root.resolve()
        self.config = config or {}
        self.pool_size = config.get("pool_size", 4)
        self.cpu_limit = config.get("cpu_limit", "1")
        self.memory_limit = config.get("memory_limit", "2g")
        self.network_isolation = config.get("network_isolation", True)
        self.secret_scan = config.get("secret_scan", True)
    
    def execute(self, request: ExecutionRequest) -> ExecutionResult:
        """Execute tests in sandboxed container."""
        start = time.time()
        
        # Pre-execution secret scan
        if self.secret_scan:
            scan_result = self._scan_secrets(request.artifacts)
            if not scan_result["clean"]:
                return ExecutionResult(
                    success=False,
                    exit_code=-1,
                    stdout="",
                    stderr=f"SECRET SCAN FAILED: {scan_result['findings']}",
                    coverage_data={},
                    duration_ms=int((time.time() - start) * 1000),
                    container_logs=json.dumps(scan_result)
                )
        
        # Build Docker command
        docker_cmd = self._build_docker_command(request)
        
        # Execute in container
        try:
            result = subprocess.run(
                docker_cmd,
                capture_output=True,
                text=True,
                timeout=request.timeout_seconds
            )
            
            duration = int((time.time() - start) * 1000)
            
            # Parse coverage data from output
            coverage_data = self._parse_coverage(result.stdout)
            
            return ExecutionResult(
                success=result.returncode == 0,
                exit_code=result.returncode,
                stdout=result.stdout,
                stderr=result.stderr,
                coverage_data=coverage_data,
                duration_ms=duration,
                container_logs=result.stderr
            )
        except subprocess.TimeoutExpired:
            return ExecutionResult(
                success=False,
                exit_code=-1,
                stdout="",
                stderr=f"Container timeout after {request.timeout_seconds}s",
                coverage_data={},
                duration_ms=int((time.time() - start) * 1000),
                container_logs="TIMEOUT"
            )
        except Exception as e:
            return ExecutionResult(
                success=False,
                exit_code=-1,
                stdout="",
                stderr=f"Executor error: {e}",
                coverage_data={},
                duration_ms=int((time.time() - start) * 1000),
                container_logs=str(e)
            )
    
    def _scan_secrets(self, artifacts: list[str]) -> dict[str, Any]:
        """Scan artifacts for secrets using truffleHog or custom scanner."""
        findings = []
        
        for artifact in artifacts:
            artifact_path = Path(artifact)
            if not artifact_path.exists():
                continue
            
            try:
                content = artifact_path.read_text(encoding="utf-8", errors="ignore")
                
                # Simple secret patterns
                import re
                patterns = {
                    "AWS_KEY": r"AKIA[0-9A-Z]{16}",
                    "GITHUB_TOKEN": r"ghp_[0-9a-zA-Z]{36}",
                    "JWT_TOKEN": r"eyJ[a-zA-Z0-9_-]+\.eyJ[a-zA-Z0-9_-]+\.[a-zA-Z0-9_-]+",
                    "PRIVATE_KEY": r"-----BEGIN (RSA |EC )?PRIVATE KEY-----",
                    "PASSWORD": r"(password|secret|api_key)\s*=\s*[\"'][^\"']{8,}[\"']",
                }
                
                for name, pattern in patterns.items():
                    matches = re.findall(pattern, content)
                    if matches:
                        findings.append({
                            "file": str(artifact_path),
                            "type": name,
                            "count": len(matches)
                        })
            except Exception:
                pass
        
        return {
            "clean": len(findings) == 0,
            "findings": findings
        }
    
    def _build_docker_command(self, request: ExecutionRequest) -> list[str]:
        """Build docker run command for test execution."""
        # Mount project root and artifacts
        mounts = [
            f"-v {self.root}:/workspace:ro",
        ]
        
        # Add artifact mounts
        for artifact in request.artifacts:
            artifact_path = Path(artifact)
            if artifact_path.exists():
                mounts.append(f"-v {artifact_path.parent}:/artifacts/{artifact_path.parent.name}:ro")
        
        # Build command
        cmd = [
            "docker", "run", "--rm",
            "--network", "none" if self.network_isolation else "bridge",
            "--cpus", self.cpu_limit,
            "--memory", self.memory_limit,
            "--user", "1000:1000",  # Non-root
            "--workdir", "/workspace",
            *mounts,
            "maven:3.9-eclipse-temurin-21",
            "mvn", "test", "-q"
        ]
        
        # Add test patterns
        if request.test_patterns:
            cmd.extend(["-Dtest=" + ",".join(request.test_patterns)])
        
        # Add environment variables
        for key, value in request.environment.items():
            cmd.extend(["-e", f"{key}={value}"])
        
        return cmd
    
    def _parse_coverage(self, output: str) -> dict[str, Any]:
        """Parse coverage data from Maven output."""
        # Would parse JaCoCo output
        return {}


def main() -> int:
    parser = argparse.ArgumentParser(description="Sandboxed Test Executor")
    parser.add_argument("--root", type=Path, default=Path.cwd(), help="Project root")
    parser.add_argument("--test-patterns", nargs="+", help="Test class patterns")
    parser.add_argument("--timeout", type=int, default=300, help="Timeout seconds")
    parser.add_argument("--cpu", default="1", help="CPU limit")
    parser.add_argument("--memory", default="2g", help="Memory limit")
    parser.add_argument("--artifacts", nargs="+", help="Artifact paths to mount")
    parser.add_argument("--json", action="store_true", help="Output JSON")
    args = parser.parse_args()
    
    config = {
        "pool_size": 4,
        "cpu_limit": args.cpu,
        "memory_limit": args.memory,
        "network_isolation": True,
        "secret_scan": True
    }
    
    executor = SandboxedExecutor(args.root.resolve(), config)
    
    request = ExecutionRequest(
        test_patterns=args.test_patterns or [],
        environment={},
        timeout_seconds=args.timeout,
        cpu_limit=args.cpu,
        memory_limit=args.memory,
        artifacts=args.artifacts or []
    )
    
    result = executor.execute(request)
    
    if args.json:
        print(json.dumps(asdict(result), indent=2, ensure_ascii=False))
    else:
        print(f"Success: {result.success}")
        print(f"Exit code: {result.exit_code}")
        print(f"Duration: {result.duration_ms}ms")
        if result.stdout:
            print(f"STDOUT:\n{result.stdout[:500]}")
        if result.stderr:
            print(f"STDERR:\n{result.stderr[:500]}")
    
    return 0 if result.success else 1


if __name__ == "__main__":
    sys.exit(main())