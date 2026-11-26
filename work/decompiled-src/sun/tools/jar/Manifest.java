/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jar;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import sun.net.www.MessageHeader;

public class Manifest {
    private Vector<MessageHeader> entries = new Vector();
    private byte[] tmpbuf = new byte[512];
    private Hashtable<String, MessageHeader> tableEntries = new Hashtable();
    static final String[] hashes = new String[]{"SHA"};
    static final byte[] EOL = new byte[]{13, 10};
    static final boolean debug = false;
    static final String VERSION = "1.0";

    static final void debug(String string) {
    }

    public Manifest() {
    }

    public Manifest(byte[] byArray) throws IOException {
        this(new ByteArrayInputStream(byArray), false);
    }

    public Manifest(InputStream inputStream2) throws IOException {
        this(inputStream2, true);
    }

    public Manifest(InputStream inputStream2, boolean bl) throws IOException {
        if (!inputStream2.markSupported()) {
            inputStream2 = new BufferedInputStream(inputStream2);
        }
        while (true) {
            inputStream2.mark(1);
            if (inputStream2.read() == -1) break;
            inputStream2.reset();
            MessageHeader messageHeader = new MessageHeader(inputStream2);
            if (bl) {
                this.doHashes(messageHeader);
            }
            this.addEntry(messageHeader);
        }
    }

    public Manifest(String[] stringArray) throws IOException {
        MessageHeader messageHeader = new MessageHeader();
        messageHeader.add("Manifest-Version", VERSION);
        String string = System.getProperty("java.version");
        messageHeader.add("Created-By", "Manifest JDK " + string);
        this.addEntry(messageHeader);
        this.addFiles(null, stringArray);
    }

    public void addEntry(MessageHeader messageHeader) {
        this.entries.addElement(messageHeader);
        String string = messageHeader.findValue("Name");
        Manifest.debug("addEntry for name: " + string);
        if (string != null) {
            this.tableEntries.put(string, messageHeader);
        }
    }

    public MessageHeader getEntry(String string) {
        return this.tableEntries.get(string);
    }

    public MessageHeader entryAt(int n) {
        return this.entries.elementAt(n);
    }

    public Enumeration<MessageHeader> entries() {
        return this.entries.elements();
    }

    public void addFiles(File file, String[] stringArray) throws IOException {
        if (stringArray == null) {
            return;
        }
        for (int i = 0; i < stringArray.length; ++i) {
            File file2 = file == null ? new File(stringArray[i]) : new File(file, stringArray[i]);
            if (file2.isDirectory()) {
                this.addFiles(file2, file2.list());
                continue;
            }
            this.addFile(file2);
        }
    }

    private final String stdToLocal(String string) {
        return string.replace('/', File.separatorChar);
    }

    private final String localToStd(String string) {
        if ((string = string.replace(File.separatorChar, '/')).startsWith("./")) {
            string = string.substring(2);
        } else if (string.startsWith("/")) {
            string = string.substring(1);
        }
        return string;
    }

    public void addFile(File file) throws IOException {
        String string = this.localToStd(file.getPath());
        if (this.tableEntries.get(string) == null) {
            MessageHeader messageHeader = new MessageHeader();
            messageHeader.add("Name", string);
            this.addEntry(messageHeader);
        }
    }

    public void doHashes(MessageHeader messageHeader) throws IOException {
        String string = messageHeader.findValue("Name");
        if (string == null || string.endsWith("/")) {
            return;
        }
        for (int i = 0; i < hashes.length; ++i) {
            try (FileInputStream fileInputStream = new FileInputStream(this.stdToLocal(string));){
                int n;
                MessageDigest messageDigest = MessageDigest.getInstance(hashes[i]);
                while ((n = ((InputStream)fileInputStream).read(this.tmpbuf, 0, this.tmpbuf.length)) != -1) {
                    messageDigest.update(this.tmpbuf, 0, n);
                }
                messageHeader.set(hashes[i] + "-Digest", Base64.getMimeEncoder().encodeToString(messageDigest.digest()));
                continue;
            }
        }
    }

    public void stream(OutputStream outputStream2) throws IOException {
        PrintStream printStream = outputStream2 instanceof PrintStream ? (PrintStream)outputStream2 : new PrintStream(outputStream2);
        MessageHeader messageHeader = this.entries.elementAt(0);
        if (messageHeader.findValue("Manifest-Version") == null) {
            String string = System.getProperty("java.version");
            if (messageHeader.findValue("Name") == null) {
                messageHeader.prepend("Manifest-Version", VERSION);
                messageHeader.add("Created-By", "Manifest JDK " + string);
            } else {
                printStream.print("Manifest-Version: 1.0\r\nCreated-By: " + string + "\r\n\r\n");
            }
            printStream.flush();
        }
        messageHeader.print(printStream);
        for (int i = 1; i < this.entries.size(); ++i) {
            MessageHeader messageHeader2 = this.entries.elementAt(i);
            messageHeader2.print(printStream);
        }
    }

    public static boolean isManifestName(String string) {
        if (string.charAt(0) == '/') {
            string = string.substring(1, string.length());
        }
        return (string = string.toUpperCase()).equals("META-INF/MANIFEST.MF");
    }
}

