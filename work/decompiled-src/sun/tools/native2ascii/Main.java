/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.native2ascii;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.UnsupportedCharsetException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import sun.tools.native2ascii.A2NFilter;
import sun.tools.native2ascii.N2AFilter;

public class Main {
    String inputFileName = null;
    String outputFileName = null;
    File tempFile = null;
    boolean reverse = false;
    static String encodingString = null;
    static String defaultEncoding = null;
    static CharsetEncoder encoder = null;
    private static ResourceBundle rsrc;

    public synchronized boolean convert(String[] stringArray) {
        ArrayList<String> arrayList = new ArrayList<String>(2);
        File file = null;
        boolean bl = false;
        for (int i = 0; i < stringArray.length; ++i) {
            if (stringArray[i].equals("-encoding")) {
                if (i + 1 < stringArray.length) {
                    encodingString = stringArray[++i];
                    continue;
                }
                this.error(this.getMsg("err.bad.arg"));
                this.usage();
                return false;
            }
            if (stringArray[i].equals("-reverse")) {
                this.reverse = true;
                continue;
            }
            if (arrayList.size() > 1) {
                this.usage();
                return false;
            }
            arrayList.add(stringArray[i]);
        }
        if (encodingString == null) {
            defaultEncoding = Charset.defaultCharset().name();
        }
        char[] cArray = System.getProperty("line.separator").toCharArray();
        try {
            block64: {
                Main.initializeConverter();
                if (arrayList.size() == 1) {
                    this.inputFileName = (String)arrayList.get(0);
                }
                if (arrayList.size() == 2) {
                    this.inputFileName = (String)arrayList.get(0);
                    this.outputFileName = (String)arrayList.get(1);
                    bl = true;
                }
                if (bl && (file = new File(this.outputFileName)).exists() && !file.canWrite()) {
                    throw new Exception(this.formatMsg("err.cannot.write", this.outputFileName));
                }
                if (this.reverse) {
                    try (BufferedReader bufferedReader = this.getA2NInput(this.inputFileName);
                         Writer writer = this.getA2NOutput(this.outputFileName);){
                        String string;
                        while ((string = bufferedReader.readLine()) != null) {
                            writer.write(string.toCharArray());
                            writer.write(cArray);
                            if (this.outputFileName != null) continue;
                            writer.flush();
                        }
                        break block64;
                    }
                }
                try (BufferedReader bufferedReader = this.getN2AInput(this.inputFileName);
                     BufferedWriter bufferedWriter = this.getN2AOutput(this.outputFileName);){
                    String string;
                    while ((string = bufferedReader.readLine()) != null) {
                        bufferedWriter.write(string.toCharArray());
                        bufferedWriter.write(cArray);
                        if (this.outputFileName != null) continue;
                        bufferedWriter.flush();
                    }
                }
            }
            if (bl) {
                if (file.exists()) {
                    file.delete();
                }
                this.tempFile.renameTo(file);
            }
        } catch (Exception exception) {
            this.error(exception.toString());
            return false;
        }
        return true;
    }

    private void error(String string) {
        System.out.println(string);
    }

    private void usage() {
        System.out.println(this.getMsg("usage"));
    }

    private BufferedReader getN2AInput(String string) throws Exception {
        Object object;
        InputStream inputStream2;
        if (string == null) {
            inputStream2 = System.in;
        } else {
            object = new File(string);
            if (!((File)object).canRead()) {
                throw new Exception(this.formatMsg("err.cannot.read", ((File)object).getName()));
            }
            try {
                inputStream2 = new FileInputStream(string);
            } catch (IOException iOException) {
                throw new Exception(this.formatMsg("err.cannot.read", ((File)object).getName()));
            }
        }
        object = encodingString != null ? new BufferedReader(new InputStreamReader(inputStream2, encodingString)) : new BufferedReader(new InputStreamReader(inputStream2));
        return object;
    }

