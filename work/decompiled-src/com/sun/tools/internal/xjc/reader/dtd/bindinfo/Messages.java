/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd.bindinfo;

import java.text.MessageFormat;
import java.util.ResourceBundle;

class Messages {
    static final String ERR_UNDEFINED_FIELD = "BIConstructor.UndefinedField";

    Messages() {
    }

    static String format(String property, Object ... args2) {
        String text = ResourceBundle.getBundle(Messages.class.getPackage().getName() + ".MessageBundle").getString(property);
        return MessageFormat.format(text, args2);
    }
}

