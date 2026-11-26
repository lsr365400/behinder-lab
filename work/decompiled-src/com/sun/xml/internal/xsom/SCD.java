/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.impl.scd.Iterators;
import com.sun.xml.internal.xsom.impl.scd.ParseException;
import com.sun.xml.internal.xsom.impl.scd.SCDImpl;
import com.sun.xml.internal.xsom.impl.scd.SCDParser;
import com.sun.xml.internal.xsom.impl.scd.Step;
import com.sun.xml.internal.xsom.impl.scd.TokenMgrError;
import com.sun.xml.internal.xsom.util.DeferedCollection;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import javax.xml.namespace.NamespaceContext;

public abstract class SCD {
    public static SCD create(String path, NamespaceContext nsContext) throws java.text.ParseException {
        try {
            SCDParser p = new SCDParser(path, nsContext);
            List list = p.RelativeSchemaComponentPath();
            return new SCDImpl(path, list.toArray(new Step[list.size()]));
        } catch (TokenMgrError e) {
            throw SCD.setCause(new java.text.ParseException(e.getMessage(), -1), e);
        } catch (ParseException e) {
            throw SCD.setCause(new java.text.ParseException(e.getMessage(), e.currentToken.beginColumn), e);
        }
    }

    private static java.text.ParseException setCause(java.text.ParseException e, Throwable x) {
        e.initCause(x);
        return e;
    }

    public final Collection<XSComponent> select(XSComponent contextNode) {
        return new DeferedCollection<XSComponent>(this.select(Iterators.singleton(contextNode)));
    }

    public final Collection<XSComponent> select(XSSchemaSet contextNode) {
        return this.select(contextNode.getSchemas());
    }

    public final XSComponent selectSingle(XSComponent contextNode) {
        Iterator<XSComponent> r = this.select(Iterators.singleton(contextNode));
        if (r.hasNext()) {
            return r.next();
        }
        return null;
    }

    public final XSComponent selectSingle(XSSchemaSet contextNode) {
        Iterator<XSComponent> r = this.select(contextNode.iterateSchema());
        if (r.hasNext()) {
            return r.next();
        }
        return null;
    }

    public abstract Iterator<XSComponent> select(Iterator<? extends XSComponent> var1);

    public final Collection<XSComponent> select(Collection<? extends XSComponent> contextNodes) {
        return new DeferedCollection<XSComponent>(this.select(contextNodes.iterator()));
    }

    public abstract String toString();
}

