/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.javac;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.text.MessageFormat;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Vector;
import sun.tools.asm.Assembler;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassFile;
import sun.tools.java.ClassNotFound;
import sun.tools.java.Constants;
import sun.tools.javac.BatchEnvironment;
import sun.tools.javac.SourceClass;
import sun.tools.util.CommandLine;

@Deprecated
public class Main
implements Constants {
    String program;
    OutputStream out;
    public static final int EXIT_OK = 0;
    public static final int EXIT_ERROR = 1;
    public static final int EXIT_CMDERR = 2;
    public static final int EXIT_SYSERR = 3;
    public static final int EXIT_ABNORMAL = 4;
    private int exitStatus;
    private static ResourceBundle messageRB;
    private static final String[] releases;
    private static final short[] majorVersions;
    private static final short[] minorVersions;

    public Main(OutputStream outputStream2, String string) {
        this.out = outputStream2;
        this.program = string;
    }

    public int getExitStatus() {
        return this.exitStatus;
    }

    public boolean compilationPerformedSuccessfully() {
        return this.exitStatus == 0 || this.exitStatus == 1;
    }

    public boolean compilationReportedErrors() {
        return this.exitStatus != 0;
    }

    private void output(String string) {
        PrintStream printStream = this.out instanceof PrintStream ? (PrintStream)this.out : new PrintStream(this.out, true);
        printStream.println(string);
    }

    private void error(String string) {
        this.exitStatus = 2;
        this.output(Main.getText(string));
    }

    private void error(String string, String string2) {
        this.exitStatus = 2;
        this.output(Main.getText(string, string2));
    }

    private void error(String string, String string2, String string3) {
        this.exitStatus = 2;
        this.output(Main.getText(string, string2, string3));
    }

    public void usage_error() {
        this.error("main.usage", this.program);
    }

    static void initResource() {
        try {
            messageRB = ResourceBundle.getBundle("sun.tools.javac.resources.javac");
        } catch (MissingResourceException missingResourceException) {
            throw new Error("Fatal: Resource for javac is missing");
        }
    }

    public static String getText(String string) {
        return Main.getText(string, null);
    }

    public static String getText(String string, int n) {
        return Main.getText(string, Integer.toString(n));
    }

    public static String getText(String string, String string2) {
        return Main.getText(string, string2, null);
    }

    public static String getText(String string, String string2, String string3) {
        return Main.getText(string, string2, string3, null);
    }

    public static String getText(String string, String string2, String string3, String string4) {
        if (messageRB == null) {
            Main.initResource();
        }
        try {
            String string5 = messageRB.getString(string);
            return MessageFormat.format(string5, string2, string3, string4);
        } catch (MissingResourceException missingResourceException) {
            if (string2 == null) {
                string2 = "null";
            }
            if (string3 == null) {
                string3 = "null";
            }
            if (string4 == null) {
                string4 = "null";
            }
            String string6 = "JAVAC MESSAGE FILE IS BROKEN: key={0}, arguments={1}, {2}, {3}";
            return MessageFormat.format(string6, string, string2, string3, string4);
        }
    }

    public synchronized boolean compile(String[] stringArray) {
        Object object;
        int n;
        BatchEnvironment batchEnvironment;
        long l;
        block113: {
            String string = null;
            String string2 = null;
            String string3 = null;
            String string4 = null;
            boolean bl = false;
            String string5 = null;
            int n2 = 45;
            int n3 = 3;
            File file = null;
            File file2 = null;
            String string6 = "-Xjcov";
            String string7 = "-Xjcov:file=";
            int n4 = 266244;
            l = System.currentTimeMillis();
            Vector<String> vector = new Vector<String>();
            boolean bl2 = false;
            Object var19_18 = null;
            String string8 = null;
            String string9 = null;
            String string10 = null;
            this.exitStatus = 0;
            try {
                stringArray = CommandLine.parse(stringArray);
            } catch (FileNotFoundException fileNotFoundException) {
                this.error("javac.err.cant.read", fileNotFoundException.getMessage());
                System.exit(1);
            } catch (IOException iOException) {
                iOException.printStackTrace();
                System.exit(1);
            }
            block20: for (int i = 0; i < stringArray.length; ++i) {
                if (stringArray[i].equals("-g")) {
                    if (string9 != null && !string9.equals("-g")) {
                        this.error("main.conflicting.options", string9, "-g");
                    }
                    string9 = "-g";
                    n4 |= 0x1000;
                    n4 |= 0x2000;
                    n4 |= 0x40000;
                    continue;
                }
                if (stringArray[i].equals("-g:none")) {
                    if (string9 != null && !string9.equals("-g:none")) {
                        this.error("main.conflicting.options", string9, "-g:none");
                    }
                    string9 = "-g:none";
                    n4 &= 0xFFFFEFFF;
                    n4 &= 0xFFFFDFFF;
                    n4 &= 0xFFFBFFFF;
                    continue;
                }
                if (stringArray[i].startsWith("-g:")) {
                    if (string9 != null && !string9.equals(stringArray[i])) {
                        this.error("main.conflicting.options", string9, stringArray[i]);
                    }
                    string9 = stringArray[i];
                    String string11 = stringArray[i].substring("-g:".length());
                    n4 &= 0xFFFFEFFF;
                    n4 &= 0xFFFFDFFF;
                    n4 &= 0xFFFBFFFF;
                    while (true) {
                        if (string11.startsWith("lines")) {
                            n4 |= 0x1000;
                            string11 = string11.substring("lines".length());
                        } else if (string11.startsWith("vars")) {
                            n4 |= 0x2000;
                            string11 = string11.substring("vars".length());
                        } else if (string11.startsWith("source")) {
                            n4 |= 0x40000;
                            string11 = string11.substring("source".length());
                        } else {
                            this.error("main.bad.debug.option", stringArray[i]);
                            this.usage_error();
                            return false;
                        }
                        if (string11.length() == 0) continue block20;
                        if (!string11.startsWith(",")) continue;
                        string11 = string11.substring(",".length());
                    }
                }
                if (stringArray[i].equals("-O")) {
                    if (string10 != null && !string10.equals("-O")) {
                        this.error("main.conflicting.options", string10, "-O");
                    }
                    string10 = "-O";
                    continue;
                }
                if (stringArray[i].equals("-nowarn")) {
                    n4 &= 0xFFFFFFFB;
                    continue;
                }
                if (stringArray[i].equals("-deprecation")) {
                    n4 |= 0x200;
                    continue;
                }
                if (stringArray[i].equals("-verbose")) {
                    n4 |= 1;
                    continue;
                }
                if (stringArray[i].equals("-nowrite")) {
                    bl2 = true;
                    continue;
                }
                if (stringArray[i].equals("-classpath")) {
                    if (i + 1 < stringArray.length) {
                        if (string2 != null) {
                            this.error("main.option.already.seen", "-classpath");
                        }
                        string2 = stringArray[++i];
                        continue;
                    }
                    this.error("main.option.requires.argument", "-classpath");
                    this.usage_error();
                    return false;
                }
                if (stringArray[i].equals("-sourcepath")) {
                    if (i + 1 < stringArray.length) {
                        if (string != null) {
                            this.error("main.option.already.seen", "-sourcepath");
                        }
                        string = stringArray[++i];
                        continue;
                    }
                    this.error("main.option.requires.argument", "-sourcepath");
                    this.usage_error();
                    return false;
                }
                if (stringArray[i].equals("-sysclasspath")) {
                    if (i + 1 < stringArray.length) {
                        if (string3 != null) {
                            this.error("main.option.already.seen", "-sysclasspath");
                        }
                        string3 = stringArray[++i];
                        continue;
                    }
                    this.error("main.option.requires.argument", "-sysclasspath");
                    this.usage_error();
                    return false;
                }
                if (stringArray[i].equals("-bootclasspath")) {
                    if (i + 1 < stringArray.length) {
                        if (string3 != null) {
                            this.error("main.option.already.seen", "-bootclasspath");
                        }
                        string3 = stringArray[++i];
                        continue;
                    }
                    this.error("main.option.requires.argument", "-bootclasspath");
                    this.usage_error();
                    return false;
                }
                if (stringArray[i].equals("-extdirs")) {
                    if (i + 1 < stringArray.length) {
                        if (string4 != null) {
                            this.error("main.option.already.seen", "-extdirs");
                        }
                        string4 = stringArray[++i];
                        continue;
                    }
                    this.error("main.option.requires.argument", "-extdirs");
                    this.usage_error();
                    return false;
                }
                if (stringArray[i].equals("-encoding")) {
                    if (i + 1 < stringArray.length) {
                        if (string8 != null) {
                            this.error("main.option.already.seen", "-encoding");
                        }
                        string8 = stringArray[++i];
                        continue;
                    }
                    this.error("main.option.requires.argument", "-encoding");
                    this.usage_error();
                    return false;
                }
                if (stringArray[i].equals("-target")) {
                    if (i + 1 < stringArray.length) {
                        int n5;
                        if (string5 != null) {
                            this.error("main.option.already.seen", "-target");
                        }
                        string5 = stringArray[++i];
                        for (n5 = 0; n5 < releases.length; ++n5) {
                            if (!releases[n5].equals(string5)) continue;
                            n2 = majorVersions[n5];
                            n3 = minorVersions[n5];
                            break;
                        }
                        if (n5 != releases.length) continue;
                        this.error("main.unknown.release", string5);
                        this.usage_error();
                        return false;
                    }
                    this.error("main.option.requires.argument", "-target");
                    this.usage_error();
                    return false;
                }
                if (stringArray[i].equals("-d")) {
                    if (i + 1 < stringArray.length) {
                        if (file != null) {
                            this.error("main.option.already.seen", "-d");
                        }
                        if ((file = new File(stringArray[++i])).exists()) continue;
                        this.error("main.no.such.directory", file.getPath());
                        this.usage_error();
                        return false;
                    }
                    this.error("main.option.requires.argument", "-d");
                    this.usage_error();
                    return false;
                }
                if (stringArray[i].equals(string6)) {
                    n4 |= 0x40;
                    n4 &= 0xFFFFBFFF;
                    n4 &= 0xFFFF7FFF;
                    continue;
                }
                if (stringArray[i].startsWith(string7) && stringArray[i].length() > string7.length()) {
                    file2 = new File(stringArray[i].substring(string7.length()));
                    n4 &= 0xFFFFBFFF;
                    n4 &= 0xFFFF7FFF;
                    n4 |= 0x40;
                    n4 |= 0x80;
                    continue;
                }
                if (stringArray[i].equals("-XO")) {
                    if (string10 != null && !string10.equals("-XO")) {
                        this.error("main.conflicting.options", string10, "-XO");
                    }
                    string10 = "-XO";
                    n4 |= 0x4000;
                    continue;
                }
                if (stringArray[i].equals("-Xinterclass")) {
                    if (string10 != null && !string10.equals("-Xinterclass")) {
                        this.error("main.conflicting.options", string10, "-Xinterclass");
                    }
                    string10 = "-Xinterclass";
                    n4 |= 0x4000;
                    n4 |= 0x8000;
                    n4 |= 0x20;
                    continue;
                }
                if (stringArray[i].equals("-Xdepend")) {
                    n4 |= 0x20;
                    continue;
                }
                if (stringArray[i].equals("-Xdebug")) {
                    n4 |= 2;
                    continue;
                }
                if (stringArray[i].equals("-xdepend") || stringArray[i].equals("-Xjws")) {
                    n4 |= 0x400;
                    if (this.out != System.err) continue;
                    this.out = System.out;
                    continue;
                }
                if (stringArray[i].equals("-Xstrictdefault")) {
                    n4 |= 0x20000;
                    continue;
                }
                if (stringArray[i].equals("-Xverbosepath")) {
                    bl = true;
                    continue;
                }
                if (stringArray[i].equals("-Xstdout")) {
                    this.out = System.out;
                    continue;
                }
                if (stringArray[i].equals("-X")) {
                    this.error("main.unsupported.usage");
                    return false;
                }
                if (stringArray[i].equals("-Xversion1.2")) {
                    n4 |= 0x800;
                    continue;
                }
                if (stringArray[i].endsWith(".java")) {
                    vector.addElement(stringArray[i]);
                    continue;
                }
                this.error("main.no.such.option", stringArray[i]);
                this.usage_error();
                return false;
            }
            if (vector.size() == 0 || this.exitStatus == 2) {
                this.usage_error();
                return false;
            }
            batchEnvironment = BatchEnvironment.create(this.out, string, string2, string3, string4);
            if (bl) {
                this.output(Main.getText("main.path.msg", batchEnvironment.sourcePath.toString(), batchEnvironment.binaryPath.toString()));
            }
            batchEnvironment.flags |= n4;
            batchEnvironment.majorVersion = (short)n2;
            batchEnvironment.minorVersion = (short)n3;
            batchEnvironment.covFile = file2;
            batchEnvironment.setCharacterEncoding(string8);
            String string12 = Main.getText("main.no.memory");
            String string13 = Main.getText("main.stack.overflow");
            batchEnvironment.error(0L, "warn.class.is.deprecated", "sun.tools.javac.Main");
            try {
                Object object2;
                Object object3 = vector.elements();
                while (object3.hasMoreElements()) {
                    object2 = new File((String)object3.nextElement());
                    try {
                        batchEnvironment.parseFile(new ClassFile((File)object2));
                    } catch (FileNotFoundException fileNotFoundException) {
                        batchEnvironment.error(0L, "cant.read", ((File)object2).getPath());
                        this.exitStatus = 2;
                    }
                }
                object3 = batchEnvironment.getClasses();
                while (object3.hasMoreElements()) {
                    object2 = (ClassDeclaration)object3.nextElement();
                    if (((ClassDeclaration)object2).getStatus() != 4 || ((ClassDeclaration)object2).getClassDefinition().isLocal()) continue;
                    try {
                        ((ClassDeclaration)object2).getClassDefinition(batchEnvironment);
                    } catch (ClassNotFound classNotFound) {}
                }
                object3 = new ByteArrayOutputStream(4096);
                do {
                    n = 1;
                    batchEnvironment.flushErrors();
                    object = batchEnvironment.getClasses();
                    while (object.hasMoreElements()) {
                        ClassDeclaration classDeclaration = (ClassDeclaration)object.nextElement();
                        switch (classDeclaration.getStatus()) {
                            case 0: {
                                if (!batchEnvironment.dependencies()) break;
                            }
                            case 3: {
                                batchEnvironment.dtEvent("Main.compile (SOURCE): loading, " + classDeclaration);
                                n = 0;
                                batchEnvironment.loadDefinition(classDeclaration);
                                if (classDeclaration.getStatus() != 4) {
                                    batchEnvironment.dtEvent("Main.compile (SOURCE): not parsed, " + classDeclaration);
                                    break;
                                }
                            }
                            case 4: {
                                if (classDeclaration.getClassDefinition().isInsideLocal()) {
                                    batchEnvironment.dtEvent("Main.compile (PARSED): skipping local class, " + classDeclaration);
                                    break;
                                }
                                n = 0;
                                batchEnvironment.dtEvent("Main.compile (PARSED): checking, " + classDeclaration);
                                SourceClass sourceClass = (SourceClass)classDeclaration.getClassDefinition(batchEnvironment);
                                sourceClass.check(batchEnvironment);
                                classDeclaration.setDefinition(sourceClass, 5);
                            }
                            case 5: {
                                Object object4;
                                File file3;
                                SourceClass sourceClass = (SourceClass)classDeclaration.getClassDefinition(batchEnvironment);
                                if (sourceClass.getError()) {
                                    batchEnvironment.dtEvent("Main.compile (CHECKED): bailing out on error, " + classDeclaration);
                                    classDeclaration.setDefinition(sourceClass, 6);
                                    break;
                                }
                                n = 0;
                                ((ByteArrayOutputStream)object3).reset();
                                batchEnvironment.dtEvent("Main.compile (CHECKED): compiling, " + classDeclaration);
                                sourceClass.compile((OutputStream)object3);
                                classDeclaration.setDefinition(sourceClass, 6);
                                sourceClass.cleanup(batchEnvironment);
                                if (sourceClass.getNestError() || bl2) break;
                                String string14 = classDeclaration.getName().getQualifier().toString().replace('.', File.separatorChar);
                                String string15 = classDeclaration.getName().getFlatName().toString().replace('.', '$') + ".class";
                                if (file != null) {
                                    if (string14.length() > 0) {
                                        file3 = new File(file, string14);
                                        if (!file3.exists()) {
                                            file3.mkdirs();
                                        }
                                        file3 = new File(file3, string15);
                                    } else {
                                        file3 = new File(file, string15);
                                    }
                                } else {
                                    object4 = (ClassFile)sourceClass.getSource();
                                    if (((ClassFile)object4).isZipped()) {
                                        batchEnvironment.error(0L, "cant.write", ((ClassFile)object4).getPath());
                                        this.exitStatus = 2;
                                        break;
                                    }
                                    file3 = new File(((ClassFile)object4).getPath());
                                    file3 = new File(file3.getParent(), string15);
                                }
                                try {
                                    object4 = new FileOutputStream(file3.getPath());
                                    ((ByteArrayOutputStream)object3).writeTo((OutputStream)object4);
                                    ((FileOutputStream)object4).close();
                                    if (batchEnvironment.verbose()) {
                                        this.output(Main.getText("main.wrote", file3.getPath()));
                                    }
                                } catch (IOException iOException) {
                                    batchEnvironment.error(0L, "cant.write", file3.getPath());
                                    this.exitStatus = 2;
                                }
                                if (!batchEnvironment.print_dependencies()) break;
                                sourceClass.printClassDependencies(batchEnvironment);
                            }
                        }
                    }
                } while (n == 0);
            } catch (OutOfMemoryError outOfMemoryError) {
                batchEnvironment.output(string12);
                this.exitStatus = 3;
                return false;
            } catch (StackOverflowError stackOverflowError) {
                batchEnvironment.output(string13);
                this.exitStatus = 3;
                return false;
            } catch (Error error) {
                if (batchEnvironment.nerrors == 0 || batchEnvironment.dump()) {
                    error.printStackTrace();
                    batchEnvironment.error(0L, "fatal.error");
                    this.exitStatus = 4;
                }
            } catch (Exception exception) {
                if (batchEnvironment.nerrors != 0 && !batchEnvironment.dump()) break block113;
                exception.printStackTrace();
                batchEnvironment.error(0L, "fatal.exception");
                this.exitStatus = 4;
            }
        }
        int n6 = batchEnvironment.deprecationFiles.size();
        if (n6 > 0 && batchEnvironment.warnings()) {
            n = batchEnvironment.ndeprecations;
            object = batchEnvironment.deprecationFiles.elementAt(0);
            if (batchEnvironment.deprecation()) {
                if (n6 > 1) {
                    batchEnvironment.error(0L, "warn.note.deprecations", new Integer(n6), new Integer(n));
                } else {
                    batchEnvironment.error(0L, "warn.note.1deprecation", object, new Integer(n));
                }
            } else if (n6 > 1) {
                batchEnvironment.error(0L, "warn.note.deprecations.silent", new Integer(n6), new Integer(n));
            } else {
                batchEnvironment.error(0L, "warn.note.1deprecation.silent", object, new Integer(n));
            }
        }
        batchEnvironment.flushErrors();
        batchEnvironment.shutdown();
        n = 1;
        if (batchEnvironment.nerrors > 0) {
            object = "";
            object = batchEnvironment.nerrors > 1 ? Main.getText("main.errors", batchEnvironment.nerrors) : Main.getText("main.1error");
            if (batchEnvironment.nwarnings > 0) {
                object = batchEnvironment.nwarnings > 1 ? (String)object + ", " + Main.getText("main.warnings", batchEnvironment.nwarnings) : (String)object + ", " + Main.getText("main.1warning");
            }
            this.output((String)object);
            if (this.exitStatus == 0) {
                this.exitStatus = 1;
            }
            n = 0;
        } else if (batchEnvironment.nwarnings > 0) {
            if (batchEnvironment.nwarnings > 1) {
                this.output(Main.getText("main.warnings", batchEnvironment.nwarnings));
            } else {
                this.output(Main.getText("main.1warning"));
            }
        }
        if (batchEnvironment.covdata()) {
            object = new Assembler();
            ((Assembler)object).GenJCov(batchEnvironment);
        }
        if (batchEnvironment.verbose()) {
            l = System.currentTimeMillis() - l;
            this.output(Main.getText("main.done_in", Long.toString(l)));
        }
        return n != 0;
    }

    public static void main(String[] stringArray) {
        Main main;
        PrintStream printStream = System.err;
        if (Boolean.getBoolean("javac.pipe.output")) {
            printStream = System.out;
        }
        System.exit((main = new Main(printStream, "javac")).compile(stringArray) ? 0 : main.exitStatus);
    }

    static {
        releases = new String[]{"1.1", "1.2", "1.3", "1.4"};
        majorVersions = new short[]{45, 46, 47, 48};
        minorVersions = new short[]{3, 0, 0, 0};
    }
}

