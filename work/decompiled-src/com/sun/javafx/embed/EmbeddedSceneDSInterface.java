/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.embed;

import java.util.Set;
import javafx.scene.input.TransferMode;

public interface EmbeddedSceneDSInterface {
    public Set<TransferMode> getSupportedActions();

    public Object getData(String var1);

    public String[] getMimeTypes();

    public boolean isMimeTypeAvailable(String var1);

    public void dragDropEnd(TransferMode var1);
}

