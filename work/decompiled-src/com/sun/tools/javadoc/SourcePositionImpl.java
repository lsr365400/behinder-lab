/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.SourcePosition;
import com.sun.tools.javac.util.Position;
import java.io.File;
import javax.tools.FileObject;

public class SourcePositionImpl
implements SourcePosition {
    FileObject filename;
    int position;
    Position.LineMap lineMap;

    @Override
    public File file() {
        return this.filename == null ? null : new File(this.filename.getName());
    }

    public FileObject fileObject() {
        return this.filename;
    }

    @Override
    public int line() {
        if (this.lineMap == null) {
            return 0;
        }
        return this.lineMap.getLineNumber(this.position);
    }

    @Override
    public int column() {
        if (this.lineMap == null) {
            return 0;
        }
        return this.lineMap.getColumnNumber(this.position);
    }

    private SourcePositionImpl(FileObject fileObject, int n, Position.LineMap lineMap) {
        this.filename = fileObject;
        this.position = n;
        this.lineMap = lineMap;
    }

    public static SourcePosition make(FileObject fileObject, int n, Position.LineMap lineMap) {
        if (fileObject == null) {
            return null;
        }
        return new SourcePositionImpl(fileObject, n, lineMap);
    }

    @Override
    public String toString() {
        int n;
        String string = this.filename.getName();
        if (string.endsWith(")") && (n = string.lastIndexOf("(")) != -1) {
            string = string.substring(0, n) + File.separatorChar + string.substring(n + 1, string.length() - 1);
        }
        if (this.position == -1) {
            return string;
        }
        return string + ":" + this.line();
    }
}

