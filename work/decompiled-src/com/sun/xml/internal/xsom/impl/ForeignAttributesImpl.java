/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.ForeignAttributes;
import org.relaxng.datatype.ValidationContext;
import org.xml.sax.Locator;
import org.xml.sax.helpers.AttributesImpl;

public final class ForeignAttributesImpl
extends AttributesImpl
implements ForeignAttributes {
    private final ValidationContext context;
    private final Locator locator;
    final ForeignAttributesImpl next;

    public ForeignAttributesImpl(ValidationContext context, Locator locator, ForeignAttributesImpl next) {
        this.context = context;
        this.locator = locator;
        this.next = next;
    }

    @Override
    public ValidationContext getContext() {
        return this.context;
    }

    @Override
    public Locator getLocator() {
        return this.locator;
    }
}

