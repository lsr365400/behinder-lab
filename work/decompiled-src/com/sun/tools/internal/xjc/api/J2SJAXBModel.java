/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

import com.sun.tools.internal.xjc.api.ErrorListener;
import com.sun.tools.internal.xjc.api.JAXBModel;
import com.sun.tools.internal.xjc.api.Reference;
import java.io.IOException;
import javax.xml.bind.SchemaOutputResolver;
import javax.xml.namespace.QName;
import javax.xml.transform.Result;

public interface J2SJAXBModel
extends JAXBModel {
    public QName getXmlTypeName(Reference var1);

    public void generateSchema(SchemaOutputResolver var1, ErrorListener var2) throws IOException;

    public void generateEpisodeFile(Result var1);
}

