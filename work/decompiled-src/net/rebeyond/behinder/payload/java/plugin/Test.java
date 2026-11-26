/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.payload.java.plugin;

import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.HashMap;

public class Test
implements Serializable {
    private void readObject(ObjectInputStream in) {
    }

    public static void main(String[] args2) {
        HashMap a = new HashMap();
        System.out.println(a.getClass());
    }
}

