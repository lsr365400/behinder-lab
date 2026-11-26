public class Local{
 	public byte[] Decrypt(byte[] data) throws Exception
	{
		String k="e45e329feb5d925b";
		String text=new String(data,"UTF-8").trim();
		String hexResp=text;
		boolean isV2=false;
		if(text.startsWith("{"))
		{
			java.util.regex.Matcher dm=java.util.regex.Pattern.compile("\"data\":\"([0-9a-fA-F]+)\"").matcher(text);
			if(dm.find()){hexResp=dm.group(1);}
			isV2=text.contains("\"ver\":2");
		}
		java.io.ByteArrayOutputStream bo1=new java.io.ByteArrayOutputStream();
		for (int i=0;i+1<hexResp.length();i+=2)
		{
			String p=hexResp.substring(i,i+2);
			if (!p.matches("[0-9a-fA-F]{2}")) break;
			bo1.write(Integer.parseInt(p,16));
		}
		byte[] y=bo1.toByteArray();
		javax.crypto.Cipher c=javax.crypto.Cipher.getInstance("AES/CBC/NoPadding");
		c.init(javax.crypto.Cipher.ENCRYPT_MODE,new javax.crypto.spec.SecretKeySpec(k.getBytes("UTF-8"),"AES"),new javax.crypto.spec.IvParameterSpec(new byte[16]));
		byte[] x=c.doFinal(y);
		String hx;
		if(isV2)
		{
			if(x.length<12){return new byte[0];}
			int len=((x[8]&0xFF)<<24)|((x[9]&0xFF)<<16)|((x[10]&0xFF)<<8)|(x[11]&0xFF);
			if(len<0||len%2!=0||12+len>x.length){return new byte[0];}
			hx=new String(x,12,len,"US-ASCII");
		}
		else
		{
			hx=new String(x,"US-ASCII").replaceAll("[^0-9a-fA-F].*$","");
		}
		java.io.ByteArrayOutputStream bo2=new java.io.ByteArrayOutputStream();
		for (int i=0;i+1<hx.length();i+=2)
		{
			String p=hx.substring(i,i+2);
			if (!p.matches("[0-9a-fA-F]{2}")) break;
			bo2.write(Integer.parseInt(p,16));
		}
		return bo2.toByteArray();
	}
}