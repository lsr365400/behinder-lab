/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSTerm;
import java.math.BigInteger;

public interface XSParticle
extends XSContentType {
    public static final int UNBOUNDED = -1;

    public BigInteger getMinOccurs();

    public BigInteger getMaxOccurs();

    public boolean isRepeated();

    public XSTerm getTerm();
}

