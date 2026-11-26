/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.nc.NameClass;
import javax.xml.namespace.QName;

public interface NameClassVisitor<V> {
    public V visitChoice(NameClass var1, NameClass var2);

    public V visitNsName(String var1);

    public V visitNsNameExcept(String var1, NameClass var2);

    public V visitAnyName();

    public V visitAnyNameExcept(NameClass var1);

    public V visitName(QName var1);

    public V visitNull();
}

