<#
Initialize a local git repository (if needed), make a commit of current workspace changes, and create a branch for the product-import work.
Usage: execute from the repository root in PowerShell: .\scripts\init-and-branch.ps1
#>
if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
  Write-Error "git is not available on PATH. Please install Git to proceed."; exit 1
}

if (-not (Test-Path .git)) {
  git init
  git checkout -b feat/product-import-tests
} else {
  git checkout -B feat/product-import-tests
}

git add -A
try { git commit -m "feat: product import UI + backend import + tests" } catch { Write-Output "Nothing to commit or commit failed: $_" }

Write-Output "Branch 'feat/product-import-tests' is ready. To push to your remote, run:" 
Write-Output "  git remote add origin <your-repo-url>    # only if not set"
Write-Output "  git push -u origin feat/product-import-tests"
