/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.framework;

import com.sun.tools.internal.ws.api.wsdl.TWSDLExtension;

public interface ExtensionVisitor {
    public void preVisit(TWSDLExtension var1) throws Exception;

    public void postVisit(TWSDLExtension var1) throws Exception;
}

