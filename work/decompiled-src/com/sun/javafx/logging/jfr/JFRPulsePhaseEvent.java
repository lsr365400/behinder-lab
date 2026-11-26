/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.logging.jfr;

import com.sun.javafx.logging.jfr.PulseId;
import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Enabled;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.StackTrace;

@Name(value="javafx.PulsePhase")
@Label(value="JavaFX Pulse Phase")
@Category(value={"JavaFX"})
@Description(value="Describes a phase in JavaFX pulse processing")
@StackTrace(value=false)
@Enabled(value=false)
public final class JFRPulsePhaseEvent
extends Event {
    @PulseId
    @Label(value="Pulse Id")
    private int pulseId;
    @Label(value="Phase Name")
    private String phaseName;

    public int getPulseId() {
        return this.pulseId;
    }

    public void setPulseId(int n) {
        this.pulseId = n;
    }

    public String getPhaseName() {
        return this.phaseName;
    }

    public void setPhaseName(String string) {
        this.phaseName = string;
    }
}

