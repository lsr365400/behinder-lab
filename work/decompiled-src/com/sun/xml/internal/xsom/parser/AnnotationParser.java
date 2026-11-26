/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.parser;

import com.sun.xml.internal.xsom.parser.AnnotationContext;
import org.xml.sax.ContentHandler;
import org.xml.sax.EntityResolver;
import org.xml.sax.ErrorHandler;

public abstract class AnnotationParser {
    public abstract ContentHandler getContentHandler(AnnotationContext var1, String var2, ErrorHandler var3, EntityResolver var4);

    public abstract Object getResult(Object var1);
}

