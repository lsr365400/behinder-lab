/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.tk;

import com.sun.javafx.tk.TKStage;
import java.util.List;

public interface TKListener {
    public void changedTopLevelWindows(List<TKStage> var1);

    public void exitedLastNestedLoop();
}

