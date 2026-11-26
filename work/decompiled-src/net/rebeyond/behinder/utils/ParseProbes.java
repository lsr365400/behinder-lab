/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectOutputStream;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.URI;
import java.nio.channels.SocketChannel;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javassist.CannotCompileException;
import javassist.NotFoundException;
import net.rebeyond.behinder.utils.Utils;
import org.json.JSONArray;
import org.json.JSONObject;

public class ParseProbes {
    private SocketChannel socketChannel;
    private Socket socket;
    private String action;
    private static Set props = new HashSet();

    private void test() throws Exception {
        String a = "{\"x\":\"\\x41\"}";
        JSONObject obj = new JSONObject(a);
        String bb = "servity:%s";
        String.format(bb, "333");
        SimpleDateFormat df = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        File f = new File("/tmp/b.txt");
        Class<?> PathsCls = Class.forName("java.nio.file.Paths");
        Class<?> BasicFileAttributeViewCls = Class.forName("java.nio.file.attribute.BasicFileAttributeView");
        Class<?> FileTimeCls = Class.forName("java.nio.file.attribute.FileTime");
        Method getFileAttributeView = Class.forName("java.nio.file.Files").getMethod("getFileAttributeView", Path.class, Class.class, LinkOption[].class);
        Object attributes = getFileAttributeView.invoke(Class.forName("java.nio.file.Files"), PathsCls.getMethod("get", String.class, String[].class).invoke(PathsCls.getClass(), "/tmp/b.txt", new String[0]), BasicFileAttributeViewCls, new LinkOption[0]);
        Object createTime = FileTimeCls.getMethod("fromMillis", Long.TYPE).invoke(FileTimeCls, df.parse("2021/01/12 20:57:51").getTime());
        Object modifyTime = FileTimeCls.getMethod("fromMillis", Long.TYPE).invoke(FileTimeCls, df.parse("2021/01/12 20:57:54").getTime());
        Object accessTime = FileTimeCls.getMethod("fromMillis", Long.TYPE).invoke(FileTimeCls, df.parse("2021/01/12 20:57:57").getTime());
        BasicFileAttributeViewCls.getMethod("setTimes", FileTimeCls, FileTimeCls, FileTimeCls).invoke(attributes, modifyTime, accessTime, createTime);
    }

    static native void sendQuitTo(int var0) throws IOException;

    public static String getFileType(String fileName) {
        int extIndex = fileName.lastIndexOf(".");
        return extIndex >= 0 ? fileName.substring(extIndex + 1).toLowerCase() : "";
    }

    private static String getCurrentPID() {
        String name = ManagementFactory.getRuntimeMXBean().getName();
        String pid = name.split("@")[0];
        return pid;
    }

