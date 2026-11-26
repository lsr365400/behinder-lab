/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

import com.sun.tools.internal.xjc.api.SchemaCompiler;
import com.sun.tools.internal.xjc.api.impl.s2j.SchemaCompilerImpl;
import com.sun.xml.internal.bind.api.impl.NameConverter;

public final class XJC {
    public static SchemaCompiler createSchemaCompiler() {
        return new SchemaCompilerImpl();
    }

    public static String getDefaultPackageName(String namespaceUri) {
        if (namespaceUri == null) {
            throw new IllegalArgumentException();
        }
        return NameConverter.standard.toPackageName(namespaceUri);
    }
}

