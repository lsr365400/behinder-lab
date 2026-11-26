/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.main;

import com.sun.source.util.JavacTask;
import com.sun.source.util.Plugin;
import com.sun.tools.doclint.DocLint;
import com.sun.tools.javac.api.BasicJavacTask;
import com.sun.tools.javac.code.Source;
import com.sun.tools.javac.file.CacheFSInfo;
import com.sun.tools.javac.file.JavacFileManager;
import com.sun.tools.javac.jvm.Profile;
import com.sun.tools.javac.jvm.Target;
import com.sun.tools.javac.main.CommandLine;
import com.sun.tools.javac.main.JavaCompiler;
import com.sun.tools.javac.main.Option;
import com.sun.tools.javac.main.OptionHelper;
import com.sun.tools.javac.processing.AnnotationProcessingError;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.util.ClientCodeException;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.FatalError;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Options;
import com.sun.tools.javac.util.PropagatedException;
import com.sun.tools.javac.util.ServiceLoader;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.Processor;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;

public class Main {
    String ownName;
    PrintWriter out;
    public Log log;
    boolean apiMode;
    private Option[] recognizedOptions = Option.getJavaCompilerOptions().toArray(new Option[0]);
    private OptionHelper optionHelper = new OptionHelper(){

        @Override
        public String get(Option option) {
            return Main.this.options.get(option);
        }

        @Override
        public void put(String string, String string2) {
            Main.this.options.put(string, string2);
        }

        @Override
        public void remove(String string) {
            Main.this.options.remove(string);
        }

        @Override
        public Log getLog() {
            return Main.this.log;
        }

        @Override
        public String getOwnName() {
            return Main.this.ownName;
        }

        @Override
        public void error(String string, Object ... objectArray) {
            Main.this.error(string, objectArray);
        }

        @Override
        public void addFile(File file) {
            Main.this.filenames.add(file);
        }

        @Override
        public void addClassName(String string) {
            Main.this.classnames.append(string);
        }
    };
    private Options options = null;
    public Set<File> filenames = null;
    public ListBuffer<String> classnames = null;
    private JavaFileManager fileManager;
    public static final String javacBundleName = "com.sun.tools.javac.resources.javac";

    public Main(String string) {
        this(string, new PrintWriter(System.err, true));
    }

    public Main(String string, PrintWriter printWriter) {
        this.ownName = string;
        this.out = printWriter;
    }

    void error(String string, Object ... objectArray) {
        if (this.apiMode) {
            String string2 = this.log.localize(Log.PrefixKind.JAVAC, string, objectArray);
            throw new PropagatedException(new IllegalStateException(string2));
        }
        this.warning(string, objectArray);
        this.log.printLines(Log.PrefixKind.JAVAC, "msg.usage", this.ownName);
    }

    void warning(String string, Object ... objectArray) {
        this.log.printRawLines(this.ownName + ": " + this.log.localize(Log.PrefixKind.JAVAC, string, objectArray));
    }

    public Option getOption(String string) {
        for (Option option : this.recognizedOptions) {
            if (!option.matches(string)) continue;
            return option;
        }
        return null;
    }

    public void setOptions(Options options) {
        if (options == null) {
            throw new NullPointerException();
        }
        this.options = options;
    }

    public void setAPIMode(boolean bl) {
        this.apiMode = bl;
    }

    public Collection<File> processArgs(String[] stringArray) {
        return this.processArgs(stringArray, null);
    }

