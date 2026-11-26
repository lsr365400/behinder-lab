/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.document.jaxws;

import com.sun.tools.internal.ws.wsdl.document.jaxws.CustomName;

public class Exception {
    private CustomName className;

    public Exception() {
    }

    public Exception(CustomName name) {
        this.className = name;
    }

    public CustomName getClassName() {
        return this.className;
    }

    public void setClassName(CustomName className) {
        this.className = className;
    }
}

