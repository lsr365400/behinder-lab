/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model;

import com.sun.tools.internal.ws.processor.model.Block;
import com.sun.tools.internal.ws.processor.model.Fault;
import com.sun.tools.internal.ws.processor.model.Model;
import com.sun.tools.internal.ws.processor.model.Operation;
import com.sun.tools.internal.ws.processor.model.Parameter;
import com.sun.tools.internal.ws.processor.model.Port;
import com.sun.tools.internal.ws.processor.model.Request;
import com.sun.tools.internal.ws.processor.model.Response;
import com.sun.tools.internal.ws.processor.model.Service;

public interface ModelVisitor {
    public void visit(Model var1) throws Exception;

    public void visit(Service var1) throws Exception;

    public void visit(Port var1) throws Exception;

    public void visit(Operation var1) throws Exception;

    public void visit(Request var1) throws Exception;

    public void visit(Response var1) throws Exception;

    public void visit(Fault var1) throws Exception;

    public void visit(Block var1) throws Exception;

    public void visit(Parameter var1) throws Exception;
}

