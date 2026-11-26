/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.tools.doclets.internal.toolkit.taglets.BaseTaglet;

public abstract class BaseInlineTaglet
extends BaseTaglet {
    @Override
    public boolean isInlineTag() {
        return true;
    }
}

