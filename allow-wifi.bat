@echo off
netsh advfirewall firewall add rule name="PhotoCenter local Wi-Fi 3000" dir=in action=allow protocol=TCP localport=3000 remoteip=localsubnet profile=private
pause
