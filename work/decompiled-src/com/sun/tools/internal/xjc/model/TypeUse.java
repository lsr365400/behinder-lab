/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JExpression;
import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.xml.internal.bind.v2.model.core.ID;
import com.sun.xml.internal.xsom.XmlString;
import javax.activation.MimeType;

public interface TypeUse {
    public boolean isCollection();

    public CAdapter getAdapterUse();

    public CNonElement getInfo();

    public ID idUse();

    public MimeType getExpectedMimeType();

    public JExpression createConstant(Outline var1, XmlString var2);
}

