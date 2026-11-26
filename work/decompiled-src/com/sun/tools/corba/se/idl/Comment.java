/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import java.io.PrintWriter;

public class Comment {
    static final int UNKNOWN = -1;
    static final int JAVA_DOC = 0;
    static final int C_BLOCK = 1;
    static final int CPP_LINE = 2;
    private static String _eol = System.getProperty("line.separator");
    private String _text = new String("");
    private int _style = -1;

    Comment() {
        this._text = new String("");
        this._style = -1;
    }

    Comment(String string) {
        this._text = string;
        this._style = this.style(this._text);
    }

    public void text(String string) {
        this._text = string;
        this._style = this.style(this._text);
    }

    public String text() {
        return this._text;
    }

    private int style(String string) {
        if (string == null) {
            return -1;
        }
        if (string.startsWith("/**") && string.endsWith("*/")) {
            return 0;
        }
        if (string.startsWith("/*") && string.endsWith("*/")) {
            return 1;
        }
        if (string.startsWith("//")) {
            return 2;
        }
        return -1;
    }

    public void write() {
        System.out.println(this._text);
    }

    public void generate(String string, PrintWriter printWriter) {
        if (this._text == null || printWriter == null) {
            return;
        }
        if (string == null) {
            string = new String("");
        }
        switch (this._style) {
            case 0: {
                this.print(string, printWriter);
                break;
            }
            case 1: {
                this.print(string, printWriter);
                break;
            }
            case 2: {
                this.print(string, printWriter);
                break;
            }
        }
    }

    private void print(String string, PrintWriter printWriter) {
        String string2 = this._text.trim() + _eol;
        String string3 = null;
        int n = 0;
        int n2 = string2.indexOf(_eol);
        int n3 = string2.length() - 1;
        printWriter.println();
        while (n < n3) {
            string3 = string2.substring(n, n2);
            printWriter.println(string + string3);
            n = n2 + _eol.length();
            n2 = n + string2.substring(n).indexOf(_eol);
        }
    }

    private void printJavaDoc(String string, PrintWriter printWriter) {
        String string2 = this._text.substring(3, this._text.length() - 2).trim() + _eol;
        String string3 = null;
        int n = 0;
        int n2 = string2.indexOf(_eol);
        int n3 = string2.length() - 1;
        printWriter.println(_eol + string + "/**");
        while (n < n3) {
            string3 = string2.substring(n, n2).trim();
            if (string3.startsWith("*")) {
                printWriter.println(string + " * " + string3.substring(1, string3.length()).trim());
            } else {
                printWriter.println(string + " * " + string3);
            }
            n = n2 + _eol.length();
            n2 = n + string2.substring(n).indexOf(_eol);
        }
        printWriter.println(string + " */");
    }

    private void printCBlock(String string, PrintWriter printWriter) {
        String string2 = this._text.substring(2, this._text.length() - 2).trim() + _eol;
        String string3 = null;
        int n = 0;
        int n2 = string2.indexOf(_eol);
        int n3 = string2.length() - 1;
        printWriter.println(string + "/*");
        while (n < n3) {
            string3 = string2.substring(n, n2).trim();
            if (string3.startsWith("*")) {
                printWriter.println(string + " * " + string3.substring(1, string3.length()).trim());
            } else {
                printWriter.println(string + " * " + string3);
            }
            n = n2 + _eol.length();
            n2 = n + string2.substring(n).indexOf(_eol);
        }
        printWriter.println(string + " */");
    }

    private void printCppLine(String string, PrintWriter printWriter) {
        printWriter.println(string + "//");
        printWriter.println(string + "// " + this._text.substring(2).trim());
        printWriter.println(string + "//");
    }
}

