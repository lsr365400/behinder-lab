/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model.jaxb;

import com.sun.tools.internal.ws.processor.model.AbstractType;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBModel;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBTypeVisitor;
import com.sun.tools.internal.ws.processor.model.jaxb.RpcLitMember;
import java.util.ArrayList;
import java.util.List;
import javax.xml.namespace.QName;

public class RpcLitStructure
extends AbstractType {
    private List<RpcLitMember> members;
    private JAXBModel jaxbModel;

    public RpcLitStructure() {
    }

    public RpcLitStructure(QName name, JAXBModel jaxbModel) {
        this.setName(name);
        this.jaxbModel = jaxbModel;
        this.members = new ArrayList<RpcLitMember>();
    }

    public RpcLitStructure(QName name, JAXBModel jaxbModel, List<RpcLitMember> members) {
        this.setName(name);
        this.members = members;
    }

    public void accept(JAXBTypeVisitor visitor) throws Exception {
        visitor.visit(this);
    }

    public List<RpcLitMember> getRpcLitMembers() {
        return this.members;
    }

    public List<RpcLitMember> setRpcLitMembers(List<RpcLitMember> members) {
        this.members = members;
        return this.members;
    }

    public void addRpcLitMember(RpcLitMember member) {
        this.members.add(member);
    }

    public JAXBModel getJaxbModel() {
        return this.jaxbModel;
    }

    public void setJaxbModel(JAXBModel jaxbModel) {
        this.jaxbModel = jaxbModel;
    }

    @Override
    public boolean isLiteralType() {
        return true;
    }
}

