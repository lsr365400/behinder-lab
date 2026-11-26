<%@ webhandler language="C#" class="H1" %>
using System.Web;
public class H1 : IHttpHandler
{
    public bool IsReusable { get { return true; } }
    public void ProcessRequest(HttpContext c) { }
}
