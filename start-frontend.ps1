# Start frontend with Node v22
$nodeV22 = "C:\Users\prash\AppData\Local\nvm\v22.24.0\node.exe"
$npmPath = "C:\Users\prash\AppData\Local\nvm\v22.24.0\node_modules\npm\bin\npm-cli.js"
$frontendDir = "pos-frontend-vite"

Set-Location $frontendDir
Write-Host "Starting frontend with Node 22.24.0..."
Write-Host "Node: $(&$nodeV22 --version)"
Write-Host ""

& $nodeV22 $npmPath run dev
