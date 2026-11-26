/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.document;

import com.sun.tools.internal.ws.api.wsdl.TWSDLExtensible;
import com.sun.tools.internal.ws.api.wsdl.TWSDLExtension;
import com.sun.tools.internal.ws.wscompile.ErrorReceiver;
import com.sun.tools.internal.ws.wsdl.document.Documentation;
import com.sun.tools.internal.ws.wsdl.document.Kinds;
import com.sun.tools.internal.ws.wsdl.document.Operation;
import com.sun.tools.internal.ws.wsdl.document.WSDLConstants;
import com.sun.tools.internal.ws.wsdl.document.WSDLDocumentVisitor;
import com.sun.tools.internal.ws.wsdl.framework.Defining;
import com.sun.tools.internal.ws.wsdl.framework.Entity;
import com.sun.tools.internal.ws.wsdl.framework.EntityAction;
import com.sun.tools.internal.ws.wsdl.framework.ExtensibilityHelper;
import com.sun.tools.internal.ws.wsdl.framework.GlobalEntity;
import com.sun.tools.internal.ws.wsdl.framework.Kind;
import com.sun.tools.internal.ws.wsdl.framework.ValidationException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public class PortType
extends GlobalEntity
implements TWSDLExtensible {
    private TWSDLExtensible parent;
    private Documentation _documentation;
    private List _operations = new ArrayList();
    private Set _operationKeys = new HashSet();
    private ExtensibilityHelper _helper = new ExtensibilityHelper();

    public PortType(Defining defining, Locator locator, ErrorReceiver errReceiver) {
        super(defining, locator, errReceiver);
    }

    public void add(Operation operation) {
        String key = operation.getUniqueKey();
        if (this._operationKeys.contains(key)) {
            throw new ValidationException("validation.ambiguousName", operation.getName());
        }
        this._operationKeys.add(key);
        this._operations.add(operation);
    }

    public Iterator operations() {
        return this._operations.iterator();
    }

    public Set getOperationsNamed(String s) {
        HashSet<Operation> result = new HashSet<Operation>();
        for (Operation operation : this._operations) {
            if (!operation.getName().equals(s)) continue;
            result.add(operation);
        }
        return result;
    }

    @Override
    public Kind getKind() {
        return Kinds.PORT_TYPE;
    }

    @Override
    public QName getElementName() {
        return WSDLConstants.QNAME_PORT_TYPE;
    }

    public Documentation getDocumentation() {
        return this._documentation;
    }

    public void setDocumentation(Documentation d) {
        this._documentation = d;
    }

    @Override
    public void withAllSubEntitiesDo(EntityAction action) {
        super.withAllSubEntitiesDo(action);
        Iterator iter = this._operations.iterator();
        while (iter.hasNext()) {
            action.perform((Entity)iter.next());
        }
        this._helper.withAllSubEntitiesDo(action);
    }

    public void accept(WSDLDocumentVisitor visitor) throws Exception {
        visitor.preVisit(this);
        this._helper.accept(visitor);
        Iterator iter = this._operations.iterator();
        while (iter.hasNext()) {
            ((Operation)iter.next()).accept(visitor);
        }
        visitor.postVisit(this);
    }

    @Override
    public void validateThis() {
        if (this.getName() == null) {
            this.failValidation("validation.missingRequiredAttribute", "name");
        }
    }

    @Override
    public String getNameValue() {
        return this.getName();
    }

    @Override
    public String getNamespaceURI() {
        return this.getDefining().getTargetNamespaceURI();
    }

    @Override
    public QName getWSDLElementName() {
        return this.getElementName();
    }

    @Override
    public void addExtension(TWSDLExtension e) {
        this._helper.addExtension(e);
    }

    public Iterable<TWSDLExtension> extensions() {
        return this._helper.extensions();
    }

    @Override
    public TWSDLExtensible getParent() {
        return this.parent;
    }

    public void setParent(TWSDLExtensible parent) {
        this.parent = parent;
    }
}

