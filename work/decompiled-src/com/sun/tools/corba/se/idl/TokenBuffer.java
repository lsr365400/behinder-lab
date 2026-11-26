/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Token;

class TokenBuffer {
    private final int DEFAULT_SIZE = 10;
    private int _size = 0;
    private Token[] _buffer = null;
    private int _currPos = -1;

    TokenBuffer() {
        this._size = 10;
        this._buffer = new Token[this._size];
        this._currPos = -1;
    }

    TokenBuffer(int n) throws Exception {
        this._size = n;
        this._buffer = new Token[this._size];
        this._currPos = -1;
    }

    void insert(Token token) {
        ++this._currPos;
        this._currPos %= this._size;
        this._buffer[this._currPos] = token;
    }

    Token lookBack(int n) {
        return this._buffer[this._currPos - n >= 0 ? this._currPos - n : this._currPos - n + this._size];
    }

    Token current() {
        return this._buffer[this._currPos];
    }
}

