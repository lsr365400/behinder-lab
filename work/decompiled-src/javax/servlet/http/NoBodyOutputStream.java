/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javax.servlet.http;

import java.io.IOException;
import java.util.ResourceBundle;
import javax.servlet.ServletOutputStream;

class NoBodyOutputStream
extends ServletOutputStream {
    private static final String LSTRING_FILE = "javax.servlet.http.LocalStrings";
    private static ResourceBundle lStrings = ResourceBundle.getBundle("javax.servlet.http.LocalStrings");
    private int contentLength = 0;

    NoBodyOutputStream() {
    }

    int getContentLength() {
        return this.contentLength;
    }

    public void write(int b) {
        ++this.contentLength;
    }

    public void write(byte[] buf, int offset, int len) throws IOException {
        if (len >= 0) {
            this.contentLength += len;
        } else {
            String msg = lStrings.getString("err.io.negativelength");
            throw new IOException("negative length");
        }
    }
}

