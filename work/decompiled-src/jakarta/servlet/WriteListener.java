/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package jakarta.servlet;

import java.io.IOException;
import java.util.EventListener;

public interface WriteListener
extends EventListener {
    public void onWritePossible() throws IOException;

    public void onError(Throwable var1);
}

