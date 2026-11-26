/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.ast.om.ParsedNameClass;
import com.sun.xml.internal.rngom.nc.AnyNameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import com.sun.xml.internal.rngom.nc.NameClassWalker;
import com.sun.xml.internal.rngom.nc.NullNameClass;
import com.sun.xml.internal.rngom.nc.OverlapDetector;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import javax.xml.namespace.QName;

public abstract class NameClass
implements ParsedNameClass,
Serializable {
    static final int SPECIFICITY_NONE = -1;
    static final int SPECIFICITY_ANY_NAME = 0;
    static final int SPECIFICITY_NS_NAME = 1;
    static final int SPECIFICITY_NAME = 2;
    public static final NameClass ANY = new AnyNameClass();
    public static final NameClass NULL = new NullNameClass();

    public abstract boolean contains(QName var1);

    public abstract int containsSpecificity(QName var1);

    public abstract <V> V accept(NameClassVisitor<V> var1);

    public abstract boolean isOpen();

    public Set<QName> listNames() {
        final HashSet<QName> names = new HashSet<QName>();
        this.accept(new NameClassWalker(){

            @Override
            public Void visitName(QName name) {
                names.add(name);
                return null;
            }
        });
        return names;
    }

    public final boolean hasOverlapWith(NameClass nc2) {
        return OverlapDetector.overlap(this, nc2);
    }
}

