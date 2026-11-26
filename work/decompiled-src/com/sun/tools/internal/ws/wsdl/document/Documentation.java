/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.document;

import com.sun.tools.internal.ws.wsdl.document.WSDLDocumentVisitor;

public class Documentation {
    private String content;

    public Documentation(String s) {
        this.content = s;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String s) {
        this.content = s;
    }

    public void accept(WSDLDocumentVisitor visitor) throws Exception {
        visitor.visit(this);
    }
}

