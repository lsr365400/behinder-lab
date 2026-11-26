/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

import com.sun.tools.javac.file.JavacFileManager;
import com.sun.tools.javac.tree.EndPosTable;
import com.sun.tools.javac.util.AbstractLog;
import java.io.IOException;
import java.lang.ref.SoftReference;
import java.nio.CharBuffer;
import javax.tools.JavaFileObject;

public class DiagnosticSource {
    public static final DiagnosticSource NO_SOURCE = new DiagnosticSource(){

        @Override
        protected boolean findLine(int n) {
            return false;
        }
    };
    protected JavaFileObject fileObject;
    protected EndPosTable endPosTable;
    protected SoftReference<char[]> refBuf;
    protected char[] buf;
    protected int bufLen;
    protected int lineStart;
    protected int line;
    protected AbstractLog log;

    public DiagnosticSource(JavaFileObject javaFileObject, AbstractLog abstractLog) {
        this.fileObject = javaFileObject;
        this.log = abstractLog;
    }

    private DiagnosticSource() {
    }

    public JavaFileObject getFile() {
        return this.fileObject;
    }

    public int getLineNumber(int n) {
        try {
            if (this.findLine(n)) {
                int n2 = this.line;
                return n2;
            }
            int n3 = 0;
            return n3;
        } finally {
            this.buf = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public int getColumnNumber(int n, boolean bl) {
        try {
            if (this.findLine(n)) {
                int n2;
                int n3 = 0;
                for (n2 = this.lineStart; n2 < n; ++n2) {
                    if (n2 >= this.bufLen) {
                        int n4 = 0;
                        return n4;
                    }
                    if (this.buf[n2] == '\t' && bl) {
                        n3 = n3 / 8 * 8 + 8;
                        continue;
                    }
                    ++n3;
                }
                n2 = n3 + 1;
                return n2;
            }
            int n5 = 0;
            return n5;
        } finally {
            this.buf = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public String getLine(int n) {
        try {
            int n2;
            if (!this.findLine(n)) {
                String string = null;
                return string;
            }
            for (n2 = this.lineStart; n2 < this.bufLen && this.buf[n2] != '\r' && this.buf[n2] != '\n'; ++n2) {
            }
            if (n2 - this.lineStart == 0) {
                String string = null;
                return string;
            }
            String string = new String(this.buf, this.lineStart, n2 - this.lineStart);
            return string;
        } finally {
            this.buf = null;
        }
    }

    public EndPosTable getEndPosTable() {
        return this.endPosTable;
    }

    public void setEndPosTable(EndPosTable endPosTable) {
        if (this.endPosTable != null && this.endPosTable != endPosTable) {
            throw new IllegalStateException("endPosTable already set");
        }
        this.endPosTable = endPosTable;
    }

    protected boolean findLine(int n) {
        if (n == -1) {
            return false;
        }
        try {
            if (this.buf == null && this.refBuf != null) {
                this.buf = this.refBuf.get();
            }
            if (this.buf == null) {
                this.buf = this.initBuf(this.fileObject);
                this.lineStart = 0;
                this.line = 1;
            } else if (this.lineStart > n) {
                this.lineStart = 0;
                this.line = 1;
            }
            int n2 = this.lineStart;
            while (n2 < this.bufLen && n2 < n) {
                switch (this.buf[n2++]) {
                    case '\r': {
                        if (n2 >= this.bufLen || this.buf[n2] == '\n') {
                            // empty if block
                        }
                        ++this.line;
                        this.lineStart = ++n2;
                        break;
                    }
                    case '\n': {
                        ++this.line;
                        this.lineStart = n2;
                    }
                }
            }
            return n2 <= this.bufLen;
        } catch (IOException iOException) {
            this.log.directError("source.unavailable", new Object[0]);
            this.buf = new char[0];
            return false;
        }
    }

    protected char[] initBuf(JavaFileObject javaFileObject) throws IOException {
        char[] cArray;
        CharSequence charSequence = javaFileObject.getCharContent(true);
        if (charSequence instanceof CharBuffer) {
            CharBuffer charBuffer = (CharBuffer)charSequence;
            cArray = JavacFileManager.toArray(charBuffer);
            this.bufLen = charBuffer.limit();
        } else {
            cArray = charSequence.toString().toCharArray();
            this.bufLen = cArray.length;
        }
        this.refBuf = new SoftReference<char[]>(cArray);
        return cArray;
    }
}

