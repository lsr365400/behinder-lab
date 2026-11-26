/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.addon.sync;

import com.sun.codemodel.internal.JMethod;
import com.sun.tools.internal.xjc.BadCommandLineException;
import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.Plugin;
import com.sun.tools.internal.xjc.outline.ClassOutline;
import com.sun.tools.internal.xjc.outline.Outline;
import java.io.IOException;
import org.xml.sax.ErrorHandler;

public class SynchronizedMethodAddOn
extends Plugin {
    @Override
    public String getOptionName() {
        return "Xsync-methods";
    }

    @Override
    public String getUsage() {
        return "  -Xsync-methods     :  generate accessor methods with the 'synchronized' keyword";
    }

    @Override
    public int parseArgument(Options opt, String[] args2, int i) throws BadCommandLineException, IOException {
        return 0;
    }

    @Override
    public boolean run(Outline model, Options opt, ErrorHandler errorHandler) {
        for (ClassOutline classOutline : model.getClasses()) {
            this.augument(classOutline);
        }
        return true;
    }

    private void augument(ClassOutline co) {
        for (JMethod m : co.implClass.methods()) {
            m.getMods().setSynchronized(true);
        }
    }
}

