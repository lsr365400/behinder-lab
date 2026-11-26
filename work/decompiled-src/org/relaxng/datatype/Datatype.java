/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package org.relaxng.datatype;

import org.relaxng.datatype.DatatypeException;
import org.relaxng.datatype.DatatypeStreamingValidator;
import org.relaxng.datatype.ValidationContext;

public interface Datatype {
    public static final int ID_TYPE_NULL = 0;
    public static final int ID_TYPE_ID = 1;
    public static final int ID_TYPE_IDREF = 2;
    public static final int ID_TYPE_IDREFS = 3;

    public boolean isValid(String var1, ValidationContext var2);

    public void checkValid(String var1, ValidationContext var2) throws DatatypeException;

    public DatatypeStreamingValidator createStreamingValidator(ValidationContext var1);

    public Object createValue(String var1, ValidationContext var2);

    public boolean sameValue(Object var1, Object var2);

    public int valueHashCode(Object var1);

    public int getIdType();

    public boolean isContextDependent();
}