    public Collection<File> processArgs(String[] stringArray, String[] stringArray2) {
        Object object;
        String string;
        Target target;
        Enum enum_;
        String string2;
        int n = 0;
        while (n < stringArray.length) {
            string2 = stringArray[n];
            ++n;
            enum_ = null;
            if (string2.length() > 0) {
                int n2;
                for (int i = n2 = string2.charAt(0) == '-' ? 0 : this.recognizedOptions.length - 1; i < this.recognizedOptions.length; ++i) {
                    if (!this.recognizedOptions[i].matches(string2)) continue;
                    enum_ = this.recognizedOptions[i];
                    break;
                }
            }
            if (enum_ == null) {
                this.error("err.invalid.flag", string2);
                return null;
            }
            if (((Option)enum_).hasArg()) {
                if (n == stringArray.length) {
                    this.error("err.req.arg", string2);
                    return null;
                }
                String string3 = stringArray[n];
                ++n;
                if (!((Option)enum_).process(this.optionHelper, string2, string3)) continue;
                return null;
            }
            if (!((Option)enum_).process(this.optionHelper, string2)) continue;
            return null;
        }
        if (this.options.get(Option.PROFILE) != null && this.options.get(Option.BOOTCLASSPATH) != null) {
            this.error("err.profile.bootclasspath.conflict", new Object[0]);
            return null;
        }
        if (this.classnames != null && stringArray2 != null) {
            this.classnames.addAll((Collection<String>)Arrays.asList(stringArray2));
        }
        if (!this.checkDirectory(Option.D)) {
            return null;
        }
        if (!this.checkDirectory(Option.S)) {
            return null;
        }
        string2 = this.options.get(Option.SOURCE);
        enum_ = string2 != null ? Source.lookup(string2) : Source.DEFAULT;
        String string4 = this.options.get(Option.TARGET);
        Target target2 = target = string4 != null ? Target.lookup(string4) : Target.DEFAULT;
        if (Character.isDigit(target.name.charAt(0))) {
            if (target.compareTo(((Source)enum_).requiredTarget()) < 0) {
                if (string4 != null) {
                    if (string2 == null) {
                        this.warning("warn.target.default.source.conflict", string4, ((Source)enum_).requiredTarget().name);
                    } else {
                        this.warning("warn.source.target.conflict", string2, ((Source)enum_).requiredTarget().name);
                    }
                    return null;
                }
                target = ((Source)enum_).requiredTarget();
                this.options.put("-target", target.name);
            } else if (string4 == null && !((Source)enum_).allowGenerics()) {
                target = Target.JDK1_4;
                this.options.put("-target", target.name);
            }
        }
        if ((string = this.options.get(Option.PROFILE)) != null && !((Profile)((Object)(object = Profile.lookup(string)))).isValid(target)) {
            this.warning("warn.profile.target.conflict", string, target.name);
            return null;
        }
        object = this.options.get("showClass");
        if (object != null) {
            if (((String)object).equals("showClass")) {
                object = "com.sun.tools.javac.Main";
            }
            this.showClass((String)object);
        }
        this.options.notifyListeners();
        return this.filenames;
    }

    private boolean checkDirectory(Option option) {
        String string = this.options.get(option);
        if (string == null) {
            return true;
        }
        File file = new File(string);
        if (!file.exists()) {
            this.error("err.dir.not.found", string);
            return false;
        }
        if (!file.isDirectory()) {
            this.error("err.file.not.directory", string);
            return false;
        }
        return true;
    }

    public Result compile(String[] stringArray) {
        Context context = new Context();
        JavacFileManager.preRegister(context);
        Result result = this.compile(stringArray, context);
        if (this.fileManager instanceof JavacFileManager) {
            ((JavacFileManager)this.fileManager).close();
        }
        return result;
    }

    public Result compile(String[] stringArray, Context context) {
        return this.compile(stringArray, context, List.nil(), null);
    }

