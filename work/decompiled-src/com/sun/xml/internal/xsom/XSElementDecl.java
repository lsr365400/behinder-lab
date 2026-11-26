/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSDeclaration;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSTerm;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.XmlString;
import java.util.List;
import java.util.Set;

public interface XSElementDecl
extends XSDeclaration,
XSTerm {
    public XSType getType();

    public boolean isNillable();

    public XSElementDecl getSubstAffiliation();

    public List<XSIdentityConstraint> getIdentityConstraints();

    public boolean isSubstitutionExcluded(int var1);

    public boolean isSubstitutionDisallowed(int var1);

    public boolean isAbstract();

    public XSElementDecl[] listSubstitutables();

    public Set<? extends XSElementDecl> getSubstitutables();

    public boolean canBeSubstitutedBy(XSElementDecl var1);

    public XmlString getDefaultValue();

    public XmlString getFixedValue();

    public Boolean getForm();
}

