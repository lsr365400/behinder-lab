/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.AbsentInformationException;
import com.sun.tools.jdi.LineInfo;

class StratumLineInfo
implements LineInfo {
    private final String stratumID;
    private final int lineNumber;
    private final String sourceName;
    private final String sourcePath;

    StratumLineInfo(String string, int n, String string2, String string3) {
        this.stratumID = string;
        this.lineNumber = n;
        this.sourceName = string2;
        this.sourcePath = string3;
    }

    @Override
    public String liStratum() {
        return this.stratumID;
    }

    @Override
    public int liLineNumber() {
        return this.lineNumber;
    }

    @Override
    public String liSourceName() throws AbsentInformationException {
        if (this.sourceName == null) {
            throw new AbsentInformationException();
        }
        return this.sourceName;
    }

    @Override
    public String liSourcePath() throws AbsentInformationException {
        if (this.sourcePath == null) {
            throw new AbsentInformationException();
        }
        return this.sourcePath;
    }
}

