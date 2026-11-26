@echo off
echo === DISM START === > C:\iis_vm2_out.txt 2>&1
dism /online /enable-feature /featurename:IIS-WebServerRole /featurename:IIS-WebServer /featurename:IIS-CommonHttpFeatures /featurename:IIS-StaticContent /featurename:IIS-DefaultDocument /featurename:IIS-HttpErrors /featurename:IIS-ApplicationDevelopment /featurename:NetFx4Extended-ASPNET45 /featurename:IIS-NetFxExtensibility45 /featurename:IIS-ASPNET45 /featurename:IIS-ISAPIExtensions /featurename:IIS-ISAPIFilter /featurename:IIS-HealthAndDiagnostics /featurename:IIS-HttpLogging /featurename:IIS-Security /featurename:IIS-RequestFiltering /featurename:IIS-Performance /featurename:IIS-HttpCompressionStatic /featurename:IIS-WebServerManagementTools /all /norestart >> C:\iis_vm2_out.txt 2>&1
echo === DISM EXIT %errorlevel% === >> C:\iis_vm2_out.txt 2>&1
net start W3SVC >> C:\iis_vm2_out.txt 2>&1
netsh advfirewall firewall add rule name="IIS80" dir=in action=allow protocol=TCP localport=80 >> C:\iis_vm2_out.txt 2>&1
mkdir C:\inetpub\wwwroot\vmtest >> C:\iis_vm2_out.txt 2>&1
echo === W3SVC === >> C:\iis_vm2_out.txt 2>&1
net start | findstr /i "W3SVC" >> C:\iis_vm2_out.txt 2>&1
echo === DONE === >> C:\iis_vm2_out.txt 2>&1
