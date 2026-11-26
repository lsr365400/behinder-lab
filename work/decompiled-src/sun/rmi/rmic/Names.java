/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic;

import sun.tools.java.Identifier;

public class Names {
    public static final Identifier stubFor(Identifier identifier) {
        return Identifier.lookup(identifier + "_Stub");
    }

    public static final Identifier skeletonFor(Identifier identifier) {
        return Identifier.lookup(identifier + "_Skel");
    }

    public static final Identifier mangleClass(Identifier identifier) {
        if (!identifier.isInner()) {
            return identifier;
        }
        Identifier identifier2 = Identifier.lookup(identifier.getFlatName().toString().replace('.', '$'));
        if (identifier2.isInner()) {
            throw new Error("failed to mangle inner class name");
        }
        return Identifier.lookup(identifier.getQualifier(), identifier2);
    }
}

