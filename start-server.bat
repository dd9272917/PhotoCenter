@echo off
cd /d "%~dp0"
if not exist .env (echo Run setup-windows.bat first.& pause & exit /b 1)
start "PhotoCenter server" cmd /k "node server.js"
powershell -NoProfile -Command "$ready=$false; for($i=0;$i -lt 30;$i++){try{$r=Invoke-RestMethod 'http://localhost:3000/api/health' -TimeoutSec 1; if($r.status -eq 'ok'){$ready=$true;break}}catch{}; Start-Sleep -Seconds 1}; if($ready){exit 0}else{exit 1}"
if errorlevel 1 (echo Server not ready. Read the PhotoCenter server window.& pause & exit /b 1)
call open-desktop.bat
