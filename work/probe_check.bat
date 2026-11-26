@echo off
dir /b C:\t9s > C:\probe1.txt 2>&1
if exist C:\t9s\probe_a.txt (echo TXT-ALIVE >> C:\probe1.txt) else (echo TXT-GONE >> C:\probe1.txt)
if exist C:\t9s\probe_b.jsp (echo JSP-ALIVE >> C:\probe1.txt) else (echo JSP-GONE >> C:\probe1.txt)
