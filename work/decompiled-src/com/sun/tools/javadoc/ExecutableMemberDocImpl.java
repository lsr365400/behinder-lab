/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ExecutableMemberDoc;
import com.sun.javadoc.ParamTag;
import com.sun.javadoc.Parameter;
import com.sun.javadoc.SourcePosition;
import com.sun.javadoc.ThrowsTag;
import com.sun.javadoc.TypeVariable;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javadoc.ClassDocImpl;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.MemberDocImpl;
import com.sun.tools.javadoc.ParameterImpl;
import com.sun.tools.javadoc.SourcePositionImpl;
import com.sun.tools.javadoc.TypeMaker;
import java.lang.reflect.Modifier;
import java.text.CollationKey;

public abstract class ExecutableMemberDocImpl
extends MemberDocImpl
implements ExecutableMemberDoc {
    protected final Symbol.MethodSymbol sym;

    public ExecutableMemberDocImpl(DocEnv docEnv, Symbol.MethodSymbol methodSymbol, TreePath treePath) {
        super(docEnv, methodSymbol, treePath);
        this.sym = methodSymbol;
    }

    public ExecutableMemberDocImpl(DocEnv docEnv, Symbol.MethodSymbol methodSymbol) {
        this(docEnv, methodSymbol, null);
    }

    @Override
    protected long getFlags() {
        return this.sym.flags();
    }

    @Override
    protected Symbol.ClassSymbol getContainingClass() {
        return this.sym.enclClass();
    }

    @Override
    public boolean isNative() {
        return Modifier.isNative(this.getModifiers());
    }

    @Override
    public boolean isSynchronized() {
        return Modifier.isSynchronized(this.getModifiers());
    }

    @Override
    public boolean isVarArgs() {
        return (this.sym.flags() & 0x400000000L) != 0L && !this.env.legacyDoclet;
    }

    @Override
    public boolean isSynthetic() {
        return (this.sym.flags() & 0x1000L) != 0L;
    }

    @Override
    public boolean isIncluded() {
        return this.containingClass().isIncluded() && this.env.shouldDocument(this.sym);
    }

    @Override
    public ThrowsTag[] throwsTags() {
        return this.comment().throwsTags();
    }

    @Override
    public ParamTag[] paramTags() {
        return this.comment().paramTags();
    }

    @Override
    public ParamTag[] typeParamTags() {
        return this.env.legacyDoclet ? new ParamTag[]{} : this.comment().typeParamTags();
    }

    @Override
    public ClassDoc[] thrownExceptions() {
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        for (Type type : this.sym.type.getThrownTypes()) {
            type = this.env.types.erasure(type);
            ClassDocImpl classDocImpl = this.env.getClassDoc((Symbol.ClassSymbol)type.tsym);
            if (classDocImpl == null) continue;
            listBuffer.append(classDocImpl);
        }
        return listBuffer.toArray(new ClassDocImpl[listBuffer.length()]);
    }

    @Override
    public com.sun.javadoc.Type[] thrownExceptionTypes() {
        return TypeMaker.getTypes(this.env, this.sym.type.getThrownTypes());
    }

    @Override
    public Parameter[] parameters() {
        List<Symbol.VarSymbol> list = this.sym.params();
        Parameter[] parameterArray = new Parameter[list.length()];
        int n = 0;
        for (Symbol.VarSymbol varSymbol : list) {
            parameterArray[n++] = new ParameterImpl(this.env, varSymbol);
        }
        return parameterArray;
    }

    @Override
    public com.sun.javadoc.Type receiverType() {
        Type type = this.sym.type.asMethodType().recvtype;
        return type != null ? TypeMaker.getType(this.env, type, false, true) : null;
    }

    @Override
    public TypeVariable[] typeParameters() {
        if (this.env.legacyDoclet) {
            return new TypeVariable[0];
        }
        com.sun.javadoc.Type[] typeArray = new TypeVariable[this.sym.type.getTypeArguments().length()];
        TypeMaker.getTypes(this.env, this.sym.type.getTypeArguments(), typeArray);
        return typeArray;
    }

    @Override
    public String signature() {
        return this.makeSignature(true);
    }

    @Override
    public String flatSignature() {
        return this.makeSignature(false);
    }

    private String makeSignature(boolean bl) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("(");
        List<Type> list = this.sym.type.getParameterTypes();
        while (list.nonEmpty()) {
            Type type = (Type)list.head;
            stringBuilder.append(TypeMaker.getTypeString(this.env, type, bl));
            list = list.tail;
            if (!list.nonEmpty()) continue;
            stringBuilder.append(", ");
        }
        if (this.isVarArgs()) {
            int n = stringBuilder.length();
            stringBuilder.replace(n - 2, n, "...");
        }
        stringBuilder.append(")");
        return stringBuilder.toString();
    }

    protected String typeParametersString() {
        return TypeMaker.typeParametersString(this.env, this.sym, true);
    }

    @Override
    CollationKey generateKey() {
        String string = this.name() + this.flatSignature() + this.typeParametersString();
        string = string.replace(',', ' ').replace('&', ' ');
        return this.env.doclocale.collator.getCollationKey(string);
    }

    @Override
    public SourcePosition position() {
        if (this.sym.enclClass().sourcefile == null) {
            return null;
        }
        return SourcePositionImpl.make(this.sym.enclClass().sourcefile, this.tree == null ? 0 : this.tree.pos, this.lineMap);
    }
}

