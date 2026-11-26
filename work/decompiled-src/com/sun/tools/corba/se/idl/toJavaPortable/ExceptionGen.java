/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.ExceptionEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.StructGen;
import java.io.PrintWriter;
import java.util.Hashtable;

public class ExceptionGen
extends StructGen
implements com.sun.tools.corba.se.idl.ExceptionGen {
    public ExceptionGen() {
        super(true);
    }

    @Override
    public void generate(Hashtable hashtable, ExceptionEntry exceptionEntry, PrintWriter printWriter) {
        super.generate(hashtable, exceptionEntry, printWriter);
    }
}

