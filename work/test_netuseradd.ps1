$sig = @"
using System;
using System.Runtime.InteropServices;
public class NU {
  [StructLayout(LayoutKind.Sequential, CharSet=CharSet.Unicode)]
  public struct USER_INFO_1 { public string name; public string password; public int password_age; public int priv; public string home_dir; public string comment; public int flags; public string script_path; }
  [DllImport("Netapi32.dll", CharSet=CharSet.Unicode)]
  public static extern int NetUserAdd([MarshalAs(UnmanagedType.LPWStr)] string server, int level, ref USER_INFO_1 info, int parm_err);
}
"@
Add-Type -TypeDefinition $sig
$i = New-Object NU+USER_INFO_1
$i.name = "t_pinvoke"
$i.password = "Test1234!"
$i.priv = 1
$i.flags = 0x10001
$rc = [NU]::NetUserAdd($null, 1, [ref]$i, 0)
"NetUserAdd rc=$rc (0=created, 1783=bad stub, 2224=exists)"