    public Result compile(String[] stringArray, Context context, List<JavaFileObject> list, Iterable<? extends Processor> iterable) {
        return this.compile(stringArray, null, context, list, iterable);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - void declaration
     */
    public Result compile(String[] stringArray, String[] stringArray2, Context context, List<JavaFileObject> list, Iterable<? extends Processor> iterable) {
        context.put(Log.outKey, this.out);
        this.log = Log.instance(context);
        if (this.options == null) {
            this.options = Options.instance(context);
        }
        this.filenames = new LinkedHashSet<File>();
        this.classnames = new ListBuffer();
        JavaCompiler javaCompiler = null;
        try {
            Object object;
            Object object2;
            Object object3;
            Object object4;
            String string;
            boolean bl;
            if (stringArray.length == 0 && (stringArray2 == null || stringArray2.length == 0) && list.isEmpty()) {
                Option.HELP.process(this.optionHelper, "-help");
                Result result = Result.CMDERR;
                return result;
            }
            Collection<File> collection = this.processArgs(CommandLine.parse(stringArray), stringArray2);
            if (collection == null) {
                Result result = Result.CMDERR;
                return result;
            }
            if (collection.isEmpty() && list.isEmpty() && this.classnames.isEmpty()) {
                if (this.options.isSet(Option.HELP) || this.options.isSet(Option.X) || this.options.isSet(Option.VERSION) || this.options.isSet(Option.FULLVERSION)) {
                    Result result = Result.OK;
                    return result;
                }
                if (JavaCompiler.explicitAnnotationProcessingRequested(this.options)) {
                    this.error("err.no.source.files.classes", new Object[0]);
                } else {
                    this.error("err.no.source.files", new Object[0]);
                }
                Result result = Result.CMDERR;
                return result;
            }
            boolean bl2 = this.options.isSet("stdout");
            if (bl2) {
                this.log.flush();
                this.log.setWriters(new PrintWriter(System.out, true));
            }
            boolean bl3 = bl = this.options.isUnset("nonBatchMode") && System.getProperty("nonBatchMode") == null;
            if (bl) {
                CacheFSInfo.preRegister(context);
            }
            if ((string = this.options.get(Option.PLUGIN)) != null) {
                void var17_64;
                object4 = JavacProcessingEnvironment.instance(context);
                object3 = ((JavacProcessingEnvironment)object4).getProcessorClassLoader();
                object2 = ServiceLoader.load(Plugin.class, (ClassLoader)object3);
                object = new LinkedHashSet();
                String[] object6 = string.split("\\x00");
                int javaFileObject = object6.length;
                boolean bl4 = false;
                while (var17_64 < javaFileObject) {
                    String string2 = object6[var17_64];
                    object.add(List.from(string2.split("\\s+")));
                    ++var17_64;
                }
                Object var15_51 = null;
                for (Plugin plugin : object2) {
                    Iterator iterator2 = object.iterator();
                    while (iterator2.hasNext()) {
                        List list2 = (List)iterator2.next();
                        if (!plugin.getName().equals(list2.head)) continue;
                        object.remove(list2);
                        try {
                            void var15_52;
                            if (var15_52 == null) {
                                JavacTask javacTask = JavacTask.instance((ProcessingEnvironment)object4);
                            }
                            plugin.init((JavacTask)var15_52, list2.tail.toArray(new String[list2.tail.size()]));
                        } catch (Throwable throwable) {
                            if (this.apiMode) {
                                throw new RuntimeException(throwable);
                            }
                            this.pluginMessage(throwable);
                            Result result = Result.SYSERR;
                            if (javaCompiler != null) {
                                try {
                                    javaCompiler.close();
                                } catch (ClientCodeException clientCodeException) {
                                    throw new RuntimeException(clientCodeException.getCause());
                                }
                            }
                            this.filenames = null;
                            this.options = null;
                            return result;
                        }
                    }
                }
                Iterator iterator3 = object.iterator();
                while (iterator3.hasNext()) {
                    List list3 = (List)iterator3.next();
                    this.log.printLines(Log.PrefixKind.JAVAC, "msg.plugin.not.found", list3.head);
                }
            }
            javaCompiler = JavaCompiler.instance(context);
            object4 = this.options.get(Option.XDOCLINT);
            object3 = this.options.get(Option.XDOCLINT_CUSTOM);
            if (object4 != null || object3 != null) {
                object2 = new LinkedHashSet();
                if (object4 != null) {
                    object2.add((String)"-Xmsgs");
                }
                if (object3 != null) {
                    void var16_60;
                    object = ((String)object3).split("\\s+");
                    int n = ((String[])object).length;
                    boolean bl5 = false;
                    while (var16_60 < n) {
                        Object object5 = object[var16_60];
                        if (!((String)object5).isEmpty()) {
                            object2.add(((String)object5).replace(Option.XDOCLINT_CUSTOM.text, "-Xmsgs:"));
                        }
                        ++var16_60;
                    }
                }
                if (object2.size() != 1 || !((String)object2.iterator().next()).equals("-Xmsgs:none")) {
                    object = BasicJavacTask.instance(context);
                    object2.add((String)"-XimplicitHeaders:2");
                    new DocLint().init((JavacTask)object, object2.toArray((String[])new String[object2.size()]));
                    javaCompiler.keepComments = true;
                }
            }
            this.fileManager = context.get(JavaFileManager.class);
            if (!collection.isEmpty()) {
                javaCompiler = JavaCompiler.instance(context);
                object2 = List.nil();
                object = (JavacFileManager)this.fileManager;
                for (JavaFileObject javaFileObject : ((JavacFileManager)object).getJavaFileObjectsFromFiles(collection)) {
                    object2 = ((List)object2).prepend(javaFileObject);
                }
                for (JavaFileObject javaFileObject : object2) {
                    list = list.prepend(javaFileObject);
                }
            }
            javaCompiler.compile(list, this.classnames.toList(), iterable);
            if (this.log.expectDiagKeys != null) {
                if (this.log.expectDiagKeys.isEmpty()) {
                    this.log.printRawLines("all expected diagnostics found");
                    object2 = Result.OK;
                    return object2;
                }
                this.log.printRawLines("expected diagnostic keys not found: " + this.log.expectDiagKeys);
                object2 = Result.ERROR;
                return object2;
            }
            if (javaCompiler.errorCount() != 0) {
                object2 = Result.ERROR;
                return object2;
            }
        } catch (IOException iOException) {
            this.ioMessage(iOException);
            Result result = Result.SYSERR;
            return result;
        } catch (OutOfMemoryError outOfMemoryError) {
            this.resourceMessage(outOfMemoryError);
            Result result = Result.SYSERR;
            return result;
        } catch (StackOverflowError stackOverflowError) {
            this.resourceMessage(stackOverflowError);
            Result result = Result.SYSERR;
            return result;
        } catch (FatalError fatalError) {
            this.feMessage(fatalError);
            Result result = Result.SYSERR;
            return result;
        } catch (AnnotationProcessingError annotationProcessingError) {
            if (this.apiMode) {
                throw new RuntimeException(annotationProcessingError.getCause());
            }
            this.apMessage(annotationProcessingError);
            Result result = Result.SYSERR;
            return result;
        } catch (ClientCodeException clientCodeException) {
            throw new RuntimeException(clientCodeException.getCause());
        } catch (PropagatedException propagatedException) {
            throw propagatedException.getCause();
        } catch (Throwable throwable) {
            if (javaCompiler == null || javaCompiler.errorCount() == 0 || this.options == null || this.options.isSet("dev")) {
                this.bugMessage(throwable);
            }
            Result result = Result.ABNORMAL;
            return result;
        } finally {
            if (javaCompiler != null) {
                try {
                    javaCompiler.close();
                } catch (ClientCodeException clientCodeException) {
                    throw new RuntimeException(clientCodeException.getCause());
                }
            }
            this.filenames = null;
            this.options = null;
        }
        return Result.OK;
    }

    void bugMessage(Throwable throwable) {
        this.log.printLines(Log.PrefixKind.JAVAC, "msg.bug", JavaCompiler.version());
        throwable.printStackTrace(this.log.getWriter(Log.WriterKind.NOTICE));
    }

    void feMessage(Throwable throwable) {
        this.log.printRawLines(throwable.getMessage());
        if (throwable.getCause() != null && this.options.isSet("dev")) {
            throwable.getCause().printStackTrace(this.log.getWriter(Log.WriterKind.NOTICE));
        }
    }

    void ioMessage(Throwable throwable) {
        this.log.printLines(Log.PrefixKind.JAVAC, "msg.io", new Object[0]);
        throwable.printStackTrace(this.log.getWriter(Log.WriterKind.NOTICE));
    }

    void resourceMessage(Throwable throwable) {
        this.log.printLines(Log.PrefixKind.JAVAC, "msg.resource", new Object[0]);
        throwable.printStackTrace(this.log.getWriter(Log.WriterKind.NOTICE));
    }

    void apMessage(AnnotationProcessingError annotationProcessingError) {
        this.log.printLines(Log.PrefixKind.JAVAC, "msg.proc.annotation.uncaught.exception", new Object[0]);
        annotationProcessingError.getCause().printStackTrace(this.log.getWriter(Log.WriterKind.NOTICE));
    }

    void pluginMessage(Throwable throwable) {
        this.log.printLines(Log.PrefixKind.JAVAC, "msg.plugin.uncaught.exception", new Object[0]);
        throwable.printStackTrace(this.log.getWriter(Log.WriterKind.NOTICE));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void showClass(String string) {
        PrintWriter printWriter = this.log.getWriter(Log.WriterKind.NOTICE);
        printWriter.println("javac: show class: " + string);
        URL uRL = this.getClass().getResource('/' + string.replace('.', '/') + ".class");
        if (uRL == null) {
            printWriter.println("  class not found");
        } else {
            printWriter.println("  " + uRL);
            try {
                byte[] byArray;
                Object object;
                MessageDigest messageDigest = MessageDigest.getInstance("MD5");
                try (DigestInputStream digestInputStream = new DigestInputStream(uRL.openStream(), messageDigest);){
                    int n;
                    object = new byte[8192];
                    while ((n = digestInputStream.read((byte[])object)) > 0) {
                    }
                    byArray = messageDigest.digest();
                }
                object = new StringBuilder();
                for (byte by : byArray) {
                    ((StringBuilder)object).append(String.format("%02x", by));
                }
                printWriter.println("  MD5 checksum: " + object);
            } catch (Exception exception) {
                printWriter.println("  cannot compute digest: " + exception);
            }
        }
    }

    public static enum Result {
        OK(0),
        ERROR(1),
        CMDERR(2),
        SYSERR(3),
        ABNORMAL(4);

        public final int exitCode;

        private Result(int n2) {
            this.exitCode = n2;
        }

        public boolean isOK() {
            return this.exitCode == 0;
        }
    }
}

