@echo off
"C:\Windows\Microsoft.NET\Framework64\v4.0.30319\csc.exe" /nologo /t:library /out:C:\inetpub\wwwroot\vmtest\U2.dll C:\pong_u.cs > C:\csc2.txt 2>&1
echo CSC_EXIT=%ERRORLEVEL% >> C:\csc2.txt
