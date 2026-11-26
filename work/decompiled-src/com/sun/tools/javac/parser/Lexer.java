/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.parser;

import com.sun.tools.javac.parser.Tokens;
import com.sun.tools.javac.util.Position;

public interface Lexer {
    public void nextToken();

    public Tokens.Token token();

    public Tokens.Token token(int var1);

    public Tokens.Token prevToken();

    public Tokens.Token split();

    public int errPos();

    public void errPos(int var1);

    public Position.LineMap getLineMap();
}

