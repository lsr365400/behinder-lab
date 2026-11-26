/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package org.relaxng.datatype;

public interface ValidationContext {
    public String resolveNamespacePrefix(String var1);

    public String getBaseUri();

    public boolean isUnparsedEntity(String var1);

    public boolean isNotation(String var1);
}

