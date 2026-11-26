@echo off
echo === FIX ASPNET45 === > C:\iis_fix_out.txt 2>&1
dism /online /enable-feature /featurename:NetFx4Extended-ASPNET45 /norestart >> C:\iis_fix_out.txt 2>&1
echo === FIX1 EXIT %errorlevel% === >> C:\iis_fix_out.txt 2>&1
dism /online /enable-feature /featurename:IIS-NetFxExtensibility45 /featurename:IIS-ASPNET45 /norestart >> C:\iis_fix_out.txt 2>&1
echo === FIX2 EXIT %errorlevel% === >> C:\iis_fix_out.txt 2>&1
net stop W3SVC >nul 2>&1
net start W3SVC >> C:\iis_fix_out.txt 2>&1
echo === DONE === >> C:\iis_fix_out.txt 2>&1
