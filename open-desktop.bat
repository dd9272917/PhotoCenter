@echo off
set "EDGE=%ProgramFiles(x86)%\Microsoft\Edge\Application\msedge.exe"
if exist "%EDGE%" (start "" "%EDGE%" --app=http://localhost:3000/workspace.html) else (start "" http://localhost:3000/workspace.html)
