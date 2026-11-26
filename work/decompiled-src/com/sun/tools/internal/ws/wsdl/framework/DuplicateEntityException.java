/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.framework;

import com.sun.tools.internal.ws.wsdl.framework.Entity;
import com.sun.tools.internal.ws.wsdl.framework.GloballyKnown;
import com.sun.tools.internal.ws.wsdl.framework.Identifiable;
import com.sun.tools.internal.ws.wsdl.framework.ValidationException;

public class DuplicateEntityException
extends ValidationException {
    public DuplicateEntityException(GloballyKnown entity) {
        super("entity.duplicateWithType", entity.getElementName().getLocalPart(), entity.getName());
    }

    public DuplicateEntityException(Identifiable entity) {
        super("entity.duplicateWithType", entity.getElementName().getLocalPart(), entity.getID());
    }

    public DuplicateEntityException(Entity entity, String name) {
        super("entity.duplicateWithType", entity.getElementName().getLocalPart(), name);
    }

    @Override
    public String getDefaultResourceBundleName() {
        return "com.sun.tools.internal.ws.resources.wsdl";
    }
}

