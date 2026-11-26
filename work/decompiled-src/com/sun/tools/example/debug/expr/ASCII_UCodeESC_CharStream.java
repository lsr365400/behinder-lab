/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.example.debug.expr;

import java.io.IOException;
import java.io.InputStream;

public final class ASCII_UCodeESC_CharStream {
    public static final boolean staticFlag = false;
    public int bufpos = -1;
    int bufsize;
    int available;
    int tokenBegin;
    private int[] bufline;
    private int[] bufcolumn;
    private int column = 0;
    private int line = 1;
    private InputStream inputStream;
    private boolean prevCharIsCR = false;
    private boolean prevCharIsLF = false;
    private byte[] nextCharBuf;
    private char[] buffer;
    private int maxNextCharInd = 0;
    private int nextCharInd = -1;
    private int inBuf = 0;

    static final int hexval(char c) throws IOException {
        switch (c) {
            case '0': {
                return 0;
            }
            case '1': {
                return 1;
            }
            case '2': {
                return 2;
            }
            case '3': {
                return 3;
            }
            case '4': {
                return 4;
            }
            case '5': {
                return 5;
            }
            case '6': {
                return 6;
            }
            case '7': {
                return 7;
            }
            case '8': {
                return 8;
            }
            case '9': {
                return 9;
            }
            case 'A': 
            case 'a': {
                return 10;
            }
            case 'B': 
            case 'b': {
                return 11;
            }
            case 'C': 
            case 'c': {
                return 12;
            }
            case 'D': 
            case 'd': {
                return 13;
            }
            case 'E': 
            case 'e': {
                return 14;
            }
            case 'F': 
            case 'f': {
                return 15;
            }
        }
        throw new IOException();
    }

    private final void ExpandBuff(boolean bl) {
        char[] cArray = new char[this.bufsize + 2048];
        int[] nArray = new int[this.bufsize + 2048];
        int[] nArray2 = new int[this.bufsize + 2048];
        try {
            if (bl) {
                System.arraycopy(this.buffer, this.tokenBegin, cArray, 0, this.bufsize - this.tokenBegin);
                System.arraycopy(this.buffer, 0, cArray, this.bufsize - this.tokenBegin, this.bufpos);
                this.buffer = cArray;
                System.arraycopy(this.bufline, this.tokenBegin, nArray, 0, this.bufsize - this.tokenBegin);
                System.arraycopy(this.bufline, 0, nArray, this.bufsize - this.tokenBegin, this.bufpos);
                this.bufline = nArray;
                System.arraycopy(this.bufcolumn, this.tokenBegin, nArray2, 0, this.bufsize - this.tokenBegin);
                System.arraycopy(this.bufcolumn, 0, nArray2, this.bufsize - this.tokenBegin, this.bufpos);
                this.bufcolumn = nArray2;
                this.bufpos += this.bufsize - this.tokenBegin;
            } else {
                System.arraycopy(this.buffer, this.tokenBegin, cArray, 0, this.bufsize - this.tokenBegin);
                this.buffer = cArray;
                System.arraycopy(this.bufline, this.tokenBegin, nArray, 0, this.bufsize - this.tokenBegin);
                this.bufline = nArray;
                System.arraycopy(this.bufcolumn, this.tokenBegin, nArray2, 0, this.bufsize - this.tokenBegin);
                this.bufcolumn = nArray2;
                this.bufpos -= this.tokenBegin;
            }
        } catch (Throwable throwable) {
            throw new Error(throwable.getMessage());
        }
        this.available = this.bufsize += 2048;
        this.tokenBegin = 0;
    }

    private final void FillBuff() throws IOException {
        if (this.maxNextCharInd == 4096) {
            this.nextCharInd = 0;
            this.maxNextCharInd = 0;
        }
        try {
            int n = this.inputStream.read(this.nextCharBuf, this.maxNextCharInd, 4096 - this.maxNextCharInd);
            if (n == -1) {
                this.inputStream.close();
                throw new IOException();
            }
            this.maxNextCharInd += n;
            return;
        } catch (IOException iOException) {
            if (this.bufpos != 0) {
                --this.bufpos;
                this.backup(0);
            } else {
                this.bufline[this.bufpos] = this.line;
                this.bufcolumn[this.bufpos] = this.column;
            }
            throw iOException;
        }
    }

