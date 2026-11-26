/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.TypeMirror;

public final class Reference {
    public final TypeMirror type;
    public final Element annotations;

    public Reference(ExecutableElement method) {
        this(method.getReturnType(), method);
    }

    public Reference(VariableElement param) {
        this(param.asType(), param);
    }

    public Reference(TypeElement type, ProcessingEnvironment env) {
        this(env.getTypeUtils().getDeclaredType(type, new TypeMirror[0]), type);
    }

    public Reference(TypeMirror type, Element annotations) {
        if (type == null || annotations == null) {
            throw new IllegalArgumentException();
        }
        this.type = type;
        this.annotations = annotations;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reference)) {
            return false;
        }
        Reference that = (Reference)o;
        return this.annotations.equals(that.annotations) && this.type.equals(that.type);
    }

    public int hashCode() {
        return 29 * this.type.hashCode() + this.annotations.hashCode();
    }
}

