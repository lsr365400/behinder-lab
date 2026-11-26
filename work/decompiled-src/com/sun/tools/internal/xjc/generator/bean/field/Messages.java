/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.bean.field;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public enum Messages {
    DEFAULT_GETTER_JAVADOC,
    DEFAULT_SETTER_JAVADOC;

    private static final ResourceBundle rb;

    public String toString() {
        return this.format(new Object[0]);
    }

    public String format(Object ... args2) {
        return MessageFormat.format(rb.getString(this.name()), args2);
    }

    static {
        rb = ResourceBundle.getBundle(Messages.class.getName().substring(0, Messages.class.getName().lastIndexOf(46)) + ".MessageBundle");
    }
}

