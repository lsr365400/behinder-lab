/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.scene.control;

import javafx.scene.Node;
import javafx.scene.control.Skinnable;

public interface Skin<C extends Skinnable> {
    public C getSkinnable();

    public Node getNode();

    public void dispose();
}

