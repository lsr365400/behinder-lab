/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc;

import com.sun.istack.internal.NotNull;
import com.sun.istack.internal.Nullable;
import com.sun.tools.internal.xjc.BadCommandLineException;
import com.sun.tools.internal.xjc.ConsoleErrorReporter;
import com.sun.tools.internal.xjc.Messages;
import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.Plugin;
import com.sun.tools.internal.xjc.XJCListener;
import com.sun.tools.internal.xjc.util.NullStream;
import com.sun.tools.internal.xjc.util.Util;
import java.io.PrintStream;
import org.xml.sax.SAXParseException;

public class Driver {
    public static void main(final String[] args2) throws Exception {
        try {
            System.setProperty("java.net.useSystemProxies", "true");
        } catch (SecurityException securityException) {
            // empty catch block
        }
        if (Util.getSystemProperty(Driver.class, "noThreadSwap") != null) {
            Driver._main(args2);
        }
        final Throwable[] ex = new Throwable[1];
        Thread th = new Thread(){

            @Override
            public void run() {
                try {
                    Driver._main(args2);
                } catch (Throwable e) {
                    ex[0] = e;
                }
            }
        };
        th.start();
        th.join();
        if (ex[0] != null) {
            if (ex[0] instanceof Exception) {
                throw (Exception)ex[0];
            }
            throw (Error)ex[0];
        }
    }

    private static void _main(String[] args2) throws Exception {
        try {
            System.exit(Driver.run(args2, System.out, System.out));
        } catch (BadCommandLineException e) {
            if (e.getMessage() != null) {
                System.out.println(e.getMessage());
                System.out.println();
            }
            Driver.usage(e.getOptions(), false);
            System.exit(-1);
        }
    }

    public static int run(String[] args2, final PrintStream status, final PrintStream out) throws Exception {
        class Listener
        extends XJCListener {
            ConsoleErrorReporter cer;

            Listener() {
                this.cer = new ConsoleErrorReporter(out == null ? new PrintStream(new NullStream()) : out);
            }

            @Override
            public void generatedFile(String fileName, int count, int total) {
                this.message(fileName);
            }

            @Override
            public void message(String msg) {
                if (status != null) {
                    status.println(msg);
                }
            }

            @Override
            public void error(SAXParseException exception) {
                this.cer.error(exception);
            }

            @Override
            public void fatalError(SAXParseException exception) {
                this.cer.fatalError(exception);
            }

            @Override
            public void warning(SAXParseException exception) {
                this.cer.warning(exception);
            }

            @Override
            public void info(SAXParseException exception) {
                this.cer.info(exception);
            }
        }
        return Driver.run(args2, new Listener());
    }

    /*
     * Exception decompiling
     */
    public static int run(String[] args, @NotNull XJCListener listener) throws BadCommandLineException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [24[CATCHBLOCK]], but top level block is 3[TRYBLOCK]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:538)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         *     at async.DecompilerRunnable.cfrDecompilation(DecompilerRunnable.java:348)
         *     at async.DecompilerRunnable.call(DecompilerRunnable.java:309)
         *     at async.DecompilerRunnable.call(DecompilerRunnable.java:31)
         *     at java.util.concurrent.FutureTask.run(FutureTask.java:266)
         *     at java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1149)
         *     at java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:624)
         *     at java.lang.Thread.run(Thread.java:750)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    public static String getBuildID() {
        return Messages.format("Driver.BuildID", new Object[0]);
    }

    public static void usage(@Nullable Options opts, boolean privateUsage) {
        System.out.println(Messages.format("Driver.Public.Usage", new Object[0]));
        if (privateUsage) {
            System.out.println(Messages.format("Driver.Private.Usage", new Object[0]));
        }
        if (opts != null && !opts.getAllPlugins().isEmpty()) {
            System.out.println(Messages.format("Driver.AddonUsage", new Object[0]));
            for (Plugin p : opts.getAllPlugins()) {
                System.out.println(p.getUsage());
            }
        }
    }

    private static enum Mode {
        CODE,
        SIGNATURE,
        FOREST,
        DRYRUN,
        ZIP,
        GBIND;

    }

    static class OptionsEx
    extends Options {
        protected Mode mode = Mode.CODE;
        public boolean noNS = false;

        OptionsEx() {
        }

        @Override
        public int parseArgument(String[] args2, int i) throws BadCommandLineException {
            if (args2[i].equals("-noNS")) {
                this.noNS = true;
                return 1;
            }
            if (args2[i].equals("-mode")) {
                if (++i == args2.length) {
                    throw new BadCommandLineException(Messages.format("Driver.MissingModeOperand", new Object[0]));
                }
                String mstr = args2[i].toLowerCase();
                for (Mode m : Mode.values()) {
                    if (!m.name().toLowerCase().startsWith(mstr) || mstr.length() <= 2) continue;
                    this.mode = m;
                    return 2;
                }
                throw new BadCommandLineException(Messages.format("Driver.UnrecognizedMode", args2[i]));
            }
            if (args2[i].equals("-help")) {
                Driver.usage(this, false);
                throw new WeAreDone();
            }
            if (args2[i].equals("-private")) {
                Driver.usage(this, true);
                throw new WeAreDone();
            }
            return super.parseArgument(args2, i);
        }
    }

    private static final class WeAreDone
    extends BadCommandLineException {
        private WeAreDone() {
        }
    }
}

