/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSDeclaration;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ComponentImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import org.xml.sax.Locator;

abstract class DeclarationImpl
extends ComponentImpl
implements XSDeclaration {
    private final String name;
    private final String targetNamespace;
    private final boolean anonymous;

    DeclarationImpl(SchemaDocumentImpl owner, AnnotationImpl _annon, Locator loc, ForeignAttributesImpl fa, String _targetNamespace, String _name, boolean _anonymous) {
        super(owner, _annon, loc, fa);
        this.targetNamespace = _targetNamespace;
        this.name = _name;
        this.anonymous = _anonymous;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getTargetNamespace() {
        return this.targetNamespace;
    }

    @Override
    public boolean isAnonymous() {
        return this.anonymous;
    }

    @Override
    public final boolean isGlobal() {
        return !this.isAnonymous();
    }

    @Override
    public final boolean isLocal() {
        return this.isAnonymous();
    }
}

