@echo off
start "" /min "C:\jre8\bin\java.exe" -Dcatalina.base=C:\tomcat9 -Dcatalina.home=C:\tomcat9 -Djava.io.tmpdir=C:\tomcat9\temp -classpath "C:\tomcat9\bin\bootstrap.jar;C:\tomcat9\bin\tomcat-juli.jar" org.apache.catalina.startup.Bootstrap start
echo TOMCAT-STARTED > C:\tc_start.txt
