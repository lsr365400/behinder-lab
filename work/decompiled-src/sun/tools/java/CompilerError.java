/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

public class CompilerError
extends Error {
    Throwable e;

    public CompilerError(String string) {
        super(string);
        this.e = this;
    }

    public CompilerError(Exception exception) {
        super(exception.getMessage());
        this.e = exception;
    }

    @Override
    public void printStackTrace() {
        if (this.e == this) {
            super.printStackTrace();
        } else {
            this.e.printStackTrace();
        }
    }
}

