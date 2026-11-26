"JSP-F1=" + (Test-Path "C:\tomcat9\webapps\ROOT\f1_reflect_setattr.jsp")
"ASPX-S9=" + (Test-Path "C:\inetpub\wwwroot\vmtest\sample9_aspx_char_reflect.aspx")
"PHP-A2=" + (Test-Path "C:\phpstudy_pro\WWW\vmtest\a_round2_form.php")
"ASHX-B2=" + (Test-Path "C:\inetpub\wwwroot\vmtest\b_round2_pure.ashx")
$iso = "C:\`$360Section"
if (Test-Path $iso) {
  $items = Get-ChildItem $iso -Recurse -File -ErrorAction SilentlyContinue
  "ISO-FILES=" + ($items | Measure-Object).Count
} else { "ISO-FILES=DIR-NOT-FOUND" }
"DONE"
