/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.TypeUseImpl;
import com.sun.xml.internal.bind.v2.TODO;
import com.sun.xml.internal.bind.v2.model.core.ID;
import javax.activation.MimeType;
import javax.xml.bind.annotation.adapters.XmlAdapter;

public final class TypeUseFactory {
    private TypeUseFactory() {
    }

    public static TypeUse makeID(TypeUse t2, ID id) {
        if (t2.idUse() != ID.NONE) {
            throw new IllegalStateException();
        }
        return new TypeUseImpl(t2.getInfo(), t2.isCollection(), id, t2.getExpectedMimeType(), t2.getAdapterUse());
    }

    public static TypeUse makeMimeTyped(TypeUse t2, MimeType mt) {
        if (t2.getExpectedMimeType() != null) {
            throw new IllegalStateException();
        }
        return new TypeUseImpl(t2.getInfo(), t2.isCollection(), t2.idUse(), mt, t2.getAdapterUse());
    }

    public static TypeUse makeCollection(TypeUse t2) {
        if (t2.isCollection()) {
            return t2;
        }
        CAdapter au = t2.getAdapterUse();
        if (au != null && !au.isWhitespaceAdapter()) {
            TODO.checkSpec();
            return CBuiltinLeafInfo.STRING_LIST;
        }
        return new TypeUseImpl(t2.getInfo(), true, t2.idUse(), t2.getExpectedMimeType(), null);
    }

    public static TypeUse adapt(TypeUse t2, CAdapter adapter) {
        assert (t2.getAdapterUse() == null);
        return new TypeUseImpl(t2.getInfo(), t2.isCollection(), t2.idUse(), t2.getExpectedMimeType(), adapter);
    }

    public static TypeUse adapt(TypeUse t2, Class<? extends XmlAdapter> adapter, boolean copy) {
        return TypeUseFactory.adapt(t2, new CAdapter(adapter, copy));
    }
}

