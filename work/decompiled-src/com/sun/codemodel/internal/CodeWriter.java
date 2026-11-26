/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JPackage;
import com.sun.codemodel.internal.util.EncoderFactory;
import com.sun.codemodel.internal.util.UnicodeEscapeWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.CharsetEncoder;

public abstract class CodeWriter {
    protected String encoding = null;

    public abstract OutputStream openBinary(JPackage var1, String var2) throws IOException;

    public Writer openSource(JPackage pkg, String fileName) throws IOException {
        final OutputStreamWriter bw = this.encoding != null ? new OutputStreamWriter(this.openBinary(pkg, fileName), this.encoding) : new OutputStreamWriter(this.openBinary(pkg, fileName));
        try {
            return new UnicodeEscapeWriter(bw){
                private final CharsetEncoder encoder;
                {
                    super(next);
                    this.encoder = EncoderFactory.createEncoder(bw.getEncoding());
                }

                @Override
                protected boolean requireEscaping(int ch) {
                    if (ch < 32 && " \t\r\n".indexOf(ch) == -1) {
                        return true;
                    }
                    if (ch < 128) {
                        return false;
                    }
                    return !this.encoder.canEncode((char)ch);
                }
            };
        } catch (Throwable t2) {
            return new UnicodeEscapeWriter(bw);
        }
    }

    public abstract void close() throws IOException;
}

