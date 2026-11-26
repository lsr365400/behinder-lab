/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.framework;

import com.sun.tools.internal.ws.wsdl.framework.Entity;
import javax.xml.namespace.QName;

public interface ParserListener {
    public void ignoringExtension(Entity var1, QName var2, QName var3);

    public void doneParsingEntity(QName var1, Entity var2);
}

