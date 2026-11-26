/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.native2ascii;

import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;

class N2AFilter
extends FilterWriter {
    public N2AFilter(Writer writer) {
        super(writer);
    }

    public void write(char c) throws IOException {
        char[] cArray = new char[]{c};
        this.write(cArray, 0, 1);
    }

    @Override
    public void write(char[] cArray, int n, int n2) throws IOException {
        String string = System.getProperty("line.separator");
        for (int i = 0; i < n2; ++i) {
            if (cArray[i] > '\u007f') {
                int n3;
                this.out.write(92);
                this.out.write(117);
                String string2 = Integer.toHexString(cArray[i]);
                StringBuffer stringBuffer = new StringBuffer(string2);
                stringBuffer.reverse();
                int n4 = 4 - stringBuffer.length();
                for (n3 = 0; n3 < n4; ++n3) {
                    stringBuffer.append('0');
                }
                for (n3 = 0; n3 < 4; ++n3) {
                    this.out.write(stringBuffer.charAt(3 - n3));
                }
                continue;
            }
            this.out.write(cArray[i]);
        }
    }
}

