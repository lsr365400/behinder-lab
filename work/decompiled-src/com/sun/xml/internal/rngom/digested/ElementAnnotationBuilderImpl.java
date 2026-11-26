/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.CommentList;
import com.sun.xml.internal.rngom.ast.builder.ElementAnnotationBuilder;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedElementAnnotation;
import com.sun.xml.internal.rngom.digested.ElementWrapper;
import org.w3c.dom.Element;

class ElementAnnotationBuilderImpl
implements ElementAnnotationBuilder {
    private final Element e;

    public ElementAnnotationBuilderImpl(Element e) {
        this.e = e;
    }

    public void addText(String value, Location loc, CommentList comments) throws BuildException {
        this.e.appendChild(this.e.getOwnerDocument().createTextNode(value));
    }

    public ParsedElementAnnotation makeElementAnnotation() throws BuildException {
        return new ElementWrapper(this.e);
    }

    @Override
    public void addAttribute(String ns, String localName, String prefix, String value, Location loc) throws BuildException {
        this.e.setAttributeNS(ns, localName, value);
    }

    @Override
    public void addElement(ParsedElementAnnotation ea) throws BuildException {
        this.e.appendChild(((ElementWrapper)ea).element);
    }

    @Override
    public void addComment(CommentList comments) throws BuildException {
    }

    @Override
    public void addLeadingComment(CommentList comments) throws BuildException {
    }
}

