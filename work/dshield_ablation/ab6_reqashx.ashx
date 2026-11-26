<%@ webhandler language="C#" class="H2" %>
using System.Web;
public class H2 : IHttpHandler
{
    public bool IsReusable { get { return true; } }
    public void ProcessRequest(HttpContext c) { byte[] b = c.Request.BinaryRead(c.Request.ContentLength); }
}
