/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.attach;

import com.sun.tools.attach.AgentInitializationException;
import com.sun.tools.attach.AgentLoadException;
import com.sun.tools.attach.VirtualMachine;
import com.sun.tools.attach.spi.AttachProvider;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.stream.Collectors;

public abstract class HotSpotVirtualMachine
extends VirtualMachine {
    private static final int JNI_ENOMEM = -4;
    private static final int ATTACH_ERROR_BADJAR = 100;
    private static final int ATTACH_ERROR_NOTONCP = 101;
    private static final int ATTACH_ERROR_STARTFAIL = 102;
    private static final String MANAGMENT_PREFIX = "com.sun.management.";
    private static long defaultAttachTimeout = 5000L;
    private volatile long attachTimeout;

    HotSpotVirtualMachine(AttachProvider attachProvider, String string) {
        super(attachProvider, string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void loadAgentLibrary(String string, boolean bl, String string2) throws AgentLoadException, AgentInitializationException, IOException {
        try (InputStream inputStream2 = this.execute("load", string, bl ? "true" : "false", string2);){
            int n = this.readInt(inputStream2);
            if (n != 0) {
                throw new AgentInitializationException("Agent_OnAttach failed", n);
            }
        }
    }

    @Override
    public void loadAgentLibrary(String string, String string2) throws AgentLoadException, AgentInitializationException, IOException {
        this.loadAgentLibrary(string, false, string2);
    }

    @Override
    public void loadAgentPath(String string, String string2) throws AgentLoadException, AgentInitializationException, IOException {
        this.loadAgentLibrary(string, true, string2);
    }

    @Override
    public void loadAgent(String string, String string2) throws AgentLoadException, AgentInitializationException, IOException {
        String string3 = string;
        if (string2 != null) {
            string3 = string3 + "=" + string2;
        }
        try {
            this.loadAgentLibrary("instrument", string3);
        } catch (AgentLoadException agentLoadException) {
            throw new InternalError("instrument library is missing in target VM", agentLoadException);
        } catch (AgentInitializationException agentInitializationException) {
            int n = agentInitializationException.returnValue();
            switch (n) {
                case -4: {
                    throw new AgentLoadException("Insuffient memory");
                }
                case 100: {
                    throw new AgentLoadException("Agent JAR not found or no Agent-Class attribute");
                }
                case 101: {
                    throw new AgentLoadException("Unable to add JAR file to system class path");
                }
                case 102: {
                    throw new AgentInitializationException("Agent JAR loaded but agent failed to initialize");
                }
            }
            throw new AgentLoadException("Failed to load agent - unknown reason: " + n);
        }
    }

    @Override
    public Properties getSystemProperties() throws IOException {
        Properties properties = new Properties();
        try (InputStream inputStream2 = null;){
            inputStream2 = this.executeCommand("properties", new Object[0]);
            properties.load(inputStream2);
        }
        return properties;
    }

    @Override
    public Properties getAgentProperties() throws IOException {
        Properties properties = new Properties();
        try (InputStream inputStream2 = null;){
            inputStream2 = this.executeCommand("agentProperties", new Object[0]);
            properties.load(inputStream2);
        }
        return properties;
    }

    private static boolean checkedKeyName(Object object) {
        if (!(object instanceof String)) {
            throw new IllegalArgumentException("Invalid option (not a String): " + object);
        }
        if (!((String)object).startsWith(MANAGMENT_PREFIX)) {
            throw new IllegalArgumentException("Invalid option: " + object);
        }
        return true;
    }

    private static String stripKeyName(Object object) {
        return ((String)object).substring(MANAGMENT_PREFIX.length());
    }

    @Override
    public void startManagementAgent(Properties properties) throws IOException {
        if (properties == null) {
            throw new NullPointerException("agentProperties cannot be null");
        }
        String string = properties.entrySet().stream().filter(entry -> HotSpotVirtualMachine.checkedKeyName(entry.getKey())).map(entry -> HotSpotVirtualMachine.stripKeyName(entry.getKey()) + "=" + this.escape(entry.getValue())).collect(Collectors.joining(" "));
        this.executeJCmd("ManagementAgent.start " + string);
    }

    private String escape(Object object) {
        String string = object.toString();
        if (string.contains(" ")) {
            return "'" + string + "'";
        }
        return string;
    }

    @Override
    public String startLocalManagementAgent() throws IOException {
        this.executeJCmd("ManagementAgent.start_local");
        return this.getAgentProperties().getProperty("com.sun.management.jmxremote.localConnectorAddress");
    }

    public void localDataDump() throws IOException {
        this.executeCommand("datadump", new Object[0]).close();
    }

    public InputStream remoteDataDump(Object ... objectArray) throws IOException {
        return this.executeCommand("threaddump", objectArray);
    }

    public InputStream dumpHeap(Object ... objectArray) throws IOException {
        return this.executeCommand("dumpheap", objectArray);
    }

    public InputStream heapHisto(Object ... objectArray) throws IOException {
        return this.executeCommand("inspectheap", objectArray);
    }

    public InputStream setFlag(String string, String string2) throws IOException {
        return this.executeCommand("setflag", string, string2);
    }

    public InputStream printFlag(String string) throws IOException {
        return this.executeCommand("printflag", string);
    }

    public InputStream executeJCmd(String string) throws IOException {
        return this.executeCommand("jcmd", string);
    }

    abstract InputStream execute(String var1, Object ... var2) throws AgentLoadException, IOException;

    private InputStream executeCommand(String string, Object ... objectArray) throws IOException {
        try {
            return this.execute(string, objectArray);
        } catch (AgentLoadException agentLoadException) {
            throw new InternalError("Should not get here", agentLoadException);
        }
    }

    int readInt(InputStream inputStream2) throws IOException {
        int n;
        int n2;
        StringBuilder stringBuilder = new StringBuilder();
        byte[] byArray = new byte[1];
        do {
            if ((n2 = inputStream2.read(byArray, 0, 1)) <= 0) continue;
            n = byArray[0];
            if (n == 10) break;
            stringBuilder.append((char)n);
        } while (n2 > 0);
        if (stringBuilder.length() == 0) {
            throw new IOException("Premature EOF");
        }
        try {
            n = Integer.parseInt(stringBuilder.toString());
        } catch (NumberFormatException numberFormatException) {
            throw new IOException("Non-numeric value found - int expected");
        }
        return n;
    }

    String readErrorMessage(InputStream inputStream2) throws IOException {
        int n;
        byte[] byArray = new byte[1024];
        StringBuffer stringBuffer = new StringBuffer();
        while ((n = inputStream2.read(byArray)) != -1) {
            stringBuffer.append(new String(byArray, 0, n, "UTF-8"));
        }
        return stringBuffer.toString();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    long attachTimeout() {
        if (this.attachTimeout == 0L) {
            HotSpotVirtualMachine hotSpotVirtualMachine = this;
            synchronized (hotSpotVirtualMachine) {
                if (this.attachTimeout == 0L) {
                    try {
                        String string = System.getProperty("sun.tools.attach.attachTimeout");
                        this.attachTimeout = Long.parseLong(string);
                    } catch (SecurityException securityException) {
                    } catch (NumberFormatException numberFormatException) {
                        // empty catch block
                    }
                    if (this.attachTimeout <= 0L) {
                        this.attachTimeout = defaultAttachTimeout;
                    }
                }
            }
        }
        return this.attachTimeout;
    }
}

