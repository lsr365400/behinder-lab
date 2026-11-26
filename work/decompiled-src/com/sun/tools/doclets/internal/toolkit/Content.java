/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

public abstract class Content {
    public String toString() {
        StringWriter stringWriter = new StringWriter();
        try {
            this.write(stringWriter, true);
        } catch (IOException iOException) {
            throw new DocletAbortException(iOException);
        }
        return stringWriter.toString();
    }

    public abstract void addContent(Content var1);

    public abstract void addContent(String var1);

    public abstract boolean write(Writer var1, boolean var2) throws IOException;

    public abstract boolean isEmpty();

    public boolean isValid() {
        return !this.isEmpty();
    }

    public int charCount() {
        return 0;
    }

    protected static <T> T nullCheck(T t2) {
        t2.getClass();
        return t2;
    }
}

