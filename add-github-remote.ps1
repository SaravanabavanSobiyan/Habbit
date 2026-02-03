# Add GitHub remote and push - Habbit project
# Run this in PowerShell from the Habbit project folder (where .git is)

$repoUrl = "https://github.com/SaravanabavanSobiyan/Habbit.git"

Write-Host "1. Checking current remotes..."
git remote -v

Write-Host "`n2. Adding remote 'origin' if not present..."
$existing = git remote get-url origin 2>$null
if (-not $existing) {
    git remote add origin $repoUrl
    Write-Host "   Added origin: $repoUrl"
} else {
    Write-Host "   Remote 'origin' already exists: $existing"
    Write-Host "   To change it run: git remote set-url origin $repoUrl"
}

Write-Host "`n3. Fetching from GitHub..."
git fetch origin 2>&1

Write-Host "`n4. Setting upstream and pushing..."
# GitHub default branch is often 'main'; your repo may use 'master'
$branch = git branch --show-current
git push -u origin $branch 2>&1

Write-Host "`nDone. If you see authentication errors, use:"
Write-Host "  - GitHub Personal Access Token (Settings > Developer settings > Tokens)"
Write-Host "  - Or: git remote set-url origin https://YOUR_USERNAME@github.com/SaravanabavanSobiyan/Habbit.git"
