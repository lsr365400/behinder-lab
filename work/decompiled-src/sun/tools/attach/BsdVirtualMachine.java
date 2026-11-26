/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.attach;

import java.io.File;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Method;
import java.net.Socket;
import java.nio.channels.SocketChannel;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import net.rebeyond.behinder.utils.Utils;

public class BsdVirtualMachine {
    private SocketChannel socketChannel;
    private Socket socket;
    private String action;

    private void test() throws Exception {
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

    public static void main(String[] args2) throws Exception {
        System.loadLibrary("attach");
        try {
            BsdVirtualMachine.sendQuitTo(6688);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String getParentPath(String currentPath) {
        String parentPath = currentPath;
        File parentFile = new File(currentPath).getParentFile();
        if (parentFile != null) {
            parentPath = parentFile.getPath();
        }
        return Utils.formatPath(parentPath);
    }
}

