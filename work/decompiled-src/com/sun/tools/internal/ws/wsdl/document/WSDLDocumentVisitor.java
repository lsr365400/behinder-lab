/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.document;

import com.sun.tools.internal.ws.wsdl.document.Binding;
import com.sun.tools.internal.ws.wsdl.document.BindingFault;
import com.sun.tools.internal.ws.wsdl.document.BindingInput;
import com.sun.tools.internal.ws.wsdl.document.BindingOperation;
import com.sun.tools.internal.ws.wsdl.document.BindingOutput;
import com.sun.tools.internal.ws.wsdl.document.Definitions;
import com.sun.tools.internal.ws.wsdl.document.Documentation;
import com.sun.tools.internal.ws.wsdl.document.Fault;
import com.sun.tools.internal.ws.wsdl.document.Import;
import com.sun.tools.internal.ws.wsdl.document.Input;
import com.sun.tools.internal.ws.wsdl.document.Message;
import com.sun.tools.internal.ws.wsdl.document.MessagePart;
import com.sun.tools.internal.ws.wsdl.document.Operation;
import com.sun.tools.internal.ws.wsdl.document.Output;
import com.sun.tools.internal.ws.wsdl.document.Port;
import com.sun.tools.internal.ws.wsdl.document.PortType;
import com.sun.tools.internal.ws.wsdl.document.Service;
import com.sun.tools.internal.ws.wsdl.document.Types;
import com.sun.tools.internal.ws.wsdl.framework.ExtensionVisitor;

public interface WSDLDocumentVisitor
extends ExtensionVisitor {
    public void preVisit(Definitions var1) throws Exception;

    public void postVisit(Definitions var1) throws Exception;

    public void visit(Import var1) throws Exception;

    public void preVisit(Types var1) throws Exception;

    public void postVisit(Types var1) throws Exception;

    public void preVisit(Message var1) throws Exception;

    public void postVisit(Message var1) throws Exception;

    public void visit(MessagePart var1) throws Exception;

    public void preVisit(PortType var1) throws Exception;

    public void postVisit(PortType var1) throws Exception;

    public void preVisit(Operation var1) throws Exception;

    public void postVisit(Operation var1) throws Exception;

    public void preVisit(Input var1) throws Exception;

    public void postVisit(Input var1) throws Exception;

    public void preVisit(Output var1) throws Exception;

    public void postVisit(Output var1) throws Exception;

    public void preVisit(Fault var1) throws Exception;

    public void postVisit(Fault var1) throws Exception;

    public void preVisit(Binding var1) throws Exception;

    public void postVisit(Binding var1) throws Exception;

    public void preVisit(BindingOperation var1) throws Exception;

    public void postVisit(BindingOperation var1) throws Exception;

    public void preVisit(BindingInput var1) throws Exception;

    public void postVisit(BindingInput var1) throws Exception;

    public void preVisit(BindingOutput var1) throws Exception;

    public void postVisit(BindingOutput var1) throws Exception;

    public void preVisit(BindingFault var1) throws Exception;

    public void postVisit(BindingFault var1) throws Exception;

    public void preVisit(Service var1) throws Exception;

    public void postVisit(Service var1) throws Exception;

    public void preVisit(Port var1) throws Exception;

    public void postVisit(Port var1) throws Exception;

    public void visit(Documentation var1) throws Exception;
}

