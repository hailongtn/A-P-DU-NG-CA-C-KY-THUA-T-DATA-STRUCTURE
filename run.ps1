# PowerShell script to run the application
Write-Host ""
Write-Host "========================================"  -ForegroundColor Cyan
Write-Host "  DATASTRUCTURE HOMEWORK - QUICK RUN"     -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check MySQL
Write-Host "[1/4] Checking MySQL..." -ForegroundColor Yellow
$mysqlRunning = netstat -ano | Select-String ":3306"
if ($mysqlRunning) {
    Write-Host "[OK] MySQL is running on port 3306" -ForegroundColor Green
} else {
    Write-Host "[WARNING] MySQL is NOT running!" -ForegroundColor Red
    Write-Host "Please start MySQL first:" -ForegroundColor Yellow
    Write-Host "  - XAMPP: Open XAMPP Control Panel and start MySQL"
    Write-Host "  - Service: Run 'net start MySQL80' as Administrator"
    Read-Host "Press Enter to exit"
    exit 1
}

# Build project
Write-Host ""
Write-Host "[2/4] Building project..." -ForegroundColor Yellow
& .\mvnw.cmd clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Build failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "[OK] Build successful!" -ForegroundColor Green

# Database check
Write-Host ""
Write-Host "[3/4] Database check..." -ForegroundColor Yellow
Write-Host "Make sure you have run: mysql -u root -p < database.sql"
Write-Host "And configured password in DbConnection.java"
Write-Host ""

# Start server
Write-Host "[4/4] Starting Tomcat server..." -ForegroundColor Yellow
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Server will start at:" -ForegroundColor Green
Write-Host "  http://localhost:8080/datastructure-hw/" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Opening browser in 5 seconds..." -ForegroundColor Yellow
Write-Host "Press Ctrl+C to stop server" -ForegroundColor Yellow
Write-Host ""

# Open browser after 5 seconds
Start-Job -ScriptBlock {
    Start-Sleep -Seconds 5
    Start-Process "http://localhost:8080/datastructure-hw/"
} | Out-Null

# Run Tomcat
& .\mvnw.cmd tomcat7:run

