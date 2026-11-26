/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.media.jfxmedia.events;

import com.sun.media.jfxmedia.events.NewFrameEvent;

public interface VideoRendererListener {
    public void videoFrameUpdated(NewFrameEvent var1);

    public void releaseVideoFrames();
}

