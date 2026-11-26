/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.framework;

import com.sun.tools.internal.ws.wsdl.framework.ValidationException;
import javax.xml.namespace.QName;

public class NoSuchEntityException
extends ValidationException {
    public NoSuchEntityException(QName name) {
        super("entity.notFoundByQName", name.getLocalPart(), name.getNamespaceURI());
    }

    public NoSuchEntityException(String id) {
        super("entity.notFoundByID", id);
    }

    @Override
    public String getDefaultResourceBundleName() {
        return "com.sun.tools.internal.ws.resources.wsdl";
    }
}

