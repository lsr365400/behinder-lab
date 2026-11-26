/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.model;

import com.sun.tools.javac.util.Position;
import javax.tools.JavaFileObject;

class JavacSourcePosition {
    final JavaFileObject sourcefile;
    final int pos;
    final Position.LineMap lineMap;

    JavacSourcePosition(JavaFileObject javaFileObject, int n, Position.LineMap lineMap) {
        this.sourcefile = javaFileObject;
        this.pos = n;
        this.lineMap = n != -1 ? lineMap : null;
    }

    public JavaFileObject getFile() {
        return this.sourcefile;
    }

    public int getOffset() {
        return this.pos;
    }

    public int getLine() {
        return this.lineMap != null ? this.lineMap.getLineNumber(this.pos) : -1;
    }

    public int getColumn() {
        return this.lineMap != null ? this.lineMap.getColumnNumber(this.pos) : -1;
    }

    public String toString() {
        int n = this.getLine();
        return n > 0 ? this.sourcefile + ":" + n : this.sourcefile.toString();
    }
}

