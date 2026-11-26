/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.scene.transform;

import javafx.beans.NamedArg;

public class NonInvertibleTransformException
extends Exception {
    public NonInvertibleTransformException(@NamedArg(value="message") String string) {
        super(string);
    }
}