    private final byte ReadByte() throws IOException {
        if (++this.nextCharInd >= this.maxNextCharInd) {
            this.FillBuff();
        }
        return this.nextCharBuf[this.nextCharInd];
    }

    public final char BeginToken() throws IOException {
        if (this.inBuf > 0) {
            --this.inBuf;
            this.tokenBegin = this.bufpos == this.bufsize - 1 ? (this.bufpos = 0) : (this.bufpos = this.bufpos + 1);
            return this.buffer[this.tokenBegin];
        }
        this.tokenBegin = 0;
        this.bufpos = -1;
        return this.readChar();
    }

    private final void AdjustBuffSize() {
        if (this.available == this.bufsize) {
            if (this.tokenBegin > 2048) {
                this.bufpos = 0;
                this.available = this.tokenBegin;
            } else {
                this.ExpandBuff(false);
            }
        } else if (this.available > this.tokenBegin) {
            this.available = this.bufsize;
        } else if (this.tokenBegin - this.available < 2048) {
            this.ExpandBuff(true);
        } else {
            this.available = this.tokenBegin;
        }
    }

    private final void UpdateLineColumn(char c) {
        ++this.column;
        if (this.prevCharIsLF) {
            this.prevCharIsLF = false;
            this.column = 1;
            ++this.line;
        } else if (this.prevCharIsCR) {
            this.prevCharIsCR = false;
            if (c == '\n') {
                this.prevCharIsLF = true;
            } else {
                this.column = 1;
                ++this.line;
            }
        }
        switch (c) {
            case '\r': {
                this.prevCharIsCR = true;
                break;
            }
            case '\n': {
                this.prevCharIsLF = true;
                break;
            }
            case '\t': {
                --this.column;
                this.column += 8 - (this.column & 7);
                break;
            }
        }
        this.bufline[this.bufpos] = this.line;
        this.bufcolumn[this.bufpos] = this.column;
    }

    public final char readChar() throws IOException {
        char c;
        if (this.inBuf > 0) {
            --this.inBuf;
            return this.buffer[this.bufpos == this.bufsize - 1 ? (this.bufpos = 0) : (this.bufpos = this.bufpos + 1)];
        }
        if (++this.bufpos == this.available) {
            this.AdjustBuffSize();
        }
        this.buffer[this.bufpos] = c = (char)(0xFF & this.ReadByte());
        if (c == '\\') {
            this.UpdateLineColumn(c);
            int n = 1;
            while (true) {
                if (++this.bufpos == this.available) {
                    this.AdjustBuffSize();
                }
                try {
                    this.buffer[this.bufpos] = c = (char)(0xFF & this.ReadByte());
                    if (c != '\\') {
                        this.UpdateLineColumn(c);
                        if (c == 'u' && (n & 1) == 1) {
                            if (--this.bufpos >= 0) break;
                            this.bufpos = this.bufsize - 1;
                            break;
                        }
                        this.backup(n);
                        return '\\';
                    }
                } catch (IOException iOException) {
                    if (n > 1) {
                        this.backup(n);
                    }
                    return '\\';
                }
                this.UpdateLineColumn(c);
                ++n;
            }
            try {
                while ((c = (char)(0xFF & this.ReadByte())) == 'u') {
                    ++this.column;
                }
                this.buffer[this.bufpos] = c = (char)(ASCII_UCodeESC_CharStream.hexval(c) << 12 | ASCII_UCodeESC_CharStream.hexval((char)(0xFF & this.ReadByte())) << 8 | ASCII_UCodeESC_CharStream.hexval((char)(0xFF & this.ReadByte())) << 4 | ASCII_UCodeESC_CharStream.hexval((char)(0xFF & this.ReadByte())));
                this.column += 4;
            } catch (IOException iOException) {
                throw new Error("Invalid escape character at line " + this.line + " column " + this.column + ".");
            }
            if (n == 1) {
                return c;
            }
            this.backup(n - 1);
            return '\\';
        }
        this.UpdateLineColumn(c);
        return c;
    }

    @Deprecated
    public final int getColumn() {
        return this.bufcolumn[this.bufpos];
    }

    @Deprecated
    public final int getLine() {
        return this.bufline[this.bufpos];
    }

