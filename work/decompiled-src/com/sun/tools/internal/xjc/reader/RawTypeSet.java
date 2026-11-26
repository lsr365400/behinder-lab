/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader;

import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CReferencePropertyInfo;
import com.sun.tools.internal.xjc.model.CTypeRef;
import com.sun.tools.internal.xjc.model.Multiplicity;
import com.sun.xml.internal.bind.v2.model.core.ID;
import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.activation.MimeType;

public final class RawTypeSet {
    public final Set<Ref> refs;
    public final Mode canBeTypeRefs;
    public final Multiplicity mul;
    private CElementPropertyInfo.CollectionMode collectionMode;

    public RawTypeSet(Set<Ref> refs, Multiplicity m) {
        this.refs = refs;
        this.mul = m;
        this.canBeTypeRefs = this.canBeTypeRefs();
    }

    public CElementPropertyInfo.CollectionMode getCollectionMode() {
        return this.collectionMode;
    }

    public boolean isRequired() {
        return this.mul.min.compareTo(BigInteger.ZERO) == 1;
    }

    private Mode canBeTypeRefs() {
        HashSet types = new HashSet();
        this.collectionMode = this.mul.isAtMostOnce() ? CElementPropertyInfo.CollectionMode.NOT_REPEATED : CElementPropertyInfo.CollectionMode.REPEATED_ELEMENT;
        Mode mode = Mode.SHOULD_BE_TYPEREF;
        for (Ref r : this.refs) {
            if ((mode = mode.or(r.canBeType(this))) == Mode.MUST_BE_REFERENCE) {
                return mode;
            }
            if (!types.add(r.toTypeRef(null).getTarget().getType())) {
                return Mode.MUST_BE_REFERENCE;
            }
            if (!r.isListOfValues()) continue;
            if (this.refs.size() > 1 || !this.mul.isAtMostOnce()) {
                return Mode.MUST_BE_REFERENCE;
            }
            this.collectionMode = CElementPropertyInfo.CollectionMode.REPEATED_VALUE;
        }
        return mode;
    }

    public void addTo(CElementPropertyInfo prop) {
        assert (this.canBeTypeRefs != Mode.MUST_BE_REFERENCE);
        if (this.mul.isZero()) {
            return;
        }
        List<CTypeRef> dst = prop.getTypes();
        for (Ref t2 : this.refs) {
            dst.add(t2.toTypeRef(prop));
        }
    }

    public void addTo(CReferencePropertyInfo prop) {
        if (this.mul.isZero()) {
            return;
        }
        for (Ref t2 : this.refs) {
            t2.toElementRef(prop);
        }
    }

    public ID id() {
        for (Ref t2 : this.refs) {
            ID id = t2.id();
            if (id == ID.NONE) continue;
            return id;
        }
        return ID.NONE;
    }

    public MimeType getExpectedMimeType() {
        for (Ref t2 : this.refs) {
            MimeType mt = t2.getExpectedMimeType();
            if (mt == null) continue;
            return mt;
        }
        return null;
    }

    public static enum Mode {
        SHOULD_BE_TYPEREF(0),
        CAN_BE_TYPEREF(1),
        MUST_BE_REFERENCE(2);

        private final int rank;

        private Mode(int rank) {
            this.rank = rank;
        }

        Mode or(Mode that) {
            switch (Math.max(this.rank, that.rank)) {
                case 0: {
                    return SHOULD_BE_TYPEREF;
                }
                case 1: {
                    return CAN_BE_TYPEREF;
                }
                case 2: {
                    return MUST_BE_REFERENCE;
                }
            }
            throw new AssertionError();
        }
    }

    public static abstract class Ref {
        protected abstract CTypeRef toTypeRef(CElementPropertyInfo var1);

        protected abstract void toElementRef(CReferencePropertyInfo var1);

        protected abstract Mode canBeType(RawTypeSet var1);

        protected abstract boolean isListOfValues();

        protected abstract ID id();

        protected MimeType getExpectedMimeType() {
            return null;
        }
    }
}

