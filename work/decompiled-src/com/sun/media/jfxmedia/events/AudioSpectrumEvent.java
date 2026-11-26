/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.media.jfxmedia.events;

import com.sun.media.jfxmedia.effects.AudioSpectrum;
import com.sun.media.jfxmedia.events.PlayerEvent;

public class AudioSpectrumEvent
extends PlayerEvent {
    private AudioSpectrum source;
    private double timestamp;
    private double duration;
    private boolean queryTimestamp;

    public AudioSpectrumEvent(AudioSpectrum audioSpectrum, double d, double d2, boolean bl) {
        this.source = audioSpectrum;
        this.timestamp = d;
        this.duration = d2;
        this.queryTimestamp = bl;
    }

    public final AudioSpectrum getSource() {
        return this.source;
    }

    public final void setTimestamp(double d) {
        this.timestamp = d;
    }

    public final double getTimestamp() {
        return this.timestamp;
    }

    public final double getDuration() {
        return this.duration;
    }

    public final boolean queryTimestamp() {
        return this.queryTimestamp;
    }
}

