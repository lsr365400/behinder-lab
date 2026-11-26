/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.reader.gbind.Choice;
import com.sun.tools.internal.xjc.reader.gbind.Element;
import com.sun.tools.internal.xjc.reader.gbind.Expression;
import com.sun.tools.internal.xjc.reader.gbind.OneOrMore;
import com.sun.tools.internal.xjc.reader.gbind.Sequence;
import com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.GElementImpl;
import com.sun.tools.internal.xjc.reader.xmlschema.GWildcardElement;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.visitor.XSTermFunction;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import javax.xml.namespace.QName;

public final class ExpressionBuilder
implements XSTermFunction<Expression> {
    private GWildcardElement wildcard = null;
    private final Map<QName, GElementImpl> decls = new HashMap<QName, GElementImpl>();
    private XSParticle current;

    public static Expression createTree(XSParticle p) {
        return new ExpressionBuilder().particle(p);
    }

    private ExpressionBuilder() {
    }

    @Override
    public Expression wildcard(XSWildcard wc) {
        if (this.wildcard == null) {
            this.wildcard = new GWildcardElement();
        }
        this.wildcard.merge(wc);
        this.wildcard.particles.add(this.current);
        return this.wildcard;
    }

    @Override
    public Expression modelGroupDecl(XSModelGroupDecl decl) {
        return this.modelGroup(decl.getModelGroup());
    }

    @Override
    public Expression modelGroup(XSModelGroup group2) {
        XSModelGroup.Compositor comp = group2.getCompositor();
        if (comp == XSModelGroup.CHOICE) {
            Expression e = Expression.EPSILON;
            for (XSParticle p : group2.getChildren()) {
                e = e == null ? this.particle(p) : new Choice(e, this.particle(p));
            }
            return e;
        }
        Expression e = Expression.EPSILON;
        for (XSParticle p : group2.getChildren()) {
            e = e == null ? this.particle(p) : new Sequence(e, this.particle(p));
        }
        return e;
    }

    @Override
    public Element elementDecl(XSElementDecl decl) {
        QName n = BGMBuilder.getName(decl);
        GElementImpl e = this.decls.get(n);
        if (e == null) {
            e = new GElementImpl(n, decl);
            this.decls.put(n, e);
        }
        e.particles.add(this.current);
        assert (this.current.getTerm() == decl);
        return e;
    }

    public Expression particle(XSParticle p) {
        this.current = p;
        Expression e = p.getTerm().apply(this);
        if (p.isRepeated()) {
            e = new OneOrMore(e);
        }
        if (BigInteger.ZERO.equals(p.getMinOccurs())) {
            e = new Choice(e, Expression.EPSILON);
        }
        return e;
    }
}

