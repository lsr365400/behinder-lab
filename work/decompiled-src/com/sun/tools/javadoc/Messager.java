/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.DocErrorReporter;
import com.sun.javadoc.SourcePosition;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.JavacMessages;
import com.sun.tools.javac.util.Log;
import java.io.PrintWriter;
import java.util.Locale;

public class Messager
extends Log
implements DocErrorReporter {
    public static final SourcePosition NOPOS = null;
    final String programName;
    private Locale locale;
    private final JavacMessages messages;
    private final JCDiagnostic.Factory javadocDiags;
    static final PrintWriter defaultErrWriter = new PrintWriter(System.err);
    static final PrintWriter defaultWarnWriter = new PrintWriter(System.err);
    static final PrintWriter defaultNoticeWriter = new PrintWriter(System.out);

    public static Messager instance0(Context context) {
        Log log = (Log)context.get(logKey);
        if (log == null || !(log instanceof Messager)) {
            throw new InternalError("no messager instance!");
        }
        return (Messager)log;
    }

    public static void preRegister(Context context, final String string) {
        context.put(logKey, new Context.Factory<Log>(){

            @Override
            public Log make(Context context) {
                return new Messager(context, string);
            }
        });
    }

    public static void preRegister(Context context, final String string, final PrintWriter printWriter, final PrintWriter printWriter2, final PrintWriter printWriter3) {
        context.put(logKey, new Context.Factory<Log>(){

            @Override
            public Log make(Context context) {
                return new Messager(context, string, printWriter, printWriter2, printWriter3);
            }
        });
    }

    protected Messager(Context context, String string) {
        this(context, string, defaultErrWriter, defaultWarnWriter, defaultNoticeWriter);
    }

    protected Messager(Context context, String string, PrintWriter printWriter, PrintWriter printWriter2, PrintWriter printWriter3) {
        super(context, printWriter, printWriter2, printWriter3);
        this.messages = JavacMessages.instance(context);
        this.messages.add("com.sun.tools.javadoc.resources.javadoc");
        this.javadocDiags = new JCDiagnostic.Factory(this.messages, "javadoc");
        this.programName = string;
    }

    public void setLocale(Locale locale) {
        this.locale = locale;
    }

    String getText(String string, Object ... objectArray) {
        return this.messages.getLocalizedString(this.locale, string, objectArray);
    }

    @Override
    public void printError(String string) {
        this.printError(null, string);
    }

    @Override
    public void printError(SourcePosition sourcePosition, String string) {
        if (this.diagListener != null) {
            this.report(JCDiagnostic.DiagnosticType.ERROR, sourcePosition, string);
            return;
        }
        if (this.nerrors < this.MaxErrors) {
            String string2 = sourcePosition == null ? this.programName : sourcePosition.toString();
            this.errWriter.println(string2 + ": " + this.getText("javadoc.error", new Object[0]) + " - " + string);
            this.errWriter.flush();
            this.prompt();
            ++this.nerrors;
        }
    }

    @Override
    public void printWarning(String string) {
        this.printWarning(null, string);
    }

    @Override
    public void printWarning(SourcePosition sourcePosition, String string) {
        if (this.diagListener != null) {
            this.report(JCDiagnostic.DiagnosticType.WARNING, sourcePosition, string);
            return;
        }
        if (this.nwarnings < this.MaxWarnings) {
            String string2 = sourcePosition == null ? this.programName : sourcePosition.toString();
            this.warnWriter.println(string2 + ": " + this.getText("javadoc.warning", new Object[0]) + " - " + string);
            this.warnWriter.flush();
            ++this.nwarnings;
        }
    }

    @Override
    public void printNotice(String string) {
        this.printNotice(null, string);
    }

    @Override
    public void printNotice(SourcePosition sourcePosition, String string) {
        if (this.diagListener != null) {
            this.report(JCDiagnostic.DiagnosticType.NOTE, sourcePosition, string);
            return;
        }
        if (sourcePosition == null) {
            this.noticeWriter.println(string);
        } else {
            this.noticeWriter.println(sourcePosition + ": " + string);
        }
        this.noticeWriter.flush();
    }

    public void error(SourcePosition sourcePosition, String string, Object ... objectArray) {
        this.printError(sourcePosition, this.getText(string, objectArray));
    }

    public void warning(SourcePosition sourcePosition, String string, Object ... objectArray) {
        this.printWarning(sourcePosition, this.getText(string, objectArray));
    }

    public void notice(String string, Object ... objectArray) {
        this.printNotice(this.getText(string, objectArray));
    }

    public int nerrors() {
        return this.nerrors;
    }

    public int nwarnings() {
        return this.nwarnings;
    }

    public void exitNotice() {
        if (this.nerrors > 0) {
            this.notice(this.nerrors > 1 ? "main.errors" : "main.error", "" + this.nerrors);
        }
        if (this.nwarnings > 0) {
            this.notice(this.nwarnings > 1 ? "main.warnings" : "main.warning", "" + this.nwarnings);
        }
    }

    public void exit() {
        throw new ExitJavadoc();
    }

    private void report(JCDiagnostic.DiagnosticType diagnosticType, SourcePosition sourcePosition, String string) {
        switch (diagnosticType) {
            case ERROR: 
            case WARNING: {
                Object object = sourcePosition == null ? this.programName : sourcePosition;
                this.report(this.javadocDiags.create(diagnosticType, null, null, "msg", object, string));
                break;
            }
            case NOTE: {
                String string2 = sourcePosition == null ? "msg" : "pos.msg";
                this.report(this.javadocDiags.create(diagnosticType, null, null, string2, sourcePosition, string));
                break;
            }
            default: {
                throw new IllegalArgumentException(diagnosticType.toString());
            }
        }
    }

    public class ExitJavadoc
    extends Error {
        private static final long serialVersionUID = 0L;
    }
}

