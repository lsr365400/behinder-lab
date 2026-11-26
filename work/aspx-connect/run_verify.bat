@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File C:\verify2.ps1 > C:\v2out.txt 2>&1
echo VERIFY-DONE >> C:\v2out.txt