    public final int getEndColumn() {
        return this.bufcolumn[this.bufpos];
    }

    public final int getEndLine() {
        return this.bufline[this.bufpos];
    }

    public final int getBeginColumn() {
        return this.bufcolumn[this.tokenBegin];
    }

    public final int getBeginLine() {
        return this.bufline[this.tokenBegin];
    }

    public final void backup(int n) {
        this.inBuf += n;
        if ((this.bufpos -= n) < 0) {
            this.bufpos += this.bufsize;
        }
    }

    public ASCII_UCodeESC_CharStream(InputStream inputStream2, int n, int n2, int n3) {
        this.inputStream = inputStream2;
        this.line = n;
        this.column = n2 - 1;
        this.available = this.bufsize = n3;
        this.buffer = new char[n3];
        this.bufline = new int[n3];
        this.bufcolumn = new int[n3];
        this.nextCharBuf = new byte[4096];
    }

    public ASCII_UCodeESC_CharStream(InputStream inputStream2, int n, int n2) {
        this(inputStream2, n, n2, 4096);
    }

    public void ReInit(InputStream inputStream2, int n, int n2, int n3) {
        this.inputStream = inputStream2;
        this.line = n;
        this.column = n2 - 1;
        if (this.buffer == null || n3 != this.buffer.length) {
            this.available = this.bufsize = n3;
            this.buffer = new char[n3];
            this.bufline = new int[n3];
            this.bufcolumn = new int[n3];
            this.nextCharBuf = new byte[4096];
        }
        this.prevCharIsCR = false;
        this.prevCharIsLF = false;
        this.maxNextCharInd = 0;
        this.inBuf = 0;
        this.tokenBegin = 0;
        this.bufpos = -1;
        this.nextCharInd = -1;
    }

    public void ReInit(InputStream inputStream2, int n, int n2) {
        this.ReInit(inputStream2, n, n2, 4096);
    }

    public final String GetImage() {
        if (this.bufpos >= this.tokenBegin) {
            return new String(this.buffer, this.tokenBegin, this.bufpos - this.tokenBegin + 1);
        }
        return new String(this.buffer, this.tokenBegin, this.bufsize - this.tokenBegin) + new String(this.buffer, 0, this.bufpos + 1);
    }

    public final char[] GetSuffix(int n) {
        char[] cArray = new char[n];
        if (this.bufpos + 1 >= n) {
            System.arraycopy(this.buffer, this.bufpos - n + 1, cArray, 0, n);
        } else {
            System.arraycopy(this.buffer, this.bufsize - (n - this.bufpos - 1), cArray, 0, n - this.bufpos - 1);
            System.arraycopy(this.buffer, 0, cArray, n - this.bufpos - 1, this.bufpos + 1);
        }
        return cArray;
    }

    public void Done() {
        this.nextCharBuf = null;
        this.buffer = null;
        this.bufline = null;
        this.bufcolumn = null;
    }

    public void adjustBeginLineColumn(int n, int n2) {
        int n3;
        int n4 = this.tokenBegin;
        int n5 = this.bufpos >= this.tokenBegin ? this.bufpos - this.tokenBegin + this.inBuf + 1 : this.bufsize - this.tokenBegin + this.bufpos + 1 + this.inBuf;
        int n6 = 0;
        int n7 = 0;
        int n8 = 0;
        int n9 = 0;
        for (n3 = 0; n3 < n5 && this.bufline[n6 = n4 % this.bufsize] == this.bufline[n7 = ++n4 % this.bufsize]; ++n3) {
            this.bufline[n6] = n;
            n8 = n9 + this.bufcolumn[n7] - this.bufcolumn[n6];
            this.bufcolumn[n6] = n2 + n9;
            n9 = n8;
        }
        if (n3 < n5) {
            this.bufline[n6] = n++;
            this.bufcolumn[n6] = n2 + n9;
            while (n3++ < n5) {
                n6 = n4 % this.bufsize;
                if (this.bufline[n6] != this.bufline[++n4 % this.bufsize]) {
                    this.bufline[n6] = n++;
                    continue;
                }
                this.bufline[n6] = n;
            }
        }
        this.line = this.bufline[n6];
        this.column = this.bufcolumn[n6];
    }
}

