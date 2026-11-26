/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wscompile;

import com.sun.tools.internal.ws.processor.model.Model;
import com.sun.tools.internal.ws.wscompile.BadCommandLineException;
import com.sun.tools.internal.ws.wscompile.ErrorReceiver;
import com.sun.tools.internal.ws.wscompile.Options;
import com.sun.tools.internal.ws.wscompile.WsimportOptions;
import java.io.IOException;
import org.xml.sax.SAXException;

public abstract class Plugin {
    public abstract String getOptionName();

    public abstract String getUsage();

    public int parseArgument(Options opt, String[] args2, int i) throws BadCommandLineException, IOException {
        return 0;
    }

    public void onActivated(Options opts) throws BadCommandLineException {
    }

    public abstract boolean run(Model var1, WsimportOptions var2, ErrorReceiver var3) throws SAXException;
}

