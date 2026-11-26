/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package org.relaxng.datatype;

import org.relaxng.datatype.DatatypeException;

public interface DatatypeStreamingValidator {
    public void addCharacters(char[] var1, int var2, int var3);

    public boolean isValid();

    public void checkValid() throws DatatypeException;
}

