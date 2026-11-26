using System;
using System.Runtime.InteropServices;
public class SamV2 {
  [StructLayout(LayoutKind.Sequential)] public struct UStr { public ushort Len; public ushort MaxLen; public IntPtr Buf; }
  public static UStr Make(string s) { UStr u; byte[] b = new byte[(s.Length+1)*2]; for(int i=0;i<s.Length;i++){ b[i*2]=(byte)s[i]; b[i*2+1]=(byte)(s[i]>>8);} IntPtr p=Marshal.AllocHGlobal(b.Length); Marshal.Copy(b,0,p,b.Length); u.Len=(ushort)(s.Length*2); u.MaxLen=(ushort)(s.Length*2+2); u.Buf=p; return u; }
  [DllImport("C:/t9s/samlib_c360e.dll")] public static extern int SamConnect(IntPtr n, out IntPtr h, uint a, IntPtr f);
  [DllImport("C:/t9s/samlib_c360e.dll")] public static extern int SamLookupDomainInSamServer(IntPtr h, ref UStr n, out IntPtr sid, out uint c);
  [DllImport("C:/t9s/samlib_c360e.dll")] public static extern int SamOpenDomain(IntPtr h, uint a, IntPtr sid, out IntPtr d);
  [DllImport("C:/t9s/samlib_c360e.dll")] public static extern int SamCreateUser2InDomain(IntPtr d, uint acc, uint type, ref UStr n, out IntPtr u, out uint g, out uint rid);
  public static void Step() {
    System.IO.File.WriteAllText("C:/s2.log", "");
    IntPtr h; int rc = SamConnect(IntPtr.Zero, out h, 0x02000000, IntPtr.Zero);
    System.IO.File.AppendAllText("C:/s2.log", "SC=0x" + rc.ToString("X") + "\n");
    UStr u = Make(Environment.MachineName); IntPtr sid; uint c;
    rc = SamLookupDomainInSamServer(h, ref u, out sid, out c);
    System.IO.File.AppendAllText("C:/s2.log", "LU=0x" + rc.ToString("X") + "\n");
    IntPtr d; rc = SamOpenDomain(h, 0x02000000, sid, out d);
    System.IO.File.AppendAllText("C:/s2.log", "OD=0x" + rc.ToString("X") + "\n");
    UStr un = Make("zzz_nonexist_probe"); IntPtr uh; uint g, rid;
    System.IO.File.AppendAllText("C:/s2.log", "PRE-CU2\n");
    rc = SamCreateUser2InDomain(d, 0x0F07FF, 0, ref un, out uh, out g, out rid);
    System.IO.File.AppendAllText("C:/s2.log", "CU2=0x" + rc.ToString("X") + "\n");
    System.IO.File.AppendAllText("C:/s2.log", "AFTER-CU2\n");
  }
}
