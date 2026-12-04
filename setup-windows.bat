@echo off
cd /d "%~dp0"
where node >nul 2>nul || (echo Install Node.js 20 or 22 first.& pause & exit /b 1)
if not exist .env (copy .env.example .env >nul & echo Edit DB_PASSWORD and DB settings in .env. & notepad .env)
call npm install --no-audit --no-fund || (pause & exit /b 1)
node scripts\init-db.js || (pause & exit /b 1)
echo Setup complete. Run start-server.bat.
pause
