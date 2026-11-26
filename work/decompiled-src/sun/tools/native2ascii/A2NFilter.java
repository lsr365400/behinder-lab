/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.native2ascii;

import java.io.FilterReader;
import java.io.IOException;
import java.io.Reader;
import sun.tools.native2ascii.Main;

class A2NFilter
extends FilterReader {
    private char[] trailChars = null;

    public A2NFilter(Reader reader) {
        super(reader);
    }

    @Override
    public int read(char[] cArray, int n, int n2) throws IOException {
        int n3;
        int n4 = 0;
        int n5 = 0;
        char[] cArray2 = new char[n2];
        boolean bl = false;
        boolean bl2 = false;
        if (this.trailChars != null) {
            for (n3 = 0; n3 < this.trailChars.length; ++n3) {
                cArray2[n3] = this.trailChars[n3];
            }
            n4 = this.trailChars.length;
            this.trailChars = null;
        }
        if ((n3 = this.in.read(cArray2, n4, n2 - n4)) < 0) {
            bl2 = true;
            if (n4 == 0) {
                return -1;
            }
        } else {
            n4 += n3;
        }
        int n6 = 0;
        while (n6 < n4) {
            int n7;
            char c;
            if ((c = cArray2[n6++]) != '\\' || bl2 && n4 <= 5) {
                cArray[n5++] = c;
                continue;
            }
            int n8 = n4 - n6;
            if (n8 < 5) {
                this.trailChars = new char[1 + n8];
                this.trailChars[0] = c;
                for (n7 = 0; n7 < n8; ++n7) {
                    this.trailChars[1 + n7] = cArray2[n6 + n7];
                }
                break;
            }
            if ((c = cArray2[n6++]) != 'u') {
                cArray[n5++] = 92;
                cArray[n5++] = c;
                continue;
            }
            n7 = 0;
            boolean bl3 = true;
            try {
                n7 = (char)Integer.parseInt(new String(cArray2, n6, 4), 16);
            } catch (NumberFormatException numberFormatException) {
                bl3 = false;
            }
            if (bl3 && Main.canConvert((char)n7)) {
                cArray[n5++] = n7;
                n6 += 4;
                continue;
            }
            cArray[n5++] = 92;
            cArray[n5++] = 117;
        }
        return n5;
    }

    @Override
    public int read() throws IOException {
        char[] cArray = new char[1];
        if (this.read(cArray, 0, 1) == -1) {
            return -1;
        }
        return cArray[0];
    }
}

