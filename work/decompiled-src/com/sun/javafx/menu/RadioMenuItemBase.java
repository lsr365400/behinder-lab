/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.menu;

import com.sun.javafx.menu.MenuItemBase;
import javafx.beans.property.BooleanProperty;

public interface RadioMenuItemBase
extends MenuItemBase {
    public void setSelected(boolean var1);

    public boolean isSelected();

    public BooleanProperty selectedProperty();
}

