/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.tools.internal.xjc.Plugin;
import com.sun.tools.internal.xjc.api.ErrorListener;
import com.sun.tools.internal.xjc.api.JAXBModel;
import com.sun.tools.internal.xjc.api.Mapping;
import com.sun.tools.internal.xjc.api.TypeAndAnnotation;
import java.util.Collection;
import java.util.List;
import javax.xml.namespace.QName;

public interface S2JJAXBModel
extends JAXBModel {
    public Mapping get(QName var1);

    public List<JClass> getAllObjectFactories();

    public Collection<? extends Mapping> getMappings();

    public TypeAndAnnotation getJavaType(QName var1);

    public JCodeModel generateCode(Plugin[] var1, ErrorListener var2);
}

