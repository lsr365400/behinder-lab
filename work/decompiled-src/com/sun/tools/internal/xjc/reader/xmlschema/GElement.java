/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.reader.gbind.Element;
import com.sun.xml.internal.xsom.XSParticle;
import java.util.HashSet;
import java.util.Set;

abstract class GElement
extends Element {
    final Set<XSParticle> particles = new HashSet<XSParticle>();

    GElement() {
    }

    abstract String getPropertyNameSeed();
}

