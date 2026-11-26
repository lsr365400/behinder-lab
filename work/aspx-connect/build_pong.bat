@echo off
"C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe" /nologo /t:library /out:C:\inetpub\wwwroot\vmtest\U.dll C:\U.cs > C:\csc_out.txt 2>&1
echo CSC_EXIT=%ERRORLEVEL% >> C:\csc_out.txt
