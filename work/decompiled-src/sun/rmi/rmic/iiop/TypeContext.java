/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import sun.rmi.rmic.iiop.ContextElement;
import sun.rmi.rmic.iiop.ContextStack;
import sun.rmi.rmic.iiop.Type;
import sun.rmi.rmic.iiop.ValueType;

class TypeContext {
    private int code = 0;
    private ContextElement element = null;
    private boolean isValue = false;

    TypeContext() {
    }

    public void set(int n, ContextElement contextElement) {
        this.code = n;
        this.element = contextElement;
        this.isValue = contextElement instanceof ValueType;
    }

    public int getCode() {
        return this.code;
    }

    public String getName() {
        return this.element.getElementName();
    }

    public Type getCandidateType() {
        if (this.element instanceof Type) {
            return (Type)this.element;
        }
        return null;
    }

    public String getTypeDescription() {
        if (this.element instanceof Type) {
            return ((Type)this.element).getTypeDescription();
        }
        return "[unknown type]";
    }

    public String toString() {
        if (this.element != null) {
            return ContextStack.getContextCodeString(this.code) + this.element.getElementName();
        }
        return ContextStack.getContextCodeString(this.code) + "null";
    }

    public boolean isValue() {
        return this.isValue;
    }

    public boolean isConstant() {
        return this.code == 7;
    }

    public void destroy() {
        if (this.element instanceof Type) {
            ((Type)this.element).destroy();
        }
        this.element = null;
    }
}

