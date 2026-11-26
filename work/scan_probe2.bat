@echo off
echo === 360 SCAN TOOLS === > C:\scan2_out.txt
dir /s /b "C:\Program Files (x86)\360\360safe\*scan*.exe" >> C:\scan2_out.txt 2>&1
echo === 360 CMD LINE === >> C:\scan2_out.txt
dir /b "C:\Program Files (x86)\360\360safe" >> C:\scan2_out.txt 2>&1
echo === DONE === >> C:\scan2_out.txt
