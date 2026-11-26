/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model.jaxb;

import com.sun.tools.internal.ws.processor.model.jaxb.JAXBType;
import com.sun.tools.internal.ws.processor.model.jaxb.RpcLitStructure;

public interface JAXBTypeVisitor {
    public void visit(JAXBType var1) throws Exception;

    public void visit(RpcLitStructure var1) throws Exception;
}