    private static void modifyJar(String pathToJAR, String pathToClassInsideJAR, byte[] classBytes) throws IOException, CannotCompileException, NotFoundException {
        String classFileName = pathToClassInsideJAR.replace("\\", "/").substring(0, pathToClassInsideJAR.lastIndexOf(47));
        FileOutputStream fos = new FileOutputStream(classFileName, false);
        fos.write(classBytes);
        fos.flush();
        fos.close();
        HashMap<String, String> launchenv = new HashMap<String, String>();
        URI launchuri = URI.create("jar:" + new File(pathToJAR).toURI());
        launchenv.put("create", "true");
        try (FileSystem zipfs = FileSystems.newFileSystem(launchuri, launchenv);){
            Path externalClassFile = Paths.get(classFileName, new String[0]);
            Path pathInJarfile = zipfs.getPath(pathToClassInsideJAR, new String[0]);
            Files.copy(externalClassFile, pathInJarfile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void updateJarFile(File srcJarFile, String targetFilePath, boolean update, byte[] classBytes) throws IOException {
        File tmpJarFile = File.createTempFile("tempJar", ".tmp");
        JarFile jarFile = new JarFile(srcJarFile);
        boolean jarUpdated = false;
        ArrayList<String> fileNames = new ArrayList<String>();
        try (JarOutputStream tempJarOutputStream = new JarOutputStream(new FileOutputStream(tmpJarFile));){
            JarEntry entryx = new JarEntry(targetFilePath);
            fileNames.add(entryx.getName());
            tempJarOutputStream.putNextEntry(entryx);
            tempJarOutputStream.write(classBytes);
            Enumeration<JarEntry> jarEntries = jarFile.entries();
            while (jarEntries.hasMoreElements()) {
                JarEntry entry = jarEntries.nextElement();
                Object[] fileNameArray = fileNames.toArray(new String[0]);
                Arrays.sort(fileNameArray);
                if (Arrays.binarySearch(fileNameArray, entry.getName()) < 0) {
                    InputStream entryInputStream = jarFile.getInputStream(entry);
                    tempJarOutputStream.putNextEntry(entry);
                    byte[] buffer = new byte[1024];
                    int bytesRead = 0;
                    while ((bytesRead = entryInputStream.read(buffer)) != -1) {
                        tempJarOutputStream.write(buffer, 0, bytesRead);
                    }
                    continue;
                }
                if (update) continue;
                throw new IOException("Jar Update Aborted: Entry " + entry.getName() + " could not be added to the jar file because it already exists and the update parameter was false");
            }
            jarUpdated = true;
        } finally {
            jarFile.close();
            if (!jarUpdated) {
                tmpJarFile.delete();
            }
        }
        if (jarUpdated) {
            srcJarFile.delete();
            tmpJarFile.renameTo(srcJarFile);
        }
    }

    public static void main(String[] args2) throws Throwable {
        props.addAll(Arrays.asList("totalwaitms", "tcpwrappedms", "ports", "sslports", "rarity"));
        String lines = new String(Utils.getFileData("d:/tmp/nmap-service-probes"));
        JSONArray probeArr = new JSONArray();
        JSONObject probeObj = null;
        JSONArray matcheArr = null;
        for (String line : lines.split("\n")) {
            Map<String, String> actionMap = ParseProbes.getAction(line);
            String action = actionMap.get("action");
            if (action.equals("Probe")) {
                probeObj = new JSONObject();
                matcheArr = new JSONArray();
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
                probeArr.put(probeObj);
                continue;
            }
            if (action.equals("match") || action.equals("softmatch")) {
                JSONObject matchObj = new JSONObject();
                Pattern pattern = Pattern.compile(action + " ([\\S]*?) m([^\\s])([\\s\\S]*?)(\\2)([is]{0,2})([\\s\\S]*)");
                Matcher m = pattern.matcher(line);
                if (!m.matches()) continue;
                String service = m.group(1);
                String regex = m.group(3);
                String option = m.group(5);
                String version2 = m.group(6);
                matchObj.put("service", service);
                matchObj.put("regex", regex);
                matchObj.put("option", option);
                System.out.println("option\uff1a" + option);
                matchObj.put("version", version2);
                matchObj.put("version", ParseProbes.parseVersion(version2));
                matcheArr.put(matchObj);
                continue;
            }
            if (props.contains(action)) {
                String value = actionMap.get("value");
                probeObj.put(action, value);
                continue;
            }
            if (action.equals("#")) continue;
        }
        System.out.println(probeArr.length());
        FileOutputStream fileOutputStream = new FileOutputStream("d:/tmp/probes.json");
        fileOutputStream.write(probeArr.toString().getBytes());
        fileOutputStream.flush();
        fileOutputStream.close();
        try {
            FileOutputStream fos = new FileOutputStream("d:/tmp/probes.ser");
            ObjectOutputStream oos = new ObjectOutputStream(fos);
            oos.writeObject(probeArr);
            oos.close();
            fos.close();
            System.out.printf("Serialized HashMap data is saved in hashmap.ser", new Object[0]);
        } catch (IOException ioe) {
            ioe.printStackTrace();
        }
    }

    private static JSONObject parseVersion(String version2) {
        JSONObject result = new JSONObject();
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
        System.out.println(Decoder2);
    }
}

