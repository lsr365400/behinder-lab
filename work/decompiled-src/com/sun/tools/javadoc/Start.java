/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.LanguageVersion;
import com.sun.javadoc.RootDoc;
import com.sun.tools.javac.main.CommandLine;
import com.sun.tools.javac.util.ClientCodeException;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Options;
import com.sun.tools.javadoc.DocletInvoker;
import com.sun.tools.javadoc.JavadocTool;
import com.sun.tools.javadoc.Messager;
import com.sun.tools.javadoc.ToolOption;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;

public class Start
extends ToolOption.Helper {
    private final Context context;
    private final String defaultDocletClassName;
    private final ClassLoader docletParentClassLoader;
    private static final String javadocName = "javadoc";
    private static final String standardDocletClassName = "com.sun.tools.doclets.standard.Standard";
    private long defaultFilter = 5L;
    private final Messager messager;
    private DocletInvoker docletInvoker;
    private boolean apiMode;

    Start(String string, PrintWriter printWriter, PrintWriter printWriter2, PrintWriter printWriter3, String string2) {
        this(string, printWriter, printWriter2, printWriter3, string2, null);
    }

    Start(String string, PrintWriter printWriter, PrintWriter printWriter2, PrintWriter printWriter3, String string2, ClassLoader classLoader) {
        this.context = new Context();
        this.messager = new Messager(this.context, string, printWriter, printWriter2, printWriter3);
        this.defaultDocletClassName = string2;
        this.docletParentClassLoader = classLoader;
    }

    Start(String string, String string2) {
        this(string, string2, null);
    }

    Start(String string, String string2, ClassLoader classLoader) {
        this.context = new Context();
        this.messager = new Messager(this.context, string);
        this.defaultDocletClassName = string2;
        this.docletParentClassLoader = classLoader;
    }

    Start(String string, ClassLoader classLoader) {
        this(string, standardDocletClassName, classLoader);
    }

    Start(String string) {
        this(string, standardDocletClassName);
    }

    Start(ClassLoader classLoader) {
        this(javadocName, classLoader);
    }

    Start() {
        this(javadocName);
    }

    public Start(Context context) {
        PrintWriter printWriter;
        context.getClass();
        this.context = context;
        this.apiMode = true;
        this.defaultDocletClassName = standardDocletClassName;
        this.docletParentClassLoader = null;
        Log log = context.get(Log.logKey);
        this.messager = log instanceof Messager ? (Messager)log : ((printWriter = context.get(Log.outKey)) == null ? new Messager(context, javadocName) : new Messager(context, javadocName, printWriter, printWriter, printWriter));
    }

    @Override
    void usage() {
        this.usage(true);
    }

    void usage(boolean bl) {
        this.usage("main.usage", "-help", null, bl);
    }

    @Override
    void Xusage() {
        this.Xusage(true);
    }

    void Xusage(boolean bl) {
        this.usage("main.Xusage", "-X", "main.Xusage.foot", bl);
    }

    private void usage(String string, String string2, String string3, boolean bl) {
        this.messager.notice(string, new Object[0]);
        if (this.docletInvoker != null) {
            this.docletInvoker.optionLength(string2);
        }
        if (string3 != null) {
            this.messager.notice(string3, new Object[0]);
        }
        if (bl) {
            this.exit();
        }
    }

    private void exit() {
        this.messager.exit();
    }

    int begin(String ... stringArray) {
        boolean bl = this.begin(null, stringArray, Collections.emptySet());
        return bl ? 0 : 1;
    }

    public boolean begin(Class<?> clazz, Iterable<String> iterable, Iterable<? extends JavaFileObject> iterable2) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string : iterable) {
            arrayList.add(string);
        }
        return this.begin(clazz, arrayList.toArray(new String[arrayList.size()]), iterable2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean begin(Class<?> clazz, String[] stringArray, Iterable<? extends JavaFileObject> iterable) {
        boolean bl = false;
        try {
            bl = !this.parseAndExecute(clazz, stringArray, iterable);
        } catch (Messager.ExitJavadoc exitJavadoc) {
        } catch (OutOfMemoryError outOfMemoryError) {
            this.messager.error(Messager.NOPOS, "main.out.of.memory", new Object[0]);
            bl = true;
        } catch (ClientCodeException clientCodeException) {
            throw clientCodeException;
        } catch (Error error) {
            error.printStackTrace(System.err);
            this.messager.error(Messager.NOPOS, "main.fatal.error", new Object[0]);
            bl = true;
        } catch (Exception exception) {
            exception.printStackTrace(System.err);
            this.messager.error(Messager.NOPOS, "main.fatal.exception", new Object[0]);
            bl = true;
        } finally {
            this.messager.exitNotice();
            this.messager.flush();
        }
        bl |= this.messager.nerrors() > 0;
        return !(bl |= this.rejectWarnings && this.messager.nwarnings() > 0);
    }

    private boolean parseAndExecute(Class<?> clazz, String[] stringArray, Iterable<? extends JavaFileObject> iterable) throws IOException {
        boolean bl;
        JavadocTool javadocTool;
        Object object;
        Object object2;
        long l = System.currentTimeMillis();
        ListBuffer<String> listBuffer = new ListBuffer<String>();
        try {
            stringArray = CommandLine.parse(stringArray);
        } catch (FileNotFoundException fileNotFoundException) {
            this.messager.error(Messager.NOPOS, "main.cant.read", fileNotFoundException.getMessage());
            this.exit();
        } catch (IOException iOException) {
            iOException.printStackTrace(System.err);
            this.exit();
        }
        JavaFileManager javaFileManager = this.context.get(JavaFileManager.class);
        this.setDocletInvoker(clazz, javaFileManager, stringArray);
        this.compOpts = Options.instance(this.context);
        this.compOpts.put("-Xlint:-options", "-Xlint:-options");
        for (int i = 0; i < stringArray.length; ++i) {
            object2 = stringArray[i];
            object = ToolOption.get(object2);
            if (object != null) {
                if (object == ToolOption.LOCALE && i > 0) {
                    this.usageError("main.locale_first", new Object[0]);
                }
                if (object.hasArg) {
                    this.oneArg(stringArray, i++);
                    object.process(this, stringArray[i]);
                    continue;
                }
                this.setOption((String)object2);
                object.process(this);
                continue;
            }
            if (object2.startsWith("-XD")) {
                String string = object2.substring("-XD".length());
                int n = string.indexOf(61);
                String string2 = n < 0 ? string : string.substring(0, n);
                String string3 = n < 0 ? string : string.substring(n + 1);
                this.compOpts.put(string2, string3);
                continue;
            }
            if (object2.startsWith("-")) {
                int n = this.docletInvoker.optionLength((String)object2);
                if (n < 0) {
                    this.exit();
                    continue;
                }
                if (n == 0) {
                    this.usageError("main.invalid_flag", object2);
                    continue;
                }
                if (i + n > stringArray.length) {
                    this.usageError("main.requires_argument", object2);
                }
                ListBuffer<String> listBuffer2 = new ListBuffer<String>();
                for (int j = 0; j < n - 1; ++j) {
                    listBuffer2.append(stringArray[++i]);
                }
                this.setOption((String)object2, listBuffer2.toList());
                continue;
            }
            listBuffer.append((String)object2);
        }
        this.compOpts.notifyListeners();
        if (listBuffer.isEmpty() && this.subPackages.isEmpty() && this.isEmpty(iterable)) {
            this.usageError("main.No_packages_or_classes_specified", new Object[0]);
        }
        if (!this.docletInvoker.validOptions(this.options.toList())) {
            this.exit();
        }
        if ((javadocTool = JavadocTool.make0(this.context)) == null) {
            return false;
        }
        if (this.showAccess == null) {
            this.setFilter(this.defaultFilter);
        }
        object2 = this.docletInvoker.languageVersion();
        object = javadocTool.getRootDocImpl(this.docLocale, this.encoding, this.showAccess, listBuffer.toList(), this.options.toList(), iterable, this.breakiterator, this.subPackages.toList(), this.excludedPackages.toList(), this.docClasses, object2 == null || object2 == LanguageVersion.JAVA_1_1, this.quiet);
        javadocTool = null;
        boolean bl2 = bl = object != null;
        if (bl) {
            bl = this.docletInvoker.start((RootDoc)object);
        }
        if (this.compOpts.get("-verbose") != null) {
            l = System.currentTimeMillis() - l;
            this.messager.notice("main.done_in", Long.toString(l));
        }
        return bl;
    }

    private <T> boolean isEmpty(Iterable<T> iterable) {
        return !iterable.iterator().hasNext();
    }

    private void setDocletInvoker(Class<?> clazz, JavaFileManager javaFileManager, String[] stringArray) {
        if (clazz != null) {
            this.docletInvoker = new DocletInvoker(this.messager, clazz, this.apiMode);
            return;
        }
        String string = null;
        String string2 = null;
        for (int i = 0; i < stringArray.length; ++i) {
            String string3 = stringArray[i];
            if (string3.equals(ToolOption.DOCLET.opt)) {
                this.oneArg(stringArray, i++);
                if (string != null) {
                    this.usageError("main.more_than_one_doclet_specified_0_and_1", string, stringArray[i]);
                }
                string = stringArray[i];
                continue;
            }
            if (!string3.equals(ToolOption.DOCLETPATH.opt)) continue;
            this.oneArg(stringArray, i++);
            string2 = string2 == null ? stringArray[i] : string2 + File.pathSeparator + stringArray[i];
        }
        if (string == null) {
            string = this.defaultDocletClassName;
        }
        this.docletInvoker = new DocletInvoker(this.messager, javaFileManager, string, string2, this.docletParentClassLoader, this.apiMode);
    }

    private void oneArg(String[] stringArray, int n) {
        if (n + 1 < stringArray.length) {
            this.setOption(stringArray[n], stringArray[n + 1]);
        } else {
            this.usageError("main.requires_argument", stringArray[n]);
        }
    }

    @Override
    void usageError(String string, Object ... objectArray) {
        this.messager.error(Messager.NOPOS, string, objectArray);
        this.usage(true);
    }

    private void setOption(String string) {
        String[] stringArray = new String[]{string};
        this.options.append(stringArray);
    }

    private void setOption(String string, String string2) {
        String[] stringArray = new String[]{string, string2};
        this.options.append(stringArray);
    }

    private void setOption(String string, List<String> list) {
        String[] stringArray = new String[list.length() + 1];
        int n = 0;
        stringArray[n++] = string;
        List<String> list2 = list;
        while (list2.nonEmpty()) {
            stringArray[n++] = (String)list2.head;
            list2 = list2.tail;
        }
        this.options.append(stringArray);
    }
}

