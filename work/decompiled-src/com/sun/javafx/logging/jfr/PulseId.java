/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.logging.jfr;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import jdk.jfr.Description;
import jdk.jfr.Name;
import jdk.jfr.Relational;

@Relational
@Name(value="javafx.PulseId")
@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.FIELD})
@Description(value="Binds events with same pulse id together")
public @interface PulseId {
}

