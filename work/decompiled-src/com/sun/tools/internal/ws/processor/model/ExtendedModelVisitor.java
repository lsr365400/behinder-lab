/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model;

import com.sun.tools.internal.ws.processor.model.Block;
import com.sun.tools.internal.ws.processor.model.Fault;
import com.sun.tools.internal.ws.processor.model.Model;
import com.sun.tools.internal.ws.processor.model.ModelObject;
import com.sun.tools.internal.ws.processor.model.Operation;
import com.sun.tools.internal.ws.processor.model.Parameter;
import com.sun.tools.internal.ws.processor.model.Port;
import com.sun.tools.internal.ws.processor.model.Request;
import com.sun.tools.internal.ws.processor.model.Response;
import com.sun.tools.internal.ws.processor.model.Service;
import java.util.Iterator;

public class ExtendedModelVisitor {
    public void visit(Model model) throws Exception {
        this.preVisit(model);
        for (Service service : model.getServices()) {
            this.preVisit(service);
            for (Port port : service.getPorts()) {
                this.preVisit(port);
                if (this.shouldVisit(port)) {
                    for (Operation operation : port.getOperations()) {
                        Iterator<ModelObject> iter4;
                        Response response;
                        this.preVisit(operation);
                        Request request = operation.getRequest();
                        if (request != null) {
                            Block block;
                            this.preVisit(request);
                            Iterator<ModelObject> iter42 = request.getHeaderBlocks();
                            while (iter42.hasNext()) {
                                block = iter42.next();
                                this.visitHeaderBlock(block);
                            }
                            iter42 = request.getBodyBlocks();
                            while (iter42.hasNext()) {
                                block = iter42.next();
                                this.visitBodyBlock(block);
                            }
                            iter42 = request.getParameters();
                            while (iter42.hasNext()) {
                                Parameter parameter = (Parameter)iter42.next();
                                this.visit(parameter);
                            }
                            this.postVisit(request);
                        }
                        if ((response = operation.getResponse()) != null) {
                            Block block;
                            this.preVisit(response);
                            iter4 = response.getHeaderBlocks();
                            while (iter4.hasNext()) {
                                block = (Block)iter4.next();
                                this.visitHeaderBlock(block);
                            }
                            iter4 = response.getBodyBlocks();
                            while (iter4.hasNext()) {
                                block = (Block)iter4.next();
                                this.visitBodyBlock(block);
                            }
                            iter4 = response.getParameters();
                            while (iter4.hasNext()) {
                                Parameter parameter = (Parameter)iter4.next();
                                this.visit(parameter);
                            }
                            this.postVisit(response);
                        }
                        iter4 = operation.getFaults();
                        while (iter4.hasNext()) {
                            Fault fault = (Fault)iter4.next();
                            this.preVisit(fault);
                            this.visitFaultBlock(fault.getBlock());
                            this.postVisit(fault);
                        }
                        this.postVisit(operation);
                    }
                }
                this.postVisit(port);
            }
            this.postVisit(service);
        }
        this.postVisit(model);
    }

    protected boolean shouldVisit(Port port) {
        return true;
    }

    protected void preVisit(Model model) throws Exception {
    }

    protected void postVisit(Model model) throws Exception {
    }

    protected void preVisit(Service service) throws Exception {
    }

    protected void postVisit(Service service) throws Exception {
    }

    protected void preVisit(Port port) throws Exception {
    }

    protected void postVisit(Port port) throws Exception {
    }

    protected void preVisit(Operation operation) throws Exception {
    }

    protected void postVisit(Operation operation) throws Exception {
    }

    protected void preVisit(Request request) throws Exception {
    }

    protected void postVisit(Request request) throws Exception {
    }

    protected void preVisit(Response response) throws Exception {
    }

    protected void postVisit(Response response) throws Exception {
    }

    protected void preVisit(Fault fault) throws Exception {
    }

    protected void postVisit(Fault fault) throws Exception {
    }

    protected void visitBodyBlock(Block block) throws Exception {
    }

    protected void visitHeaderBlock(Block block) throws Exception {
    }

    protected void visitFaultBlock(Block block) throws Exception {
    }

    protected void visit(Parameter parameter) throws Exception {
    }
}

