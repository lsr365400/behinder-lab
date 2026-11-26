@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File C:\fetch.ps1 > C:\fetch_out.txt 2>&1
echo EXITCODE=%ERRORLEVEL% >> C:\fetch_out.txt
