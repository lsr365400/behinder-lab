/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import java.io.CharConversionException;
import java.io.FilterReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import sun.tools.java.CompilerError;
import sun.tools.java.Constants;
import sun.tools.java.Environment;

public class ScannerInputReader
extends FilterReader
implements Constants {
    Environment env;
    long pos;
    private long chpos;
    private int pushBack = -1;
    private static final int BUFFERLEN = 10240;
    private final char[] buffer = new char[10240];
    private int currentIndex = 0;
    private int numChars = 0;

    public ScannerInputReader(Environment environment, InputStream inputStream2) throws UnsupportedEncodingException {
        super(environment.getCharacterEncoding() != null ? new InputStreamReader(inputStream2, environment.getCharacterEncoding()) : new InputStreamReader(inputStream2));
        this.env = environment;
        this.chpos = 0x100000000L;
    }

    private int getNextChar() throws IOException {
        if (this.currentIndex >= this.numChars) {
            this.numChars = this.in.read(this.buffer);
            if (this.numChars == -1) {
                return -1;
            }
            this.currentIndex = 0;
        }
        return this.buffer[this.currentIndex++];
    }

    @Override
    public int read(char[] cArray, int n, int n2) {
        throw new CompilerError("ScannerInputReader is not a fully implemented reader.");
    }

    @Override
    public int read() throws IOException {
        this.pos = this.chpos++;
        int n = this.pushBack;
        if (n == -1) {
            try {
                if (this.currentIndex >= this.numChars) {
                    this.numChars = this.in.read(this.buffer);
                    if (this.numChars == -1) {
                        n = -1;
                    }
                    this.currentIndex = 0;
                }
                n = this.buffer[this.currentIndex++];
            } catch (CharConversionException charConversionException) {
                this.env.error(this.pos, "invalid.encoding.char");
                return -1;
            }
        } else {
            this.pushBack = -1;
        }
        switch (n) {
            case -2: {
                return 92;
            }
            case 92: {
                n = this.getNextChar();
                if (n != 117) {
                    this.pushBack = n == 92 ? -2 : n;
                    return 92;
                }
                ++this.chpos;
                while ((n = this.getNextChar()) == 117) {
                    ++this.chpos;
                }
                int n2 = 0;
                int n3 = 0;
                while (n3 < 4) {
                    switch (n) {
                        case 48: 
                        case 49: 
                        case 50: 
                        case 51: 
                        case 52: 
                        case 53: 
                        case 54: 
                        case 55: 
                        case 56: 
                        case 57: {
                            n2 = (n2 << 4) + n - 48;
                            break;
                        }
                        case 97: 
                        case 98: 
                        case 99: 
                        case 100: 
                        case 101: 
                        case 102: {
                            n2 = (n2 << 4) + 10 + n - 97;
                            break;
                        }
                        case 65: 
                        case 66: 
                        case 67: 
                        case 68: 
                        case 69: 
                        case 70: {
                            n2 = (n2 << 4) + 10 + n - 65;
                            break;
                        }
                        default: {
                            this.env.error(this.pos, "invalid.escape.char");
                            this.pushBack = n;
                            return n2;
                        }
                    }
                    ++n3;
                    ++this.chpos;
                    n = this.getNextChar();
                }
                this.pushBack = n;
                switch (n2) {
                    case 10: {
                        this.chpos += 0x100000000L;
                        return 10;
                    }
                    case 13: {
                        n = this.getNextChar();
                        if (n != 10) {
                            this.pushBack = n;
                        } else {
                            ++this.chpos;
                        }
                        this.chpos += 0x100000000L;
                        return 10;
                    }
                }
                return n2;
            }
            case 10: {
                this.chpos += 0x100000000L;
                return 10;
            }
            case 13: {
                n = this.getNextChar();
                if (n != 10) {
                    this.pushBack = n;
                } else {
                    ++this.chpos;
                }
                this.chpos += 0x100000000L;
                return 10;
            }
        }
        return n;
    }
}

