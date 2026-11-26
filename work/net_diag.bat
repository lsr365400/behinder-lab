@echo off
ipconfig /all > C:\net_diag.txt 2>&1
echo === ipconfig done === >> C:\net_diag.txt
netsh interface show interface >> C:\net_diag.txt 2>&1
