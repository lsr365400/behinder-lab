/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.jxc;

import java.text.MessageFormat;
import java.util.ResourceBundle;

enum Messages {
    UNEXPECTED_NGCC_TOKEN,
    BASEDIR_DOESNT_EXIST,
    USAGE,
    FULLVERSION,
    VERSION;

    private static final ResourceBundle rb;

    public String toString() {
        return this.format(new Object[0]);
    }

    public String format(Object ... args2) {
        return MessageFormat.format(rb.getString(this.name()), args2);
    }

    static {
        rb = ResourceBundle.getBundle(Messages.class.getPackage().getName() + ".MessageBundle");
    }
}

