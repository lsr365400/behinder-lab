/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.PragmaHandler;
import com.sun.tools.corba.se.idl.Util;
import java.io.IOException;

class NoPragma
extends PragmaHandler {
    NoPragma() {
    }

    @Override
    public boolean process(String string, String string2) throws IOException {
        this.parseException(Util.getMessage("Preprocessor.unknownPragma", string));
        this.skipToEOL();
        return true;
    }
}

