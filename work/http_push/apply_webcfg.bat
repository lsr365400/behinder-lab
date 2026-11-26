@echo off
copy /y C:\webcfg.xml C:\inetpub\wwwroot\web.config >nul 2>&1
iisreset /stop > C:\iisreset_out.txt 2>&1
iisreset /start >> C:\iisreset_out.txt 2>&1
echo DONE >> C:\iisreset_out.txt
