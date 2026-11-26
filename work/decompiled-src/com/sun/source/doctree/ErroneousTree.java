/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.doctree;

import com.sun.source.doctree.TextTree;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;
import jdk.Exported;

@Exported
public interface ErroneousTree
extends TextTree {
    public Diagnostic<JavaFileObject> getDiagnostic();
}

