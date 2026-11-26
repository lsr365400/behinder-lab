/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser;

import com.sun.xml.internal.xsom.impl.parser.Patch;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;

public interface PatcherManager {
    public void addPatcher(Patch var1);

    public void addErrorChecker(Patch var1);

    public void reportError(String var1, Locator var2) throws SAXException;

    public static interface Patcher {
        public void run() throws SAXException;
    }
}

