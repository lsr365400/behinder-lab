/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.Type;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.ExecutableMemberDocImpl;
import com.sun.tools.javadoc.TypeMaker;
import java.lang.reflect.Modifier;

public class MethodDocImpl
extends ExecutableMemberDocImpl
implements MethodDoc {
    private String name;
    private String qualifiedName;

    public MethodDocImpl(DocEnv docEnv, Symbol.MethodSymbol methodSymbol) {
        super(docEnv, methodSymbol);
    }

    public MethodDocImpl(DocEnv docEnv, Symbol.MethodSymbol methodSymbol, TreePath treePath) {
        super(docEnv, methodSymbol, treePath);
    }

    @Override
    public boolean isMethod() {
        return true;
    }

    @Override
    public boolean isDefault() {
        return (this.sym.flags() & 0x80000000000L) != 0L;
    }

    @Override
    public boolean isAbstract() {
        return Modifier.isAbstract(this.getModifiers()) && !this.isDefault();
    }

    @Override
    public Type returnType() {
        return TypeMaker.getType(this.env, this.sym.type.getReturnType(), false);
    }

    @Override
    public ClassDoc overriddenClass() {
        Type type = this.overriddenType();
        return type != null ? type.asClassDoc() : null;
    }

    @Override
    public Type overriddenType() {
        if ((this.sym.flags() & 8L) != 0L) {
            return null;
        }
        Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)this.sym.owner;
        com.sun.tools.javac.code.Type type = this.env.types.supertype(classSymbol.type);
        while (type.hasTag(TypeTag.CLASS)) {
            Symbol.ClassSymbol classSymbol2 = (Symbol.ClassSymbol)type.tsym;
            Scope.Entry entry = this.membersOf(classSymbol2).lookup(this.sym.name);
            while (entry.scope != null) {
                if (this.sym.overrides(entry.sym, classSymbol, this.env.types, true)) {
                    return TypeMaker.getType(this.env, type);
                }
                entry = entry.next();
            }
            type = this.env.types.supertype(type);
        }
        return null;
    }

    @Override
    public MethodDoc overriddenMethod() {
        if ((this.sym.flags() & 8L) != 0L) {
            return null;
        }
        Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)this.sym.owner;
        com.sun.tools.javac.code.Type type = this.env.types.supertype(classSymbol.type);
        while (type.hasTag(TypeTag.CLASS)) {
            Symbol.ClassSymbol classSymbol2 = (Symbol.ClassSymbol)type.tsym;
            Scope.Entry entry = this.membersOf(classSymbol2).lookup(this.sym.name);
            while (entry.scope != null) {
                if (this.sym.overrides(entry.sym, classSymbol, this.env.types, true)) {
                    return this.env.getMethodDoc((Symbol.MethodSymbol)entry.sym);
                }
                entry = entry.next();
            }
            type = this.env.types.supertype(type);
        }
        return null;
    }

    private Scope membersOf(Symbol.ClassSymbol classSymbol) {
        try {
            return classSymbol.members();
        } catch (Symbol.CompletionFailure completionFailure) {
            return this.membersOf(classSymbol);
        }
    }

    @Override
    public boolean overrides(MethodDoc methodDoc) {
        Symbol.MethodSymbol methodSymbol = ((MethodDocImpl)methodDoc).sym;
        Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)this.sym.owner;
        return this.sym.name == methodSymbol.name && this.sym != methodSymbol && !this.sym.isStatic() && this.env.types.asSuper(classSymbol.type, methodSymbol.owner) != null && this.sym.overrides(methodSymbol, classSymbol, this.env.types, false);
    }

    @Override
    public String name() {
        if (this.name == null) {
            this.name = this.sym.name.toString();
        }
        return this.name;
    }

    @Override
    public String qualifiedName() {
        if (this.qualifiedName == null) {
            this.qualifiedName = this.sym.enclClass().getQualifiedName() + "." + this.sym.name;
        }
        return this.qualifiedName;
    }

    @Override
    public String toString() {
        return this.sym.enclClass().getQualifiedName() + "." + this.typeParametersString() + this.name() + this.signature();
    }
}

