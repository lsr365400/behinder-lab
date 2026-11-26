/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.scene;

import com.sun.javafx.geom.BaseBounds;
import com.sun.javafx.geom.transform.BaseTransform;
import javafx.scene.Node;

public interface BoundsAccessor {
    public BaseBounds getGeomBounds(BaseBounds var1, BaseTransform var2, Node var3);
}

