/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.util;

import java.lang.reflect.Modifier;
import sun.tools.java.ClassDefinition;
import sun.tools.java.MemberDefinition;

public class ModifierFilter
extends Modifier {
    public static final long PACKAGE = Long.MIN_VALUE;
    public static final long ALL_ACCESS = -9223372036854775801L;
    private long oneOf;
    private long must;
    private long cannot;
    private static final int ACCESS_BITS = 7;

    public ModifierFilter(long l) {
        this(l, 0L, 0L);
    }

    public ModifierFilter(long l, long l2, long l3) {
        this.oneOf = l;
        this.must = l2;
        this.cannot = l3;
    }

    public boolean checkModifier(int n) {
        long l = (n & 7) == 0 ? (long)n | Long.MIN_VALUE : (long)n;
        return (this.oneOf == 0L || (this.oneOf & l) != 0L) && (this.must & l) == this.must && (this.cannot & l) == 0L;
    }

    public boolean checkMember(MemberDefinition memberDefinition) {
        return this.checkModifier(memberDefinition.getModifiers());
    }

    public boolean checkClass(ClassDefinition classDefinition) {
        return this.checkModifier(classDefinition.getModifiers());
    }
}

