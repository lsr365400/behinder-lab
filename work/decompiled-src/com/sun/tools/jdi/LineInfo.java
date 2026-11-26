/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.AbsentInformationException;

interface LineInfo {
    public String liStratum();

    public int liLineNumber();

    public String liSourceName() throws AbsentInformationException;

    public String liSourcePath() throws AbsentInformationException;
}

