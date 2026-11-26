/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.relaxng;

import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.reader.xmlschema.SimpleTypeBuilder;
import java.util.HashMap;
import java.util.Map;

final class DatatypeLib {
    public final String nsUri;
    private final Map<String, TypeUse> types = new HashMap<String, TypeUse>();
    public static final DatatypeLib BUILTIN = new DatatypeLib("");
    public static final DatatypeLib XMLSCHEMA = new DatatypeLib("http://www.w3.org/2001/XMLSchema-datatypes");

    public DatatypeLib(String nsUri) {
        this.nsUri = nsUri;
    }

    TypeUse get(String name) {
        return this.types.get(name);
    }

    static {
        DatatypeLib.BUILTIN.types.put("token", CBuiltinLeafInfo.TOKEN);
        DatatypeLib.BUILTIN.types.put("string", CBuiltinLeafInfo.STRING);
        DatatypeLib.XMLSCHEMA.types.putAll(SimpleTypeBuilder.builtinConversions);
    }
}

