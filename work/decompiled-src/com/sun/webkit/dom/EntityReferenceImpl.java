/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.dom;

import com.sun.webkit.dom.NodeImpl;
import org.w3c.dom.EntityReference;

public class EntityReferenceImpl
extends NodeImpl
implements EntityReference {
    EntityReferenceImpl(long l) {
        super(l);
    }

    static EntityReference getImpl(long l) {
        return (EntityReference)EntityReferenceImpl.create(l);
    }
}

