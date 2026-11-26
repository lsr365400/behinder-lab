/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSTerm;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ComponentImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunctionWithParam;
import com.sun.xml.internal.xsom.visitor.XSTermVisitor;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import com.sun.xml.internal.xsom.visitor.XSWildcardFunction;
import com.sun.xml.internal.xsom.visitor.XSWildcardVisitor;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.xml.sax.Locator;

public abstract class WildcardImpl
extends ComponentImpl
implements XSWildcard,
Ref.Term {
    private final int mode;

    protected WildcardImpl(SchemaDocumentImpl owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, int _mode) {
        super(owner, _annon, _loc, _fa);
        this.mode = _mode;
    }

    @Override
    public int getMode() {
        return this.mode;
    }

    public WildcardImpl union(SchemaDocumentImpl owner, WildcardImpl rhs) {
        Finite f;
        Other o;
        if (this instanceof Any || rhs instanceof Any) {
            return new Any(owner, null, null, null, this.mode);
        }
        if (this instanceof Finite && rhs instanceof Finite) {
            HashSet<String> values2 = new HashSet<String>();
            values2.addAll(((Finite)this).names);
            values2.addAll(((Finite)rhs).names);
            return new Finite(owner, null, null, null, values2, this.mode);
        }
        if (this instanceof Other && rhs instanceof Other) {
            if (((Other)this).otherNamespace.equals(((Other)rhs).otherNamespace)) {
                return new Other(owner, null, null, null, ((Other)this).otherNamespace, this.mode);
            }
            return new Other(owner, null, null, null, "", this.mode);
        }
        if (this instanceof Other) {
            o = (Other)this;
            f = (Finite)rhs;
        } else {
            o = (Other)rhs;
            f = (Finite)this;
        }
        if (f.names.contains(o.otherNamespace)) {
            return new Any(owner, null, null, null, this.mode);
        }
        return new Other(owner, null, null, null, o.otherNamespace, this.mode);
    }

    @Override
    public final void visit(XSVisitor visitor) {
        visitor.wildcard(this);
    }

    @Override
    public final void visit(XSTermVisitor visitor) {
        visitor.wildcard(this);
    }

    public Object apply(XSTermFunction function) {
        return function.wildcard(this);
    }

    @Override
    public <T, P> T apply(XSTermFunctionWithParam<T, P> function, P param) {
        return function.wildcard(this, param);
    }

    public Object apply(XSFunction function) {
        return function.wildcard(this);
    }

    @Override
    public boolean isWildcard() {
        return true;
    }

    @Override
    public boolean isModelGroupDecl() {
        return false;
    }

    @Override
    public boolean isModelGroup() {
        return false;
    }

    @Override
    public boolean isElementDecl() {
        return false;
    }

    @Override
    public XSWildcard asWildcard() {
        return this;
    }

    @Override
    public XSModelGroupDecl asModelGroupDecl() {
        return null;
    }

    @Override
    public XSModelGroup asModelGroup() {
        return null;
    }

    @Override
    public XSElementDecl asElementDecl() {
        return null;
    }

    @Override
    public XSTerm getTerm() {
        return this;
    }

    public static final class Any
    extends WildcardImpl
    implements XSWildcard.Any {
        public Any(SchemaDocumentImpl owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, int _mode) {
            super(owner, _annon, _loc, _fa, _mode);
        }

        @Override
        public boolean acceptsNamespace(String namespaceURI) {
            return true;
        }

        @Override
        public void visit(XSWildcardVisitor visitor) {
            visitor.any(this);
        }

        public Object apply(XSWildcardFunction function) {
            return function.any(this);
        }
    }

    public static final class Finite
    extends WildcardImpl
    implements XSWildcard.Union {
        private final Set<String> names;
        private final Set<String> namesView;

        public Finite(SchemaDocumentImpl owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, Set<String> ns, int _mode) {
            super(owner, _annon, _loc, _fa, _mode);
            this.names = ns;
            this.namesView = Collections.unmodifiableSet(this.names);
        }

        @Override
        public Iterator<String> iterateNamespaces() {
            return this.names.iterator();
        }

        @Override
        public Collection<String> getNamespaces() {
            return this.namesView;
        }

        @Override
        public boolean acceptsNamespace(String namespaceURI) {
            return this.names.contains(namespaceURI);
        }

        @Override
        public void visit(XSWildcardVisitor visitor) {
            visitor.union(this);
        }

        public Object apply(XSWildcardFunction function) {
            return function.union(this);
        }
    }

    public static final class Other
    extends WildcardImpl
    implements XSWildcard.Other {
        private final String otherNamespace;

        public Other(SchemaDocumentImpl owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String otherNamespace, int _mode) {
            super(owner, _annon, _loc, _fa, _mode);
            this.otherNamespace = otherNamespace;
        }

        @Override
        public String getOtherNamespace() {
            return this.otherNamespace;
        }

        @Override
        public boolean acceptsNamespace(String namespaceURI) {
            return !namespaceURI.equals(this.otherNamespace);
        }

        @Override
        public void visit(XSWildcardVisitor visitor) {
            visitor.other(this);
        }

        public Object apply(XSWildcardFunction function) {
            return function.other(this);
        }
    }
}

