/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.prism.impl.ps;

import com.sun.prism.impl.ps.CachingRoundRectRepState;
import com.sun.prism.impl.ps.CachingShapeRep;
import com.sun.prism.impl.ps.CachingShapeRepState;

public class CachingRoundRectRep
extends CachingShapeRep {
    @Override
    CachingShapeRepState createState() {
        return new CachingRoundRectRepState();
    }
}

