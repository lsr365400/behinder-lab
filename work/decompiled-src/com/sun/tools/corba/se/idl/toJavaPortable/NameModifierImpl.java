/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.toJavaPortable.NameModifier;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;

public class NameModifierImpl
implements NameModifier {
    private String prefix;
    private String suffix;

    public NameModifierImpl() {
        this.prefix = null;
        this.suffix = null;
    }

    public NameModifierImpl(String string, String string2) {
        this.prefix = string;
        this.suffix = string2;
    }

    public NameModifierImpl(String string) {
        int n = string.indexOf(37);
        int n2 = string.lastIndexOf(37);
        if (n != n2) {
            throw new IllegalArgumentException(Util.getMessage("NameModifier.TooManyPercent"));
        }
        if (n == -1) {
            throw new IllegalArgumentException(Util.getMessage("NameModifier.NoPercent"));
        }
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (!this.invalidChar(c, i == 0)) continue;
            char[] cArray = new char[]{c};
            throw new IllegalArgumentException(Util.getMessage("NameModifier.InvalidChar", new String(cArray)));
        }
        this.prefix = string.substring(0, n);
        this.suffix = string.substring(n + 1);
    }

    private boolean invalidChar(char c, boolean bl) {
        if ('A' <= c && c <= 'Z') {
            return false;
        }
        if ('a' <= c && c <= 'z') {
            return false;
        }
        if ('0' <= c && c <= '9') {
            return bl;
        }
        if (c == '%') {
            return false;
        }
        if (c == '$') {
            return false;
        }
        return c != '_';
    }

    @Override
    public String makeName(String string) {
        StringBuffer stringBuffer = new StringBuffer();
        if (this.prefix != null) {
            stringBuffer.append(this.prefix);
        }
        stringBuffer.append(string);
        if (this.suffix != null) {
            stringBuffer.append(this.suffix);
        }
        return stringBuffer.toString();
    }
}

