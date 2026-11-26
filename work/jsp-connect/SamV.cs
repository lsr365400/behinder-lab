using System;
using System.Runtime.InteropServices;
public class SamV {
  [StructLayout(LayoutKind.Sequential)] public struct UStr { public ushort Len; public ushort MaxLen; public IntPtr Buf; }
  public static UStr Make(string s) { UStr u; byte[] b = new byte[(s.Length+1)*2]; for(int i=0;i<s.Length;i++){ b[i*2]=(byte)s[i]; b[i*2+1]=(byte)(s[i]>>8);} IntPtr p=Marshal.AllocHGlobal(b.Length); Marshal.Copy(b,0,p,b.Length); u.Len=(ushort)(s.Length*2); u.MaxLen=(ushort)(s.Length*2+2); u.Buf=p; return u; }
  [DllImport("samlib.dll")] public static extern int SamConnect(IntPtr n, out IntPtr h, uint a, IntPtr f);
  [DllImport("samlib.dll")] public static extern int SamLookupDomainInSamServer(IntPtr h, ref UStr n, out IntPtr sid, out uint c);
  [DllImport("samlib.dll")] public static extern int SamOpenDomain(IntPtr h, uint a, IntPtr sid, out IntPtr d);
  [DllImport("samlib.dll")] public static extern int SamCreateUser2InDomain(IntPtr d, uint acc, uint type, ref UStr n, out IntPtr u, out uint g, out uint rid);
  public static string Probe() {
    string[] log = new string[8]; int i = 0;
    try {
      IntPtr h; int rc = SamConnect(IntPtr.Zero, out h, 0x02000000, IntPtr.Zero); log[i++] = "SC=0x" + rc.ToString("X");
      UStr u = Make(Environment.MachineName); IntPtr sid; uint c;
      rc = SamLookupDomainInSamServer(h, ref u, out sid, out c); log[i++] = "LU=0x" + rc.ToString("X");
      IntPtr d; rc = SamOpenDomain(h, 0x02000000, sid, out d); log[i++] = "OD=0x" + rc.ToString("X");
      UStr un = Make("zzz_nonexist_probe"); IntPtr uh; uint g, rid;
      rc = SamCreateUser2InDomain(d, 0x0F07FF, 0, ref un, out uh, out g, out rid); log[i++] = "CU2(type0)=0x" + rc.ToString("X");
    } catch (Exception e) { log[i++] = "EXC:" + e.Message; }
    return string.Join(" | ", log, 0, i);
  }
}
