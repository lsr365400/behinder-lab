/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.SchemaBuilder;
import com.sun.xml.internal.rngom.ast.util.CheckingSchemaBuilder;
import com.sun.xml.internal.rngom.digested.DSchemaBuilderImpl;
import com.sun.xml.internal.rngom.parse.Parseable;
import com.sun.xml.internal.rngom.parse.compact.CompactParseable;
import com.sun.xml.internal.rngom.parse.xml.SAXParseable;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

public class Main {
    public static void main(String[] args2) throws Exception {
        DefaultHandler eh = new DefaultHandler(){

            @Override
            public void error(SAXParseException e) throws SAXException {
                throw e;
            }
        };
        Parseable p = args2[0].endsWith(".rng") ? new SAXParseable(new InputSource(args2[0]), eh) : new CompactParseable(new InputSource(args2[0]), eh);
        CheckingSchemaBuilder sb = new CheckingSchemaBuilder((SchemaBuilder)new DSchemaBuilderImpl(), eh);
        try {
            p.parse(sb);
        } catch (BuildException e) {
            SAXException se;
            if (e.getCause() instanceof SAXException && (se = (SAXException)e.getCause()).getException() != null) {
                se.getException().printStackTrace();
            }
            throw e;
        }
    }
}

