#!/usr/bin/env bash
set -euo pipefail
mvn -q -e dependency:go-offline
