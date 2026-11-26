/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import java.util.Comparator;
import sun.rmi.rmic.iiop.ValueType;

class UserExceptionComparator
implements Comparator {
    UserExceptionComparator() {
    }

    public int compare(Object object, Object object2) {
        ValueType valueType = (ValueType)object;
        ValueType valueType2 = (ValueType)object2;
        int n = 0;
        if (this.isUserException(valueType)) {
            if (!this.isUserException(valueType2)) {
                n = -1;
            }
        } else if (this.isUserException(valueType2) && !this.isUserException(valueType)) {
            n = 1;
        }
        return n;
    }

    final boolean isUserException(ValueType valueType) {
        return valueType.isIDLEntityException() && !valueType.isCORBAUserException();
    }
}

