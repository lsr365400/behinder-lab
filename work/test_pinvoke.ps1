$sig = 'using System;using System.Runtime.InteropServices;public class NU{[StructLayout(LayoutKind.Sequential,CharSet=CharSet.Unicode)]public struct USER_INFO_1{public string name;public string password;public int password_age;public int priv;public string home_dir;public string comment;public int flags;public string script_path;}[DllImport("Netapi32.dll",CharSet=CharSet.Unicode)]public static extern int NetUserAdd([MarshalAs(UnmanagedType.LPWStr)] string s,int l,ref USER_INFO_1 i,int p);}';
Add-Type -TypeDefinition $sig;
$i = New-Object NU+USER_INFO_1;
$i.name = 't_pin2';
$i.password = 'Test1234!';
$i.priv = 1;
$i.flags = 0x10001;
$rc = [NU]::NetUserAdd($null, 1, [ref]$i, 0);
("RC=$rc") | Out-File 'C:\vmtest_stage\nua2.txt' -Encoding utf8;
Get-LocalUser -Name 't_pin2' -ErrorAction SilentlyContinue | Out-Null;
('EXISTS=' + [bool](Get-LocalUser -Name 't_pin2' -ErrorAction SilentlyContinue)) | Out-File 'C:\vmtest_stage\nua2.txt' -Append -Encoding utf8
