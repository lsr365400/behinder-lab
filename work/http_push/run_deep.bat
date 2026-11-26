@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File C:\deep_scan.ps1 > C:\deep_run.log 2>&1
echo EXITCODE=%ERRORLEVEL% >> C:\deep_run.log
