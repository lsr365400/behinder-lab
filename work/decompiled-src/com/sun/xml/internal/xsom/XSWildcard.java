/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSTerm;
import com.sun.xml.internal.xsom.visitor.XSWildcardFunction;
import com.sun.xml.internal.xsom.visitor.XSWildcardVisitor;
import java.util.Collection;
import java.util.Iterator;

public interface XSWildcard
extends XSComponent,
XSTerm {
    public static final int LAX = 1;
    public static final int STRTICT = 2;
    public static final int SKIP = 3;

    public int getMode();

    public boolean acceptsNamespace(String var1);

    public void visit(XSWildcardVisitor var1);

    public <T> T apply(XSWildcardFunction<T> var1);

    public static interface Any
    extends XSWildcard {
    }

    public static interface Other
    extends XSWildcard {
        public String getOtherNamespace();
    }

    public static interface Union
    extends XSWildcard {
        public Iterator<String> iterateNamespaces();

        public Collection<String> getNamespaces();
    }
}

