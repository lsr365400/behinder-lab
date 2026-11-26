/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.parser;

import com.sun.tools.javac.code.Source;
import com.sun.tools.javac.parser.JavadocTokenizer;
import com.sun.tools.javac.parser.Scanner;
import com.sun.tools.javac.parser.Tokens;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Names;
import java.nio.CharBuffer;

public class ScannerFactory {
    public static final Context.Key<ScannerFactory> scannerFactoryKey = new Context.Key();
    final Log log;
    final Names names;
    final Source source;
    final Tokens tokens;

    public static ScannerFactory instance(Context context) {
        ScannerFactory scannerFactory = context.get(scannerFactoryKey);
        if (scannerFactory == null) {
            scannerFactory = new ScannerFactory(context);
        }
        return scannerFactory;
    }

    protected ScannerFactory(Context context) {
        context.put(scannerFactoryKey, this);
        this.log = Log.instance(context);
        this.names = Names.instance(context);
        this.source = Source.instance(context);
        this.tokens = Tokens.instance(context);
    }

    public Scanner newScanner(CharSequence charSequence, boolean bl) {
        if (charSequence instanceof CharBuffer) {
            CharBuffer charBuffer = (CharBuffer)charSequence;
            if (bl) {
                return new Scanner(this, new JavadocTokenizer(this, charBuffer));
            }
            return new Scanner(this, charBuffer);
        }
        char[] cArray = charSequence.toString().toCharArray();
        return this.newScanner(cArray, cArray.length, bl);
    }

    public Scanner newScanner(char[] cArray, int n, boolean bl) {
        if (bl) {
            return new Scanner(this, new JavadocTokenizer(this, cArray, n));
        }
        return new Scanner(this, cArray, n);
    }
}

