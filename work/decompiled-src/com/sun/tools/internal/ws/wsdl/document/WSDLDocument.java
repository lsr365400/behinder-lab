/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.document;

import com.sun.tools.internal.ws.wscompile.ErrorReceiver;
import com.sun.tools.internal.ws.wsdl.document.Definitions;
import com.sun.tools.internal.ws.wsdl.document.Port;
import com.sun.tools.internal.ws.wsdl.document.Service;
import com.sun.tools.internal.ws.wsdl.document.WSDLDocumentVisitor;
import com.sun.tools.internal.ws.wsdl.framework.AbstractDocument;
import com.sun.tools.internal.ws.wsdl.framework.Entity;
import com.sun.tools.internal.ws.wsdl.framework.EntityAction;
import com.sun.tools.internal.ws.wsdl.framework.EntityReferenceAction;
import com.sun.tools.internal.ws.wsdl.framework.EntityReferenceValidator;
import com.sun.tools.internal.ws.wsdl.framework.Kind;
import com.sun.tools.internal.ws.wsdl.framework.NoSuchEntityException;
import com.sun.tools.internal.ws.wsdl.framework.ValidationException;
import com.sun.tools.internal.ws.wsdl.parser.MetadataFinder;
import java.util.ArrayList;
import java.util.Iterator;
import javax.xml.namespace.QName;

public class WSDLDocument
extends AbstractDocument {
    private Definitions _definitions;

    public WSDLDocument(MetadataFinder forest, ErrorReceiver errReceiver) {
        super(forest, errReceiver);
    }

    public Definitions getDefinitions() {
        return this._definitions;
    }

    public void setDefinitions(Definitions d) {
        this._definitions = d;
    }

    public QName[] getAllServiceQNames() {
        ArrayList<QName> serviceQNames = new ArrayList<QName>();
        Iterator<Service> iter = this.getDefinitions().services();
        while (iter.hasNext()) {
            Service next = iter.next();
            String targetNamespace = next.getDefining().getTargetNamespaceURI();
            String localName = next.getName();
            QName serviceQName = new QName(targetNamespace, localName);
            serviceQNames.add(serviceQName);
        }
        return serviceQNames.toArray(new QName[serviceQNames.size()]);
    }

    public QName[] getAllPortQNames() {
        ArrayList<QName> portQNames = new ArrayList<QName>();
        Iterator<Service> iter = this.getDefinitions().services();
        while (iter.hasNext()) {
            Service next = iter.next();
            Iterator<Port> piter = next.ports();
            while (piter.hasNext()) {
                Port pnext = piter.next();
                String targetNamespace = pnext.getDefining().getTargetNamespaceURI();
                String localName = pnext.getName();
                QName portQName = new QName(targetNamespace, localName);
                portQNames.add(portQName);
            }
        }
        return portQNames.toArray(new QName[portQNames.size()]);
    }

    public QName[] getPortQNames(String serviceNameLocalPart) {
        ArrayList<QName> portQNames = new ArrayList<QName>();
        Iterator<Service> iter = this.getDefinitions().services();
        while (iter.hasNext()) {
            Service next = iter.next();
            if (!next.getName().equals(serviceNameLocalPart)) continue;
            Iterator<Port> piter = next.ports();
            while (piter.hasNext()) {
                Port pnext = piter.next();
                String targetNamespace = pnext.getDefining().getTargetNamespaceURI();
                String localName = pnext.getName();
                QName portQName = new QName(targetNamespace, localName);
                portQNames.add(portQName);
            }
        }
        return portQNames.toArray(new QName[portQNames.size()]);
    }

    public void accept(WSDLDocumentVisitor visitor) throws Exception {
        this._definitions.accept(visitor);
    }

    @Override
    public void validate(EntityReferenceValidator validator) {
        GloballyValidatingAction action = new GloballyValidatingAction(this, validator);
        this.withAllSubEntitiesDo(action);
        if (action.getException() != null) {
            throw action.getException();
        }
    }

    @Override
    protected Entity getRoot() {
        return this._definitions;
    }

    private static class GloballyValidatingAction
    implements EntityAction,
    EntityReferenceAction {
        private ValidationException _exception;
        private AbstractDocument _document;
        private EntityReferenceValidator _validator;

        public GloballyValidatingAction(AbstractDocument document, EntityReferenceValidator validator) {
            this._document = document;
            this._validator = validator;
        }

        @Override
        public void perform(Entity entity) {
            block2: {
                try {
                    entity.validateThis();
                    entity.withAllEntityReferencesDo(this);
                    entity.withAllSubEntitiesDo(this);
                } catch (ValidationException e) {
                    if (this._exception != null) break block2;
                    this._exception = e;
                }
            }
        }

        @Override
        public void perform(Kind kind, QName name) {
            block2: {
                try {
                    this._document.find(kind, name);
                } catch (NoSuchEntityException e) {
                    if (this._exception != null || this._validator != null && this._validator.isValid(kind, name)) break block2;
                    this._exception = e;
                }
            }
        }

        public ValidationException getException() {
            return this._exception;
        }
    }
}

