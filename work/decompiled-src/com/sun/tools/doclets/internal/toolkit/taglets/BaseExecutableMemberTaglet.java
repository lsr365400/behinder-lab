/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.tools.doclets.internal.toolkit.taglets.BaseTaglet;

public abstract class BaseExecutableMemberTaglet
extends BaseTaglet {
    @Override
    public boolean inField() {
        return false;
    }

    @Override
    public boolean inOverview() {
        return false;
    }

    @Override
    public boolean inPackage() {
        return false;
    }

    @Override
    public boolean inType() {
        return false;
    }

    @Override
    public boolean isInlineTag() {
        return false;
    }
}

