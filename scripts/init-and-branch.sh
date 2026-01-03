#!/usr/bin/env bash
set -euo pipefail

if ! command -v git >/dev/null 2>&1; then
  echo "git not found on PATH. Install Git to proceed." >&2
  exit 1
fi

if [ ! -d .git ]; then
  git init
  git checkout -b feat/product-import-tests
else
  git checkout -B feat/product-import-tests
fi

git add -A || true
if ! git commit -m "feat: product import UI + backend import + tests"; then
  echo "Nothing to commit or commit failed" >&2
fi

echo "Branch 'feat/product-import-tests' is ready. To push to your remote, run:" 
echo "  git remote add origin <your-repo-url>    # only if not set"
echo "  git push -u origin feat/product-import-tests"
