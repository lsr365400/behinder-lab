/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.logging.jfr;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Enabled;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.StackTrace;

@Name(value="javafx.Input")
@Label(value="JavaFX Input")
@Category(value={"JavaFX"})
@Description(value="JavaFX input event")
@StackTrace(value=false)
@Enabled(value=false)
public final class JFRInputEvent
extends Event {
    @Label(value="Input Type")
    @Description(value="Input event type")
    private String input;

    public String getInput() {
        return this.input;
    }

    public void setInput(String string) {
        this.input = string;
    }
}

