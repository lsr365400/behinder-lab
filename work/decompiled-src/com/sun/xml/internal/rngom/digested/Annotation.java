/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.util.LocatorImpl;
import com.sun.xml.internal.rngom.digested.CommentListImpl;
import com.sun.xml.internal.rngom.digested.DAnnotation;
import com.sun.xml.internal.rngom.digested.ElementWrapper;
import javax.xml.namespace.QName;

class Annotation
implements Annotations<ElementWrapper, LocatorImpl, CommentListImpl> {
    private final DAnnotation a = new DAnnotation();

    Annotation() {
    }

    @Override
    public void addAttribute(String ns, String localName, String prefix, String value, LocatorImpl loc) throws BuildException {
        this.a.attributes.put(new QName(ns, localName, prefix), new DAnnotation.Attribute(ns, localName, prefix, value, loc));
    }

    @Override
    public void addElement(ElementWrapper ea) throws BuildException {
        this.a.contents.add(ea.element);
    }

    @Override
    public void addComment(CommentListImpl comments) throws BuildException {
    }

    @Override
    public void addLeadingComment(CommentListImpl comments) throws BuildException {
    }

    DAnnotation getResult() {
        return this.a;
    }
}

