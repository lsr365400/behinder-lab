/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.parser;

import com.sun.xml.internal.xsom.XSSchema;
import java.util.Set;

public interface SchemaDocument {
    public String getSystemId();

    public String getTargetNamespace();

    public XSSchema getSchema();

    public Set<SchemaDocument> getReferencedDocuments();

    public Set<SchemaDocument> getIncludedDocuments();

    public Set<SchemaDocument> getImportedDocuments(String var1);

    public boolean includes(SchemaDocument var1);

    public boolean imports(SchemaDocument var1);

    public Set<SchemaDocument> getReferers();
}

