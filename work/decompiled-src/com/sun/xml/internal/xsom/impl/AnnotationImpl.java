/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSAnnotation;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

public class AnnotationImpl
implements XSAnnotation {
    private Object annotation;
    private final Locator locator;
    private static final LocatorImplUnmodifiable NULL_LOCATION = new LocatorImplUnmodifiable();

    @Override
    public Object getAnnotation() {
        return this.annotation;
    }

    @Override
    public Object setAnnotation(Object o) {
        Object r = this.annotation;
        this.annotation = o;
        return r;
    }

    @Override
    public Locator getLocator() {
        return this.locator;
    }

    public AnnotationImpl(Object o, Locator _loc) {
        this.annotation = o;
        this.locator = _loc;
    }

    public AnnotationImpl() {
        this.locator = NULL_LOCATION;
    }

    private static class LocatorImplUnmodifiable
    extends LocatorImpl {
        private LocatorImplUnmodifiable() {
        }

        @Override
        public void setColumnNumber(int columnNumber) {
        }

        @Override
        public void setPublicId(String publicId) {
        }

        @Override
        public void setSystemId(String systemId) {
        }

        @Override
        public void setLineNumber(int lineNumber) {
        }
    }
}

