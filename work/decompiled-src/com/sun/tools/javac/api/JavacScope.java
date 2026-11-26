/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.api;

import com.sun.source.tree.Scope;
import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Env;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;

public class JavacScope
implements Scope {
    protected final Env<AttrContext> env;

    JavacScope(Env<AttrContext> env) {
        env.getClass();
        this.env = env;
    }

    @Override
    public JavacScope getEnclosingScope() {
        if (this.env.outer != null && this.env.outer != this.env) {
            return new JavacScope(this.env.outer);
        }
        return new JavacScope(this.env){

            @Override
            public boolean isStarImportScope() {
                return true;
            }

            @Override
            public JavacScope getEnclosingScope() {
                return null;
            }

            @Override
            public Iterable<? extends Element> getLocalElements() {
                return this.env.toplevel.starImportScope.getElements();
            }
        };
    }

    @Override
    public TypeElement getEnclosingClass() {
        return this.env.outer == null || this.env.outer == this.env ? null : this.env.enclClass.sym;
    }

    @Override
    public ExecutableElement getEnclosingMethod() {
        return this.env.enclMethod == null ? null : this.env.enclMethod.sym;
    }

    @Override
    public Iterable<? extends Element> getLocalElements() {
        return ((AttrContext)this.env.info).getLocalElements();
    }

    public Env<AttrContext> getEnv() {
        return this.env;
    }

    public boolean isStarImportScope() {
        return false;
    }

    public boolean equals(Object object) {
        if (object instanceof JavacScope) {
            JavacScope javacScope = (JavacScope)object;
            return this.env.equals(javacScope.env) && this.isStarImportScope() == javacScope.isStarImportScope();
        }
        return false;
    }

    public int hashCode() {
        return this.env.hashCode() + (this.isStarImportScope() ? 1 : 0);
    }

    public String toString() {
        return "JavacScope[env=" + this.env + ",starImport=" + this.isStarImportScope() + "]";
    }
}

