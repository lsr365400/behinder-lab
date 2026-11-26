/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.AbsentInformationException;
import com.sun.tools.jdi.LineInfo;
import com.sun.tools.jdi.ReferenceTypeImpl;

class BaseLineInfo
implements LineInfo {
    private final int lineNumber;
    private final ReferenceTypeImpl declaringType;

    BaseLineInfo(int n, ReferenceTypeImpl referenceTypeImpl) {
        this.lineNumber = n;
        this.declaringType = referenceTypeImpl;
    }

    @Override
    public String liStratum() {
        return "Java";
    }

    @Override
    public int liLineNumber() {
        return this.lineNumber;
    }

    @Override
    public String liSourceName() throws AbsentInformationException {
        return this.declaringType.baseSourceName();
    }

    @Override
    public String liSourcePath() throws AbsentInformationException {
        return this.declaringType.baseSourcePath();
    }
}

