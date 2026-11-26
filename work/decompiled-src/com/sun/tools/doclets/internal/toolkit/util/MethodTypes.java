/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

public enum MethodTypes {
    ALL(65535, "doclet.All_Methods", "t0", true),
    STATIC(1, "doclet.Static_Methods", "t1", false),
    INSTANCE(2, "doclet.Instance_Methods", "t2", false),
    ABSTRACT(4, "doclet.Abstract_Methods", "t3", false),
    CONCRETE(8, "doclet.Concrete_Methods", "t4", false),
    DEFAULT(16, "doclet.Default_Methods", "t5", false),
    DEPRECATED(32, "doclet.Deprecated_Methods", "t6", false);

    private final int value;
    private final String resourceKey;
    private final String tabId;
    private final boolean isDefaultTab;

    private MethodTypes(int n2, String string2, String string3, boolean bl) {
        this.value = n2;
        this.resourceKey = string2;
        this.tabId = string3;
        this.isDefaultTab = bl;
    }

    public int value() {
        return this.value;
    }

    public String resourceKey() {
        return this.resourceKey;
    }

    public String tabId() {
        return this.tabId;
    }

    public boolean isDefaultTab() {
        return this.isDefaultTab;
    }
}

