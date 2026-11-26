/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javap;

import com.sun.tools.classfile.AccessFlags;
import com.sun.tools.javap.Context;
import com.sun.tools.javap.InstructionDetailWriter;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class Options {
    public boolean help;
    public boolean verbose;
    public boolean version;
    public boolean fullVersion;
    public boolean showFlags;
    public boolean showLineAndLocalVariableTables;
    public int showAccess;
    public Set<String> accessOptions = new HashSet<String>();
    public Set<InstructionDetailWriter.Kind> details = EnumSet.noneOf(InstructionDetailWriter.Kind.class);
    public boolean showDisassembled;
    public boolean showDescriptors;
    public boolean showAllAttrs;
    public boolean showConstants;
    public boolean sysInfo;
    public boolean showInnerClasses;
    public int indentWidth = 2;
    public int tabColumn = 40;

    public static Options instance(Context context) {
        Options options = context.get(Options.class);
        if (options == null) {
            options = new Options(context);
        }
        return options;
    }

    protected Options(Context context) {
        context.put(Options.class, this);
    }

    public boolean checkAccess(AccessFlags accessFlags) {
        boolean bl;
        boolean bl2 = accessFlags.is(1);
        boolean bl3 = accessFlags.is(4);
        boolean bl4 = accessFlags.is(2);
        boolean bl5 = bl = !bl2 && !bl3 && !bl4;
        if (this.showAccess == 1 && (bl3 || bl4 || bl)) {
            return false;
        }
        if (this.showAccess == 4 && (bl4 || bl)) {
            return false;
        }
        return this.showAccess != 0 || !bl4;
    }
}