    private BufferedWriter getN2AOutput(String string) throws Exception {
        OutputStreamWriter outputStreamWriter;
        if (string == null) {
            outputStreamWriter = new OutputStreamWriter((OutputStream)System.out, "US-ASCII");
        } else {
            File file = new File(string);
            File file2 = file.getParentFile();
            if (file2 == null) {
                file2 = new File(System.getProperty("user.dir"));
            }
            this.tempFile = File.createTempFile("_N2A", ".TMP", file2);
            this.tempFile.deleteOnExit();
            try {
                outputStreamWriter = new FileWriter(this.tempFile);
            } catch (IOException iOException) {
                throw new Exception(this.formatMsg("err.cannot.write", this.tempFile.getName()));
            }
        }
        BufferedWriter bufferedWriter = new BufferedWriter(new N2AFilter(outputStreamWriter));
        return bufferedWriter;
    }

    private BufferedReader getA2NInput(String string) throws Exception {
        InputStreamReader inputStreamReader;
        if (string == null) {
            inputStreamReader = new InputStreamReader(System.in, "US-ASCII");
        } else {
            File file = new File(string);
            if (!file.canRead()) {
                throw new Exception(this.formatMsg("err.cannot.read", file.getName()));
            }
            try {
                inputStreamReader = new FileReader(string);
            } catch (Exception exception) {
                throw new Exception(this.formatMsg("err.cannot.read", file.getName()));
            }
        }
        BufferedReader bufferedReader = new BufferedReader(new A2NFilter(inputStreamReader));
        return bufferedReader;
    }

    private Writer getA2NOutput(String string) throws Exception {
        OutputStreamWriter outputStreamWriter = null;
        OutputStream outputStream2 = null;
        if (string == null) {
            outputStream2 = System.out;
        } else {
            File file = new File(string);
            File file2 = file.getParentFile();
            if (file2 == null) {
                file2 = new File(System.getProperty("user.dir"));
            }
            this.tempFile = File.createTempFile("_N2A", ".TMP", file2);
            this.tempFile.deleteOnExit();
            try {
                outputStream2 = new FileOutputStream(this.tempFile);
            } catch (IOException iOException) {
                throw new Exception(this.formatMsg("err.cannot.write", this.tempFile.getName()));
            }
        }
        outputStreamWriter = encodingString != null ? new OutputStreamWriter(outputStream2, encodingString) : new OutputStreamWriter(outputStream2);
        return outputStreamWriter;
    }

    private static Charset lookupCharset(String string) {
        if (Charset.isSupported(string)) {
            try {
                return Charset.forName(string);
            } catch (UnsupportedCharsetException unsupportedCharsetException) {
                throw new Error(unsupportedCharsetException);
            }
        }
        return null;
    }

    public static boolean canConvert(char c) {
        return encoder != null && encoder.canEncode(c);
    }

    private static void initializeConverter() throws UnsupportedEncodingException {
        Charset charset = null;
        try {
            charset = encodingString == null ? Main.lookupCharset(defaultEncoding) : Main.lookupCharset(encodingString);
            encoder = charset != null ? charset.newEncoder() : null;
        } catch (IllegalCharsetNameException illegalCharsetNameException) {
            throw new Error(illegalCharsetNameException);
        }
    }

    private String getMsg(String string) {
        try {
            return rsrc.getString(string);
        } catch (MissingResourceException missingResourceException) {
            throw new Error("Error in  message file format.");
        }
    }

    private String formatMsg(String string, String string2) {
        String string3 = this.getMsg(string);
        return MessageFormat.format(string3, string2);
    }

    public static void main(String[] stringArray) {
        Main main = new Main();
        System.exit(main.convert(stringArray) ? 0 : 1);
    }

    static {
        try {
            rsrc = ResourceBundle.getBundle("sun.tools.native2ascii.resources.MsgNative2ascii");
        } catch (MissingResourceException missingResourceException) {
            throw new Error("Missing message file.");
        }
    }
}

