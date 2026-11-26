/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javap;

import com.sun.tools.classfile.Instruction;
import com.sun.tools.javap.BasicWriter;
import com.sun.tools.javap.Context;

public abstract class InstructionDetailWriter
extends BasicWriter {
    InstructionDetailWriter(Context context) {
        super(context);
    }

    abstract void writeDetails(Instruction var1);

    void flush() {
    }

    public static enum Kind {
        LOCAL_VARS("localVariables"),
        LOCAL_VAR_TYPES("localVariableTypes"),
        SOURCE("source"),
        STACKMAPS("stackMaps"),
        TRY_BLOCKS("tryBlocks"),
        TYPE_ANNOS("typeAnnotations");

        final String option;

        private Kind(String string2) {
            this.option = string2;
        }
    }
}

