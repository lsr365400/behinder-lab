/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javah;

import com.sun.tools.javah.TypeSignature;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;

public class Mangle {
    private Elements elems;
    private Types types;

    Mangle(Elements elements, Types types) {
        this.elems = elements;
        this.types = types;
    }

    public final String mangle(CharSequence charSequence, int n) {
        StringBuilder stringBuilder = new StringBuilder(100);
        int n2 = charSequence.length();
        for (int i = 0; i < n2; ++i) {
            char c = charSequence.charAt(i);
            if (Mangle.isalnum(c)) {
                stringBuilder.append(c);
                continue;
            }
            if (c == '.' && n == 1) {
                stringBuilder.append('_');
                continue;
            }
            if (c == '$' && n == 1) {
                stringBuilder.append('_');
                stringBuilder.append('_');
                continue;
            }
            if (c == '_' && n == 2) {
                stringBuilder.append('_');
                continue;
            }
            if (c == '_' && n == 1) {
                stringBuilder.append('_');
                continue;
            }
            if (n == 4) {
                String string = null;
                if (c == '_') {
                    string = "_1";
                } else if (c == '.') {
                    string = "_";
                } else if (c == ';') {
                    string = "_2";
                } else if (c == '[') {
                    string = "_3";
                }
                if (string != null) {
                    stringBuilder.append(string);
                    continue;
                }
                stringBuilder.append(this.mangleChar(c));
                continue;
            }
            if (n == 5) {
                if (Mangle.isprint(c)) {
                    stringBuilder.append(c);
                    continue;
                }
                stringBuilder.append(this.mangleChar(c));
                continue;
            }
            stringBuilder.append(this.mangleChar(c));
        }
        return stringBuilder.toString();
    }

    public String mangleMethod(ExecutableElement executableElement, TypeElement typeElement, int n) throws TypeSignature.SignatureException {
        StringBuilder stringBuilder = new StringBuilder(100);
        stringBuilder.append("Java_");
        if (n == 6) {
            stringBuilder.append(this.mangle(typeElement.getQualifiedName(), 1));
            stringBuilder.append('_');
            stringBuilder.append(this.mangle(executableElement.getSimpleName(), 3));
            stringBuilder.append("_stub");
            return stringBuilder.toString();
        }
        stringBuilder.append(this.mangle(this.getInnerQualifiedName(typeElement), 4));
        stringBuilder.append('_');
        stringBuilder.append(this.mangle(executableElement.getSimpleName(), 4));
        if (n == 8) {
            stringBuilder.append("__");
            String string = this.signature(executableElement);
            TypeSignature typeSignature = new TypeSignature(this.elems);
            String string2 = typeSignature.getTypeSignature(string, executableElement.getReturnType());
            string2 = string2.substring(1);
            string2 = string2.substring(0, string2.lastIndexOf(41));
            string2 = string2.replace('/', '.');
            stringBuilder.append(this.mangle(string2, 4));
        }
        return stringBuilder.toString();
    }

    private String getInnerQualifiedName(TypeElement typeElement) {
        return this.elems.getBinaryName(typeElement).toString();
    }

    public final String mangleChar(char c) {
        int n;
        String string = Integer.toHexString(c);
        int n2 = 5 - string.length();
        char[] cArray = new char[6];
        cArray[0] = 95;
        for (n = 1; n <= n2; ++n) {
            cArray[n] = 48;
        }
        n = n2 + 1;
        int n3 = 0;
        while (n < 6) {
            cArray[n] = string.charAt(n3);
            ++n;
            ++n3;
        }
        return new String(cArray);
    }

    private String signature(ExecutableElement executableElement) {
        StringBuilder stringBuilder = new StringBuilder();
        String string = "(";
        for (VariableElement variableElement : executableElement.getParameters()) {
            stringBuilder.append(string);
            stringBuilder.append(this.types.erasure(variableElement.asType()).toString());
            string = ",";
        }
        stringBuilder.append(")");
        return stringBuilder.toString();
    }

    private static final boolean isalnum(char c) {
        return c <= '\u007f' && (c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9');
    }

    private static final boolean isprint(char c) {
        return c >= ' ' && c <= '~';
    }

    public static class Type {
        public static final int CLASS = 1;
        public static final int FIELDSTUB = 2;
        public static final int FIELD = 3;
        public static final int JNI = 4;
        public static final int SIGNATURE = 5;
        public static final int METHOD_JDK_1 = 6;
        public static final int METHOD_JNI_SHORT = 7;
        public static final int METHOD_JNI_LONG = 8;
    }
}

