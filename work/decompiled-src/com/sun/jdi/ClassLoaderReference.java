/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import java.util.List;
import jdk.Exported;

@Exported
public interface ClassLoaderReference
extends ObjectReference {
    public List<ReferenceType> definedClasses();

    public List<ReferenceType> visibleClasses();
}

