/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model;

import com.sun.tools.internal.ws.processor.model.ModelException;
import com.sun.tools.internal.ws.processor.model.ModelObject;
import com.sun.tools.internal.ws.processor.model.ModelVisitor;
import com.sun.tools.internal.ws.processor.model.Operation;
import com.sun.tools.internal.ws.processor.model.java.JavaInterface;
import com.sun.tools.internal.ws.wsdl.document.PortType;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPStyle;
import com.sun.tools.internal.ws.wsdl.framework.Entity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.namespace.QName;
import javax.xml.ws.Provider;

public class Port
extends ModelObject {
    private SOAPStyle _style = null;
    private boolean _isWrapped = true;
    private String portGetter;
    private QName _name;
    private List<Operation> _operations = new ArrayList<Operation>();
    private JavaInterface _javaInterface;
    private String _address;
    private String _serviceImplName;
    private Map<String, Operation> operationsByName = new HashMap<String, Operation>();
    public Map<QName, PortType> portTypes = new HashMap<QName, PortType>();

    public Port(Entity entity) {
        super(entity);
    }

    public Port(QName name, Entity entity) {
        super(entity);
        this._name = name;
    }

    public QName getName() {
        return this._name;
    }

    public void setName(QName n) {
        this._name = n;
    }

    public void addOperation(Operation operation) {
        this._operations.add(operation);
        this.operationsByName.put(operation.getUniqueName(), operation);
    }

    public Operation getOperationByUniqueName(String name) {
        if (this.operationsByName.size() != this._operations.size()) {
            this.initializeOperationsByName();
        }
        return this.operationsByName.get(name);
    }

    private void initializeOperationsByName() {
        this.operationsByName = new HashMap<String, Operation>();
        if (this._operations != null) {
            for (Operation operation : this._operations) {
                if (operation.getUniqueName() != null && this.operationsByName.containsKey(operation.getUniqueName())) {
                    throw new ModelException("model.uniqueness", new Object[0]);
                }
                this.operationsByName.put(operation.getUniqueName(), operation);
            }
        }
    }

    public List<Operation> getOperations() {
        return this._operations;
    }

    public void setOperations(List<Operation> l) {
        this._operations = l;
    }

    public JavaInterface getJavaInterface() {
        return this._javaInterface;
    }

    public void setJavaInterface(JavaInterface i) {
        this._javaInterface = i;
    }

    public String getAddress() {
        return this._address;
    }

    public void setAddress(String s) {
        this._address = s;
    }

    public String getServiceImplName() {
        return this._serviceImplName;
    }

    public void setServiceImplName(String name) {
        this._serviceImplName = name;
    }

    @Override
    public void accept(ModelVisitor visitor) throws Exception {
        visitor.visit(this);
    }

    public boolean isProvider() {
        String sei;
        JavaInterface intf = this.getJavaInterface();
        return intf != null && (sei = intf.getName()).equals(Provider.class.getName());
    }

    public String getPortGetter() {
        return this.portGetter;
    }

    public void setPortGetter(String portGetterName) {
        this.portGetter = portGetterName;
    }

    public SOAPStyle getStyle() {
        return this._style;
    }

    public void setStyle(SOAPStyle s) {
        this._style = s;
    }

    public boolean isWrapped() {
        return this._isWrapped;
    }

    public void setWrapped(boolean isWrapped) {
        this._isWrapped = isWrapped;
    }
}

