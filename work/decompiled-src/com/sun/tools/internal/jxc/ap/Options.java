/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.jxc.ap;

import com.sun.tools.internal.jxc.ap.Messages;
import com.sun.tools.internal.xjc.BadCommandLineException;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Options {
    public static final String DISABLE_XML_SECURITY = "-disableXmlSecurity";
    public String classpath = System.getenv("CLASSPATH");
    public File targetDir = null;
    public File episodeFile = null;
    private boolean disableXmlSecurity = false;
    public String encoding = null;
    public final List<String> arguments = new ArrayList<String>();

    public void parseArguments(String[] args2) throws BadCommandLineException {
        for (int i = 0; i < args2.length; ++i) {
            if (args2[i].charAt(0) == '-') {
                int j = this.parseArgument(args2, i);
                if (j == 0) {
                    throw new BadCommandLineException(Messages.UNRECOGNIZED_PARAMETER.format(args2[i]));
                }
                i += j;
                continue;
            }
            this.arguments.add(args2[i]);
        }
    }

    private int parseArgument(String[] args2, int i) throws BadCommandLineException {
        if (args2[i].equals("-d")) {
            if (i == args2.length - 1) {
                throw new BadCommandLineException(Messages.OPERAND_MISSING.format(args2[i]));
            }
            this.targetDir = new File(args2[++i]);
            if (!this.targetDir.exists()) {
                throw new BadCommandLineException(Messages.NON_EXISTENT_FILE.format(this.targetDir));
            }
            return 1;
        }
        if (args2[i].equals("-episode")) {
            if (i == args2.length - 1) {
                throw new BadCommandLineException(Messages.OPERAND_MISSING.format(args2[i]));
            }
            this.episodeFile = new File(args2[++i]);
            return 1;
        }
        if (args2[i].equals(DISABLE_XML_SECURITY)) {
            if (i == args2.length - 1) {
                throw new BadCommandLineException(Messages.OPERAND_MISSING.format(args2[i]));
            }
            this.disableXmlSecurity = true;
            return 1;
        }
        if (args2[i].equals("-encoding")) {
            if (i == args2.length - 1) {
                throw new BadCommandLineException(Messages.OPERAND_MISSING.format(args2[i]));
            }
            this.encoding = args2[++i];
            return 1;
        }
        if (args2[i].equals("-cp") || args2[i].equals("-classpath")) {
            if (i == args2.length - 1) {
                throw new BadCommandLineException(Messages.OPERAND_MISSING.format(args2[i]));
            }
            this.classpath = args2[++i];
            return 1;
        }
        return 0;
    }

    public boolean isDisableXmlSecurity() {
        return this.disableXmlSecurity;
    }
}

