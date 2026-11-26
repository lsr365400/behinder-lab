/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.bean;

import java.text.MessageFormat;
import java.util.ResourceBundle;

enum Messages {
    METHOD_COLLISION,
    ERR_UNUSABLE_NAME,
    ERR_KEYNAME_COLLISION,
    ERR_NAME_COLLISION,
    ILLEGAL_CONSTRUCTOR_PARAM,
    OBJECT_FACTORY_CONFLICT,
    OBJECT_FACTORY_CONFLICT_RELATED;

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

