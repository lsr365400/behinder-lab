/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.framework;

import com.sun.tools.internal.ws.wsdl.framework.Defining;
import com.sun.tools.internal.ws.wsdl.framework.Elemental;
import com.sun.tools.internal.ws.wsdl.framework.Kind;

public interface GloballyKnown
extends Elemental {
    public String getName();

    public Kind getKind();

    public Defining getDefining();
}

