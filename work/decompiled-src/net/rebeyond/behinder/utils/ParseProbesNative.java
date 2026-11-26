/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.utils;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.rebeyond.behinder.utils.Utils;

public class ParseProbesNative {
    private SocketChannel socketChannel;
    private Socket socket;
    private String action;
    private static Set props = new HashSet();

    static native void sendQuitTo(int var0) throws IOException;

    public static String getFileType(String fileName) {
        int extIndex = fileName.lastIndexOf(".");
        return extIndex >= 0 ? fileName.substring(extIndex + 1).toLowerCase() : "";
    }

    /*
     * WARNING - void declaration
     */
    public static void main(String[] args2) throws Throwable {
        void var7_9;
        props.addAll(Arrays.asList("totalwaitms", "tcpwrappedms", "ports", "sslports", "rarity"));
        String lines = new String(Utils.getFileData("d:/tmp/nmap-service-probes"));
        ArrayList probeArr = new ArrayList();
        HashMap<String, Object> probeObj = null;
        ArrayList matcheArr = null;
        String[] stringArray = lines.split("\n");
        int n = stringArray.length;
        boolean bl = false;
        while (var7_9 < n) {
            String line = stringArray[var7_9];
            Map<String, String> actionMap = ParseProbesNative.getAction(line);
            String action = actionMap.get("action");
            if (action.equals("Probe")) {
                probeObj = new HashMap<String, Object>();
                matcheArr = new ArrayList();
                Pattern pattern = Pattern.compile("Probe (TCP|UDP) ([^\\s]*) q([^\\s])([\\s\\S]*?)(\\3)");
                Matcher m = pattern.matcher(line);
                if (m.matches()) {
                    String type = m.group(1);
                    String name = m.group(2);
                    String challenge = m.group(4);
                    probeObj.put("type", type);
                    probeObj.put("name", name);
                    probeObj.put("challenge", challenge);
                }
                probeObj.put("matches", matcheArr);
                probeArr.add(probeObj);
            } else if (action.equals("match") || action.equals("softmatch")) {
                HashMap<String, Object> matchObj = new HashMap<String, Object>();
                Pattern pattern = Pattern.compile(action + " ([\\S]*?) m([^\\s])([\\s\\S]*?)(\\2)([is]{0,2})([\\s\\S]*)");
                Matcher m = pattern.matcher(line);
                if (m.matches()) {
                    String service = m.group(1);
                    String regex = m.group(3);
                    String option = m.group(5);
                    String version2 = m.group(6);
                    matchObj.put("service", service);
                    matchObj.put("regex", regex);
                    matchObj.put("option", option);
                    matchObj.put("version", version2);
                    matchObj.put("version", ParseProbesNative.parseVersion(version2));
                    matcheArr.add(matchObj);
                }
            } else if (props.contains(action)) {
                String value = actionMap.get("value");
                probeObj.put(action, value);
            } else if (!action.equals("#")) {
                // empty if block
            }
            ++var7_9;
        }
        ArrayList filterProbeList = new ArrayList();
        for (Object e : probeArr) {
            filterProbeList.add(e);
        }
        FileOutputStream fileOutputStream = new FileOutputStream("d:/tmp/probes.json");
        fileOutputStream.write(((Object)filterProbeList).toString().getBytes());
        fileOutputStream.flush();
        fileOutputStream.close();
        try {
            FileOutputStream fileOutputStream2 = new FileOutputStream("d:/tmp/probes.ser");
            ObjectOutputStream oos = new ObjectOutputStream(fileOutputStream2);
            oos.writeObject(filterProbeList);
            oos.close();
            fileOutputStream2.close();
            System.out.printf("Serialized HashMap data is saved in hashmap.ser", new Object[0]);
        } catch (IOException iOException) {
            iOException.printStackTrace();
        }
    }

    private static Map<String, String> parseVersion(String version2) {
        HashMap<String, String> result = new HashMap<String, String>();
        String regex = "([pvihod])/([^/]*)/";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(version2);
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2);
            result.put(key, value);
        }
        return result;
    }

    private static Map<String, String> getAction(String line) {
        HashMap<String, String> result = new HashMap<String, String>();
        Pattern pattern = Pattern.compile("^([^\\s]*)[ ]?([\\S\\s]*)");
        Matcher m = pattern.matcher(line);
        if (m.matches()) {
            result.put("action", m.group(1));
            result.put("value", m.group(2));
        } else {
            System.out.println("get action error:" + line);
        }
        return result;
    }

    public String getInnerIp() {
        String ips = "";
        try {
            Enumeration<NetworkInterface> netInterfaces = NetworkInterface.getNetworkInterfaces();
            InetAddress ip = null;
            while (netInterfaces.hasMoreElements()) {
                NetworkInterface netInterface = netInterfaces.nextElement();
                Enumeration<InetAddress> addresses = netInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    ip = addresses.nextElement();
                    if (ip == null || !(ip instanceof Inet4Address)) continue;
                    ips = ips + ip.getHostAddress() + " ";
                }
            }
        } catch (Exception exception) {
            // empty catch block
        }
        ips = ips.replace("127.0.0.1", "").trim();
        return ips;
    }

    private void getParentPath(String currentPath) throws Exception {
        Field f = this.getClass().getDeclaredField("normalizedURI");
        f.setAccessible(true);
        Base64.Decoder d = Base64.getDecoder();
        ClassLoader loader = this.getClass().getClassLoader();
        Class<?> Base642 = loader.loadClass("java.util.Base64");
        Method m = Base642.getDeclaredMethod("getDecoder", new Class[0]);
        Object Decoder2 = m.invoke(null, new Object[0]);
    }
}

