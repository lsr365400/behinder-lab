/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.code;

import com.sun.tools.javac.code.AnnoConstruct;
import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.code.Flags;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.SymbolMetadata;
import com.sun.tools.javac.code.TargetType;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javac.code.Types;
import com.sun.tools.javac.comp.Annotate;
import com.sun.tools.javac.comp.Attr;
import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.jvm.Code;
import com.sun.tools.javac.jvm.Pool;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.util.Assert;
import com.sun.tools.javac.util.Constants;
import com.sun.tools.javac.util.Filter;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Name;
import java.lang.annotation.Annotation;
import java.lang.annotation.Inherited;
import java.util.Set;
import java.util.concurrent.Callable;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ElementVisitor;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.NestingKind;
import javax.lang.model.element.PackageElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;
import javax.lang.model.element.VariableElement;
import javax.tools.JavaFileObject;

public abstract class Symbol
extends AnnoConstruct
implements Element {
    public int kind;
    public long flags_field;
    public Name name;
    public Type type;
    public Symbol owner;
    public Completer completer;
    public Type erasure_field;
    protected SymbolMetadata metadata;

    public long flags() {
        return this.flags_field;
    }

    public List<Attribute.Compound> getRawAttributes() {
        return this.metadata == null ? List.nil() : this.metadata.getDeclarationAttributes();
    }

    public List<Attribute.TypeCompound> getRawTypeAttributes() {
        return this.metadata == null ? List.nil() : this.metadata.getTypeAttributes();
    }

    public Attribute.Compound attribute(Symbol symbol) {
        for (Attribute.Compound compound : this.getRawAttributes()) {
            if (compound.type.tsym != symbol) continue;
            return compound;
        }
        return null;
    }

    public boolean annotationsPendingCompletion() {
        return this.metadata == null ? false : this.metadata.pendingCompletion();
    }

    public void appendAttributes(List<Attribute.Compound> list) {
        if (list.nonEmpty()) {
            this.initedMetadata().append(list);
        }
    }

    public void appendClassInitTypeAttributes(List<Attribute.TypeCompound> list) {
        if (list.nonEmpty()) {
            this.initedMetadata().appendClassInitTypeAttributes(list);
        }
    }

    public void appendInitTypeAttributes(List<Attribute.TypeCompound> list) {
        if (list.nonEmpty()) {
            this.initedMetadata().appendInitTypeAttributes(list);
        }
    }

    public void appendTypeAttributesWithCompletion(Annotate.AnnotateRepeatedContext<Attribute.TypeCompound> annotateRepeatedContext) {
        this.initedMetadata().appendTypeAttributesWithCompletion(annotateRepeatedContext);
    }

    public void appendUniqueTypeAttributes(List<Attribute.TypeCompound> list) {
        if (list.nonEmpty()) {
            this.initedMetadata().appendUniqueTypes(list);
        }
    }

    public List<Attribute.TypeCompound> getClassInitTypeAttributes() {
        return this.metadata == null ? List.nil() : this.metadata.getClassInitTypeAttributes();
    }

    public List<Attribute.TypeCompound> getInitTypeAttributes() {
        return this.metadata == null ? List.nil() : this.metadata.getInitTypeAttributes();
    }

    public List<Attribute.Compound> getDeclarationAttributes() {
        return this.metadata == null ? List.nil() : this.metadata.getDeclarationAttributes();
    }

    public boolean hasAnnotations() {
        return this.metadata != null && !this.metadata.isEmpty();
    }

    public boolean hasTypeAnnotations() {
        return this.metadata != null && !this.metadata.isTypesEmpty();
    }

    public void prependAttributes(List<Attribute.Compound> list) {
        if (list.nonEmpty()) {
            this.initedMetadata().prepend(list);
        }
    }

    public void resetAnnotations() {
        this.initedMetadata().reset();
    }

    public void setAttributes(Symbol symbol) {
        if (this.metadata != null || symbol.metadata != null) {
            this.initedMetadata().setAttributes(symbol.metadata);
        }
    }

    public void setDeclarationAttributes(List<Attribute.Compound> list) {
        if (this.metadata != null || list.nonEmpty()) {
            this.initedMetadata().setDeclarationAttributes(list);
        }
    }

    public void setDeclarationAttributesWithCompletion(Annotate.AnnotateRepeatedContext<Attribute.Compound> annotateRepeatedContext) {
        this.initedMetadata().setDeclarationAttributesWithCompletion(annotateRepeatedContext);
    }

    public void setTypeAttributes(List<Attribute.TypeCompound> list) {
        if (this.metadata != null || list.nonEmpty()) {
            if (this.metadata == null) {
                this.metadata = new SymbolMetadata(this);
            }
            this.metadata.setTypeAttributes(list);
        }
    }

    private SymbolMetadata initedMetadata() {
        if (this.metadata == null) {
            this.metadata = new SymbolMetadata(this);
        }
        return this.metadata;
    }

    public SymbolMetadata getMetadata() {
        return this.metadata;
    }

    public Symbol(int n, long l, Name name, Type type, Symbol symbol) {
        this.kind = n;
        this.flags_field = l;
        this.type = type;
        this.owner = symbol;
        this.completer = null;
        this.erasure_field = null;
        this.name = name;
    }

    public Symbol clone(Symbol symbol) {
        throw new AssertionError();
    }

    public <R, P> R accept(Visitor<R, P> visitor, P p) {
        return visitor.visitSymbol(this, p);
    }

    public String toString() {
        return this.name.toString();
    }

    public Symbol location() {
        if (this.owner.name == null || this.owner.name.isEmpty() && (this.owner.flags() & 0x100000L) == 0L && this.owner.kind != 1 && this.owner.kind != 2) {
            return null;
        }
        return this.owner;
    }

    public Symbol location(Type type, Types types) {
        Type type2;
        if (this.owner.name == null || this.owner.name.isEmpty()) {
            return this.location();
        }
        if (this.owner.type.hasTag(TypeTag.CLASS) && (type2 = types.asOuterSuper(type, this.owner)) != null) {
            return type2.tsym;
        }
        return this.owner;
    }

    public Symbol baseSymbol() {
        return this;
    }

    public Type erasure(Types types) {
        if (this.erasure_field == null) {
            this.erasure_field = types.erasure(this.type);
        }
        return this.erasure_field;
    }

    public Type externalType(Types types) {
        Type type = this.erasure(types);
        if (this.name == this.name.table.names.init && this.owner.hasOuterInstance()) {
            Type type2 = types.erasure(this.owner.type.getEnclosingType());
            return new Type.MethodType(type.getParameterTypes().prepend(type2), type.getReturnType(), type.getThrownTypes(), type.tsym);
        }
        return type;
    }

    public boolean isDeprecated() {
        return (this.flags_field & 0x20000L) != 0L;
    }

    public boolean isStatic() {
        return (this.flags() & 8L) != 0L || (this.owner.flags() & 0x200L) != 0L && this.kind != 16 && this.name != this.name.table.names._this;
    }

    public boolean isInterface() {
        return (this.flags() & 0x200L) != 0L;
    }

    public boolean isPrivate() {
        return (this.flags_field & 7L) == 2L;
    }

    public boolean isEnum() {
        return (this.flags() & 0x4000L) != 0L;
    }

    public boolean isLocal() {
        return (this.owner.kind & 0x14) != 0 || this.owner.kind == 2 && this.owner.isLocal();
    }

    public boolean isAnonymous() {
        return this.name.isEmpty();
    }

    public boolean isConstructor() {
        return this.name == this.name.table.names.init;
    }

    public Name getQualifiedName() {
        return this.name;
    }

    public Name flatName() {
        return this.getQualifiedName();
    }

    public Scope members() {
        return null;
    }

    public boolean isInner() {
        return this.kind == 2 && this.type.getEnclosingType().hasTag(TypeTag.CLASS);
    }

    public boolean hasOuterInstance() {
        return this.type.getEnclosingType().hasTag(TypeTag.CLASS) && (this.flags() & 0x400200L) == 0L;
    }

    public ClassSymbol enclClass() {
        Symbol symbol = this;
        while (!(symbol == null || (symbol.kind & 2) != 0 && symbol.type.hasTag(TypeTag.CLASS))) {
            symbol = symbol.owner;
        }
        return (ClassSymbol)symbol;
    }

    public ClassSymbol outermostClass() {
        Symbol symbol = this;
        Symbol symbol2 = null;
        while (symbol.kind != 1) {
            symbol2 = symbol;
            symbol = symbol.owner;
        }
        return (ClassSymbol)symbol2;
    }

    public PackageSymbol packge() {
        Symbol symbol = this;
        while (symbol.kind != 1) {
            symbol = symbol.owner;
        }
        return (PackageSymbol)symbol;
    }

    public boolean isSubClass(Symbol symbol, Types types) {
        throw new AssertionError((Object)("isSubClass " + this));
    }

    public boolean isMemberOf(TypeSymbol typeSymbol, Types types) {
        return this.owner == typeSymbol || typeSymbol.isSubClass(this.owner, types) && this.isInheritedIn(typeSymbol, types) && !this.hiddenIn((ClassSymbol)typeSymbol, types);
    }

    public boolean isEnclosedBy(ClassSymbol classSymbol) {
        Symbol symbol = this;
        while (symbol.kind != 1) {
            if (symbol == classSymbol) {
                return true;
            }
            symbol = symbol.owner;
        }
        return false;
    }

    private boolean hiddenIn(ClassSymbol classSymbol, Types types) {
        Symbol symbol = this.hiddenInInternal(classSymbol, types);
        Assert.check(symbol != null, "the result of hiddenInInternal() can't be null");
        return symbol != this;
    }

    private Symbol hiddenInInternal(ClassSymbol classSymbol, Types types) {
        if (classSymbol == this.owner) {
            return this;
        }
        Scope.Entry entry = classSymbol.members().lookup(this.name);
        while (entry.scope != null) {
            if (entry.sym.kind == this.kind && (this.kind != 16 || (entry.sym.flags() & 8L) != 0L && types.isSubSignature(entry.sym.type, this.type))) {
                return entry.sym;
            }
            entry = entry.next();
        }
        Symbol symbol = null;
        for (Type type : types.interfaces(classSymbol.type).prepend(types.supertype(classSymbol.type))) {
            if (type == null || !type.hasTag(TypeTag.CLASS)) continue;
            Symbol symbol2 = this.hiddenInInternal((ClassSymbol)type.tsym, types);
            if (symbol2 == this) {
                return this;
            }
            if (symbol2 == null) continue;
            symbol = symbol2;
        }
        return symbol;
    }

    public boolean isInheritedIn(Symbol symbol, Types types) {
        switch ((int)(this.flags_field & 7L)) {
            default: {
                return true;
            }
            case 2: {
                return this.owner == symbol;
            }
            case 4: {
                return (symbol.flags() & 0x200L) == 0L;
            }
            case 0: 
        }
        PackageSymbol packageSymbol = this.packge();
        Symbol symbol2 = symbol;
        while (symbol2 != null && symbol2 != this.owner) {
            while (symbol2.type.hasTag(TypeTag.TYPEVAR)) {
                symbol2 = symbol2.type.getUpperBound().tsym;
            }
            if (symbol2.type.isErroneous()) {
                return true;
            }
            if ((symbol2.flags() & 0x1000000L) == 0L && symbol2.packge() != packageSymbol) {
                return false;
            }
            symbol2 = types.supertype((Type)symbol2.type).tsym;
        }
        return (symbol.flags() & 0x200L) == 0L;
    }

    public Symbol asMemberOf(Type type, Types types) {
        throw new AssertionError();
    }

    public boolean overrides(Symbol symbol, TypeSymbol typeSymbol, Types types, boolean bl) {
        return false;
    }

    public void complete() throws CompletionFailure {
        if (this.completer != null) {
            Completer completer = this.completer;
            this.completer = null;
            completer.complete(this);
        }
    }

    public boolean exists() {
        return true;
    }

    @Override
    public Type asType() {
        return this.type;
    }

    @Override
    public Symbol getEnclosingElement() {
        return this.owner;
    }

    @Override
    public ElementKind getKind() {
        return ElementKind.OTHER;
    }

    @Override
    public Set<Modifier> getModifiers() {
        return Flags.asModifierSet(this.flags());
    }

    @Override
    public Name getSimpleName() {
        return this.name;
    }

    @Override
    public List<Attribute.Compound> getAnnotationMirrors() {
        return this.getRawAttributes();
    }

    public java.util.List<Symbol> getEnclosedElements() {
        return List.nil();
    }

    public List<TypeVariableSymbol> getTypeParameters() {
        ListBuffer<TypeVariableSymbol> listBuffer = new ListBuffer<TypeVariableSymbol>();
        for (Type type : this.type.getTypeArguments()) {
            Assert.check(type.tsym.getKind() == ElementKind.TYPE_PARAMETER);
            listBuffer.append((TypeVariableSymbol)type.tsym);
        }
        return listBuffer.toList();
    }

    public static class ClassSymbol
    extends TypeSymbol
    implements TypeElement {
        public Scope members_field = null;
        public Name fullname;
        public Name flatname;
        public JavaFileObject sourcefile;
        public JavaFileObject classfile;
        public List<ClassSymbol> trans_local;
        public Pool pool;

        public ClassSymbol(long l, Name name, Type type, Symbol symbol) {
            super(2, l, name, type, symbol);
            this.fullname = ClassSymbol.formFullName(name, symbol);
            this.flatname = ClassSymbol.formFlatName(name, symbol);
            this.sourcefile = null;
            this.classfile = null;
            this.pool = null;
        }

        public ClassSymbol(long l, Name name, Symbol symbol) {
            this(l, name, new Type.ClassType(Type.noType, null, null), symbol);
            this.type.tsym = this;
        }

        @Override
        public String toString() {
            return this.className();
        }

        @Override
        public long flags() {
            if (this.completer != null) {
                this.complete();
            }
            return this.flags_field;
        }

        @Override
        public Scope members() {
            if (this.completer != null) {
                this.complete();
            }
            return this.members_field;
        }

        @Override
        public List<Attribute.Compound> getRawAttributes() {
            if (this.completer != null) {
                this.complete();
            }
            return super.getRawAttributes();
        }

        @Override
        public List<Attribute.TypeCompound> getRawTypeAttributes() {
            if (this.completer != null) {
                this.complete();
            }
            return super.getRawTypeAttributes();
        }

        @Override
        public Type erasure(Types types) {
            if (this.erasure_field == null) {
                this.erasure_field = new Type.ClassType(types.erasure(this.type.getEnclosingType()), List.nil(), this);
            }
            return this.erasure_field;
        }

        public String className() {
            if (this.name.isEmpty()) {
                return Log.getLocalizedString("anonymous.class", this.flatname);
            }
            return this.fullname.toString();
        }

        @Override
        public Name getQualifiedName() {
            return this.fullname;
        }

        @Override
        public Name flatName() {
            return this.flatname;
        }

        @Override
        public boolean isSubClass(Symbol symbol, Types types) {
            if (this == symbol) {
                return true;
            }
            if ((symbol.flags() & 0x200L) != 0L) {
                Type type = this.type;
                while (type.hasTag(TypeTag.CLASS)) {
                    List<Type> list = types.interfaces(type);
                    while (list.nonEmpty()) {
                        if (((Type)list.head).tsym.isSubClass(symbol, types)) {
                            return true;
                        }
                        list = list.tail;
                    }
                    type = types.supertype(type);
                }
            } else {
                Type type = this.type;
                while (type.hasTag(TypeTag.CLASS)) {
                    if (type.tsym == symbol) {
                        return true;
                    }
                    type = types.supertype(type);
                }
            }
            return false;
        }

        @Override
        public void complete() throws CompletionFailure {
            try {
                super.complete();
            } catch (CompletionFailure completionFailure) {
                this.flags_field |= 9L;
                this.type = new Type.ErrorType(this, Type.noType);
                throw completionFailure;
            }
        }

        public List<Type> getInterfaces() {
            this.complete();
            if (this.type instanceof Type.ClassType) {
                Type.ClassType classType = (Type.ClassType)this.type;
                if (classType.interfaces_field == null) {
                    classType.interfaces_field = List.nil();
                }
                if (classType.all_interfaces_field != null) {
                    return Type.getModelTypes(classType.all_interfaces_field);
                }
                return classType.interfaces_field;
            }
            return List.nil();
        }

        @Override
        public Type getSuperclass() {
            this.complete();
            if (this.type instanceof Type.ClassType) {
                Type.ClassType classType = (Type.ClassType)this.type;
                if (classType.supertype_field == null) {
                    classType.supertype_field = Type.noType;
                }
                return classType.isInterface() ? Type.noType : classType.supertype_field.getModelType();
            }
            return Type.noType;
        }

        private ClassSymbol getSuperClassToSearchForAnnotations() {
            Type type = this.getSuperclass();
            if (!type.hasTag(TypeTag.CLASS) || type.isErroneous()) {
                return null;
            }
            return (ClassSymbol)type.tsym;
        }

        @Override
        protected <A extends Annotation> A[] getInheritedAnnotations(Class<A> clazz) {
            ClassSymbol classSymbol = this.getSuperClassToSearchForAnnotations();
            return classSymbol == null ? super.getInheritedAnnotations(clazz) : classSymbol.getAnnotationsByType(clazz);
        }

        @Override
        public ElementKind getKind() {
            long l = this.flags();
            if ((l & 0x2000L) != 0L) {
                return ElementKind.ANNOTATION_TYPE;
            }
            if ((l & 0x200L) != 0L) {
                return ElementKind.INTERFACE;
            }
            if ((l & 0x4000L) != 0L) {
                return ElementKind.ENUM;
            }
            return ElementKind.CLASS;
        }

        @Override
        public Set<Modifier> getModifiers() {
            long l = this.flags();
            return Flags.asModifierSet(l & 0xFFFFF7FFFFFFFFFFL);
        }

        @Override
        public NestingKind getNestingKind() {
            this.complete();
            if (this.owner.kind == 1) {
                return NestingKind.TOP_LEVEL;
            }
            if (this.name.isEmpty()) {
                return NestingKind.ANONYMOUS;
            }
            if (this.owner.kind == 16) {
                return NestingKind.LOCAL;
            }
            return NestingKind.MEMBER;
        }

        @Override
        protected <A extends Annotation> Attribute.Compound getAttribute(Class<A> clazz) {
            Attribute.Compound compound = super.getAttribute(clazz);
            boolean bl = clazz.isAnnotationPresent(Inherited.class);
            if (compound != null || !bl) {
                return compound;
            }
            ClassSymbol classSymbol = this.getSuperClassToSearchForAnnotations();
            return classSymbol == null ? null : classSymbol.getAttribute(clazz);
        }

        @Override
        public <R, P> R accept(ElementVisitor<R, P> elementVisitor, P p) {
            return elementVisitor.visitType(this, p);
        }

        @Override
        public <R, P> R accept(Visitor<R, P> visitor, P p) {
            return visitor.visitClassSymbol(this, p);
        }

        public void markAbstractIfNeeded(Types types) {
            if (types.enter.getEnv(this) != null && (this.flags() & 0x4000L) != 0L && types.supertype((Type)this.type).tsym == types.syms.enumSym && (this.flags() & 0x410L) == 0L && types.firstUnimplementedAbstract(this) != null) {
                this.flags_field |= 0x400L;
            }
        }
    }

    public static interface Completer {
        public void complete(Symbol var1) throws CompletionFailure;
    }

    public static class CompletionFailure
    extends RuntimeException {
        private static final long serialVersionUID = 0L;
        public Symbol sym;
        public JCDiagnostic diag;
        @Deprecated
        public String errmsg;

        public CompletionFailure(Symbol symbol, String string) {
            this.sym = symbol;
            this.errmsg = string;
        }

        public CompletionFailure(Symbol symbol, JCDiagnostic jCDiagnostic) {
            this.sym = symbol;
            this.diag = jCDiagnostic;
        }

        public JCDiagnostic getDiagnostic() {
            return this.diag;
        }

        @Override
        public String getMessage() {
            if (this.diag != null) {
                return this.diag.getMessage(null);
            }
            return this.errmsg;
        }

        public Object getDetailValue() {
            return this.diag != null ? this.diag : this.errmsg;
        }

        @Override
        public CompletionFailure initCause(Throwable throwable) {
            super.initCause(throwable);
            return this;
        }
    }

    public static class DelegatedSymbol<T extends Symbol>
    extends Symbol {
        protected T other;

        public DelegatedSymbol(T t2) {
            super(((Symbol)t2).kind, ((Symbol)t2).flags_field, ((Symbol)t2).name, ((Symbol)t2).type, ((Symbol)t2).owner);
            this.other = t2;
        }

        @Override
        public String toString() {
            return ((Symbol)this.other).toString();
        }

        @Override
        public Symbol location() {
            return ((Symbol)this.other).location();
        }

        @Override
        public Symbol location(Type type, Types types) {
            return ((Symbol)this.other).location(type, types);
        }

        @Override
        public Symbol baseSymbol() {
            return this.other;
        }

        @Override
        public Type erasure(Types types) {
            return ((Symbol)this.other).erasure(types);
        }

        @Override
        public Type externalType(Types types) {
            return ((Symbol)this.other).externalType(types);
        }

        @Override
        public boolean isLocal() {
            return ((Symbol)this.other).isLocal();
        }

        @Override
        public boolean isConstructor() {
            return ((Symbol)this.other).isConstructor();
        }

        @Override
        public Name getQualifiedName() {
            return ((Symbol)this.other).getQualifiedName();
        }

        @Override
        public Name flatName() {
            return ((Symbol)this.other).flatName();
        }

        @Override
        public Scope members() {
            return ((Symbol)this.other).members();
        }

        @Override
        public boolean isInner() {
            return ((Symbol)this.other).isInner();
        }

        @Override
        public boolean hasOuterInstance() {
            return ((Symbol)this.other).hasOuterInstance();
        }

        @Override
        public ClassSymbol enclClass() {
            return ((Symbol)this.other).enclClass();
        }

        @Override
        public ClassSymbol outermostClass() {
            return ((Symbol)this.other).outermostClass();
        }

        @Override
        public PackageSymbol packge() {
            return ((Symbol)this.other).packge();
        }

        @Override
        public boolean isSubClass(Symbol symbol, Types types) {
            return ((Symbol)this.other).isSubClass(symbol, types);
        }

        @Override
        public boolean isMemberOf(TypeSymbol typeSymbol, Types types) {
            return ((Symbol)this.other).isMemberOf(typeSymbol, types);
        }

        @Override
        public boolean isEnclosedBy(ClassSymbol classSymbol) {
            return ((Symbol)this.other).isEnclosedBy(classSymbol);
        }

        @Override
        public boolean isInheritedIn(Symbol symbol, Types types) {
            return ((Symbol)this.other).isInheritedIn(symbol, types);
        }

        @Override
        public Symbol asMemberOf(Type type, Types types) {
            return ((Symbol)this.other).asMemberOf(type, types);
        }

        @Override
        public void complete() throws CompletionFailure {
            ((Symbol)this.other).complete();
        }

        @Override
        public <R, P> R accept(ElementVisitor<R, P> elementVisitor, P p) {
            return this.other.accept(elementVisitor, p);
        }

        @Override
        public <R, P> R accept(Visitor<R, P> visitor, P p) {
            return visitor.visitSymbol((Symbol)this.other, p);
        }

        public T getUnderlyingSymbol() {
            return this.other;
        }
    }

    public static class DynamicMethodSymbol
    extends MethodSymbol {
        public Object[] staticArgs;
        public Symbol bsm;
        public int bsmKind;

        public DynamicMethodSymbol(Name name, Symbol symbol, int n, MethodSymbol methodSymbol, Type type, Object[] objectArray) {
            super(0L, name, type, symbol);
            this.bsm = methodSymbol;
            this.bsmKind = n;
            this.staticArgs = objectArray;
        }

        @Override
        public boolean isDynamic() {
            return true;
        }
    }

    public static class MethodSymbol
    extends Symbol
    implements ExecutableElement {
        public Code code = null;
        public List<VarSymbol> extraParams = List.nil();
        public List<VarSymbol> capturedLocals = List.nil();
        public List<VarSymbol> params = null;
        public List<Name> savedParameterNames;
        public Attribute defaultValue = null;
        public static final Filter<Symbol> implementation_filter = new Filter<Symbol>(){

            @Override
            public boolean accepts(Symbol symbol) {
                return symbol.kind == 16 && (symbol.flags() & 0x1000L) == 0L;
            }
        };

        public MethodSymbol(long l, Name name, Type type, Symbol symbol) {
            super(16, l, name, type, symbol);
            if (symbol.type.hasTag(TypeTag.TYPEVAR)) {
                Assert.error(symbol + "." + name);
            }
        }

        @Override
        public MethodSymbol clone(Symbol symbol) {
            MethodSymbol methodSymbol = new MethodSymbol(this.flags_field, this.name, this.type, symbol){

                @Override
                public Symbol baseSymbol() {
                    return this;
                }
            };
            methodSymbol.code = this.code;
            return methodSymbol;
        }

        @Override
        public Set<Modifier> getModifiers() {
            long l = this.flags();
            return Flags.asModifierSet((l & 0x80000000000L) != 0L ? l & 0xFFFFFFFFFFFFFBFFL : l);
        }

        @Override
        public String toString() {
            String string;
            if ((this.flags() & 0x100000L) != 0L) {
                return this.owner.name.toString();
            }
            String string2 = string = this.name == this.name.table.names.init ? this.owner.name.toString() : this.name.toString();
            if (this.type != null) {
                if (this.type.hasTag(TypeTag.FORALL)) {
                    string = "<" + ((Type.ForAll)this.type).getTypeArguments() + ">" + string;
                }
                string = string + "(" + this.type.argtypes((this.flags() & 0x400000000L) != 0L) + ")";
            }
            return string;
        }

        public boolean isDynamic() {
            return false;
        }

        public Symbol implemented(TypeSymbol typeSymbol, Types types) {
            Symbol symbol = null;
            List<Type> list = types.interfaces(typeSymbol.type);
            while (symbol == null && list.nonEmpty()) {
                TypeSymbol typeSymbol2 = ((Type)list.head).tsym;
                symbol = this.implementedIn(typeSymbol2, types);
                if (symbol == null) {
                    symbol = this.implemented(typeSymbol2, types);
                }
                list = list.tail;
            }
            return symbol;
        }

        public Symbol implementedIn(TypeSymbol typeSymbol, Types types) {
            Symbol symbol = null;
            Scope.Entry entry = typeSymbol.members().lookup(this.name);
            while (symbol == null && entry.scope != null) {
                if (this.overrides(entry.sym, (TypeSymbol)this.owner, types, true) && types.isSameType(this.type.getReturnType(), types.memberType(this.owner.type, entry.sym).getReturnType())) {
                    symbol = entry.sym;
                }
                entry = entry.next();
            }
            return symbol;
        }

        public boolean binaryOverrides(Symbol symbol, TypeSymbol typeSymbol, Types types) {
            if (this.isConstructor() || symbol.kind != 16) {
                return false;
            }
            if (this == symbol) {
                return true;
            }
            MethodSymbol methodSymbol = (MethodSymbol)symbol;
            if (methodSymbol.isOverridableIn((TypeSymbol)this.owner) && types.asSuper(this.owner.type, methodSymbol.owner) != null && types.isSameType(this.erasure(types), methodSymbol.erasure(types))) {
                return true;
            }
            return (this.flags() & 0x400L) == 0L && methodSymbol.isOverridableIn(typeSymbol) && this.isMemberOf(typeSymbol, types) && types.isSameType(this.erasure(types), methodSymbol.erasure(types));
        }

        public MethodSymbol binaryImplementation(ClassSymbol classSymbol, Types types) {
            TypeSymbol typeSymbol = classSymbol;
            while (typeSymbol != null) {
                Scope.Entry entry = ((Symbol)typeSymbol).members().lookup(this.name);
                while (entry.scope != null) {
                    if (entry.sym.kind == 16 && ((MethodSymbol)entry.sym).binaryOverrides(this, classSymbol, types)) {
                        return (MethodSymbol)entry.sym;
                    }
                    entry = entry.next();
                }
                typeSymbol = types.supertype((Type)typeSymbol.type).tsym;
            }
            return null;
        }

        @Override
        public boolean overrides(Symbol symbol, TypeSymbol typeSymbol, Types types, boolean bl) {
            Type type;
            Type type2;
            if (this.isConstructor() || symbol.kind != 16) {
                return false;
            }
            if (this == symbol) {
                return true;
            }
            MethodSymbol methodSymbol = (MethodSymbol)symbol;
            if (methodSymbol.isOverridableIn((TypeSymbol)this.owner) && types.asSuper(this.owner.type, methodSymbol.owner) != null && types.isSubSignature(type2 = types.memberType(this.owner.type, this), type = types.memberType(this.owner.type, methodSymbol))) {
                if (!bl) {
                    return true;
                }
                if (types.returnTypeSubstitutable(type2, type)) {
                    return true;
                }
            }
            if ((this.flags() & 0x400L) != 0L || (methodSymbol.flags() & 0x400L) == 0L && (methodSymbol.flags() & 0x80000000000L) == 0L || !methodSymbol.isOverridableIn(typeSymbol) || !this.isMemberOf(typeSymbol, types)) {
                return false;
            }
            type2 = types.memberType(typeSymbol.type, this);
            return types.isSubSignature(type2, type = types.memberType(typeSymbol.type, methodSymbol)) && (!bl || types.resultSubtype(type2, type, types.noWarnings));
        }

        private boolean isOverridableIn(TypeSymbol typeSymbol) {
            switch ((int)(this.flags_field & 7L)) {
                case 2: {
                    return false;
                }
                case 1: {
                    return !this.owner.isInterface() || (this.flags_field & 8L) == 0L;
                }
                case 4: {
                    return (typeSymbol.flags() & 0x200L) == 0L;
                }
                case 0: {
                    return this.packge() == typeSymbol.packge() && (typeSymbol.flags() & 0x200L) == 0L;
                }
            }
            return false;
        }

        @Override
        public boolean isInheritedIn(Symbol symbol, Types types) {
            switch ((int)(this.flags_field & 7L)) {
                case 1: {
                    return !this.owner.isInterface() || symbol == this.owner || (this.flags_field & 8L) == 0L;
                }
            }
            return super.isInheritedIn(symbol, types);
        }

        public MethodSymbol implementation(TypeSymbol typeSymbol, Types types, boolean bl) {
            return this.implementation(typeSymbol, types, bl, implementation_filter);
        }

        public MethodSymbol implementation(TypeSymbol typeSymbol, Types types, boolean bl, Filter<Symbol> filter) {
            MethodSymbol methodSymbol = types.implementation(this, typeSymbol, bl, filter);
            if (methodSymbol != null) {
                return methodSymbol;
            }
            if (types.isDerivedRaw(typeSymbol.type) && !typeSymbol.isInterface()) {
                return this.implementation(types.supertype((Type)typeSymbol.type).tsym, types, bl);
            }
            return null;
        }

        public List<VarSymbol> params() {
            this.owner.complete();
            if (this.params == null) {
                List<Name> list = this.savedParameterNames;
                this.savedParameterNames = null;
                if (list == null || list.size() != this.type.getParameterTypes().size()) {
                    list = List.nil();
                }
                ListBuffer<VarSymbol> listBuffer = new ListBuffer<VarSymbol>();
                List<Name> list2 = list;
                int n = 0;
                for (Type type : this.type.getParameterTypes()) {
                    Name name;
                    if (list2.isEmpty()) {
                        name = this.createArgName(n, list);
                    } else {
                        name = (Name)list2.head;
                        list2 = list2.tail;
                        if (name.isEmpty()) {
                            name = this.createArgName(n, list);
                        }
                    }
                    listBuffer.append(new VarSymbol(0x200000000L, name, type, this));
                    ++n;
                }
                this.params = listBuffer.toList();
            }
            return this.params;
        }

        private Name createArgName(int n, List<Name> list) {
            String string = "arg";
            Name name;
            while (list.contains(name = this.name.table.fromString(string + n))) {
                string = string + "$";
            }
            return name;
        }

        @Override
        public Symbol asMemberOf(Type type, Types types) {
            return new MethodSymbol(this.flags_field, this.name, types.memberType(type, this), this.owner);
        }

        @Override
        public ElementKind getKind() {
            if (this.name == this.name.table.names.init) {
                return ElementKind.CONSTRUCTOR;
            }
            if (this.name == this.name.table.names.clinit) {
                return ElementKind.STATIC_INIT;
            }
            if ((this.flags() & 0x100000L) != 0L) {
                return this.isStatic() ? ElementKind.STATIC_INIT : ElementKind.INSTANCE_INIT;
            }
            return ElementKind.METHOD;
        }

        public boolean isStaticOrInstanceInit() {
            return this.getKind() == ElementKind.STATIC_INIT || this.getKind() == ElementKind.INSTANCE_INIT;
        }

        @Override
        public Attribute getDefaultValue() {
            return this.defaultValue;
        }

        public List<VarSymbol> getParameters() {
            return this.params();
        }

        @Override
        public boolean isVarArgs() {
            return (this.flags() & 0x400000000L) != 0L;
        }

        @Override
        public boolean isDefault() {
            return (this.flags() & 0x80000000000L) != 0L;
        }

        @Override
        public <R, P> R accept(ElementVisitor<R, P> elementVisitor, P p) {
            return elementVisitor.visitExecutable(this, p);
        }

        @Override
        public <R, P> R accept(Visitor<R, P> visitor, P p) {
            return visitor.visitMethodSymbol(this, p);
        }

        @Override
        public Type getReceiverType() {
            return ((Type)this.asType()).getReceiverType();
        }

        @Override
        public Type getReturnType() {
            return ((Type)this.asType()).getReturnType();
        }

        public List<Type> getThrownTypes() {
            return ((Type)this.asType()).getThrownTypes();
        }
    }

    public static class OperatorSymbol
    extends MethodSymbol {
        public int opcode;

        public OperatorSymbol(Name name, Type type, int n, Symbol symbol) {
            super(9L, name, type, symbol);
            this.opcode = n;
        }

        @Override
        public <R, P> R accept(Visitor<R, P> visitor, P p) {
            return visitor.visitOperatorSymbol(this, p);
        }
    }

    public static class PackageSymbol
    extends TypeSymbol
    implements PackageElement {
        public Scope members_field = null;
        public Name fullname;
        public ClassSymbol package_info;

        public PackageSymbol(Name name, Type type, Symbol symbol) {
            super(1, 0L, name, type, symbol);
            this.fullname = PackageSymbol.formFullName(name, symbol);
        }

        public PackageSymbol(Name name, Symbol symbol) {
            this(name, null, symbol);
            this.type = new Type.PackageType(this);
        }

        @Override
        public String toString() {
            return this.fullname.toString();
        }

        @Override
        public Name getQualifiedName() {
            return this.fullname;
        }

        @Override
        public boolean isUnnamed() {
            return this.name.isEmpty() && this.owner != null;
        }

        @Override
        public Scope members() {
            if (this.completer != null) {
                this.complete();
            }
            return this.members_field;
        }

        @Override
        public long flags() {
            if (this.completer != null) {
                this.complete();
            }
            return this.flags_field;
        }

        @Override
        public List<Attribute.Compound> getRawAttributes() {
            if (this.completer != null) {
                this.complete();
            }
            if (this.package_info != null && this.package_info.completer != null) {
                this.package_info.complete();
                this.mergeAttributes();
            }
            return super.getRawAttributes();
        }

        private void mergeAttributes() {
            if (this.metadata == null && this.package_info.metadata != null) {
                this.metadata = new SymbolMetadata(this);
                this.metadata.setAttributes(this.package_info.metadata);
            }
        }

        @Override
        public boolean exists() {
            return (this.flags_field & 0x800000L) != 0L;
        }

        @Override
        public ElementKind getKind() {
            return ElementKind.PACKAGE;
        }

        @Override
        public Symbol getEnclosingElement() {
            return null;
        }

        @Override
        public <R, P> R accept(ElementVisitor<R, P> elementVisitor, P p) {
            return elementVisitor.visitPackage(this, p);
        }

        @Override
        public <R, P> R accept(Visitor<R, P> visitor, P p) {
            return visitor.visitPackageSymbol(this, p);
        }
    }

    public static abstract class TypeSymbol
    extends Symbol {
        public TypeSymbol(int n, long l, Name name, Type type, Symbol symbol) {
            super(n, l, name, type, symbol);
        }

        public static Name formFullName(Name name, Symbol symbol) {
            if (symbol == null) {
                return name;
            }
            if (symbol.kind != 63 && ((symbol.kind & 0x14) != 0 || symbol.kind == 2 && symbol.type.hasTag(TypeTag.TYPEVAR))) {
                return name;
            }
            Name name2 = symbol.getQualifiedName();
            if (name2 == null || name2 == name2.table.names.empty) {
                return name;
            }
            return name2.append('.', name);
        }

        public static Name formFlatName(Name name, Symbol symbol) {
            if (symbol == null || (symbol.kind & 0x14) != 0 || symbol.kind == 2 && symbol.type.hasTag(TypeTag.TYPEVAR)) {
                return name;
            }
            char c = symbol.kind == 2 ? (char)'$' : '.';
            Name name2 = symbol.flatName();
            if (name2 == null || name2 == name2.table.names.empty) {
                return name;
            }
            return name2.append(c, name);
        }

        public final boolean precedes(TypeSymbol typeSymbol, Types types) {
            if (this == typeSymbol) {
                return false;
            }
            if (this.type.hasTag(typeSymbol.type.getTag())) {
                if (this.type.hasTag(TypeTag.CLASS)) {
                    return types.rank(typeSymbol.type) < types.rank(this.type) || types.rank(typeSymbol.type) == types.rank(this.type) && typeSymbol.getQualifiedName().compareTo(this.getQualifiedName()) < 0;
                }
                if (this.type.hasTag(TypeTag.TYPEVAR)) {
                    return types.isSubtype(this.type, typeSymbol.type);
                }
            }
            return this.type.hasTag(TypeTag.TYPEVAR);
        }

        @Override
        public java.util.List<Symbol> getEnclosedElements() {
            List<Symbol> list = List.nil();
            if (this.kind == 2 && this.type.hasTag(TypeTag.TYPEVAR)) {
                return list;
            }
            Scope.Entry entry = this.members().elems;
            while (entry != null) {
                if (entry.sym != null && (entry.sym.flags() & 0x1000L) == 0L && entry.sym.owner == this) {
                    list = list.prepend(entry.sym);
                }
                entry = entry.sibling;
            }
            return list;
        }

        @Override
        public <R, P> R accept(Visitor<R, P> visitor, P p) {
            return visitor.visitTypeSymbol(this, p);
        }
    }

    public static class TypeVariableSymbol
    extends TypeSymbol
    implements TypeParameterElement {
        public TypeVariableSymbol(long l, Name name, Type type, Symbol symbol) {
            super(2, l, name, type, symbol);
        }

        @Override
        public ElementKind getKind() {
            return ElementKind.TYPE_PARAMETER;
        }

        @Override
        public Symbol getGenericElement() {
            return this.owner;
        }

        public List<Type> getBounds() {
            Type.TypeVar typeVar = (Type.TypeVar)this.type;
            Type type = typeVar.getUpperBound();
            if (!type.isCompound()) {
                return List.of(type);
            }
            Type.ClassType classType = (Type.ClassType)type;
            if (!classType.tsym.erasure_field.isInterface()) {
                return classType.interfaces_field.prepend(classType.supertype_field);
            }
            return classType.interfaces_field;
        }

        @Override
        public List<Attribute.Compound> getAnnotationMirrors() {
            List<Attribute.TypeCompound> list = this.owner.getRawTypeAttributes();
            int n = this.owner.getTypeParameters().indexOf(this);
            List<Attribute.TypeCompound> list2 = List.nil();
            for (Attribute.TypeCompound typeCompound : list) {
                if (!this.isCurrentSymbolsAnnotation(typeCompound, n)) continue;
                list2 = list2.prepend(typeCompound);
            }
            return list2.reverse();
        }

        @Override
        public <A extends Annotation> Attribute.Compound getAttribute(Class<A> clazz) {
            String string = clazz.getName();
            List<Attribute.TypeCompound> list = this.owner.getRawTypeAttributes();
            int n = this.owner.getTypeParameters().indexOf(this);
            for (Attribute.TypeCompound typeCompound : list) {
                if (!this.isCurrentSymbolsAnnotation(typeCompound, n) || !string.contentEquals(typeCompound.type.tsym.flatName())) continue;
                return typeCompound;
            }
            return null;
        }

        boolean isCurrentSymbolsAnnotation(Attribute.TypeCompound typeCompound, int n) {
            return (typeCompound.position.type == TargetType.CLASS_TYPE_PARAMETER || typeCompound.position.type == TargetType.METHOD_TYPE_PARAMETER) && typeCompound.position.parameter_index == n;
        }

        @Override
        public <R, P> R accept(ElementVisitor<R, P> elementVisitor, P p) {
            return elementVisitor.visitTypeParameter(this, p);
        }
    }

    public static class VarSymbol
    extends Symbol
    implements VariableElement {
        public int pos = -1;
        public int adr = -1;
        private Object data;

        public VarSymbol(long l, Name name, Type type, Symbol symbol) {
            super(4, l, name, type, symbol);
        }

        @Override
        public VarSymbol clone(Symbol symbol) {
            VarSymbol varSymbol = new VarSymbol(this.flags_field, this.name, this.type, symbol){

                @Override
                public Symbol baseSymbol() {
                    return this;
                }
            };
            varSymbol.pos = this.pos;
            varSymbol.adr = this.adr;
            varSymbol.data = this.data;
            return varSymbol;
        }

        @Override
        public String toString() {
            return this.name.toString();
        }

        @Override
        public Symbol asMemberOf(Type type, Types types) {
            return new VarSymbol(this.flags_field, this.name, types.memberType(type, this), this.owner);
        }

        @Override
        public ElementKind getKind() {
            long l = this.flags();
            if ((l & 0x200000000L) != 0L) {
                if (this.isExceptionParameter()) {
                    return ElementKind.EXCEPTION_PARAMETER;
                }
                return ElementKind.PARAMETER;
            }
            if ((l & 0x4000L) != 0L) {
                return ElementKind.ENUM_CONSTANT;
            }
            if (this.owner.kind == 2 || this.owner.kind == 63) {
                return ElementKind.FIELD;
            }
            if (this.isResourceVariable()) {
                return ElementKind.RESOURCE_VARIABLE;
            }
            return ElementKind.LOCAL_VARIABLE;
        }

        @Override
        public <R, P> R accept(ElementVisitor<R, P> elementVisitor, P p) {
            return elementVisitor.visitVariable(this, p);
        }

        @Override
        public Object getConstantValue() {
            return Constants.decode(this.getConstValue(), this.type);
        }

        public void setLazyConstValue(final Env<AttrContext> env, final Attr attr, final JCTree.JCVariableDecl jCVariableDecl) {
            this.setData(new Callable<Object>(){

                @Override
                public Object call() {
                    return attr.attribLazyConstantValue(env, jCVariableDecl, type);
                }
            });
        }

        public boolean isExceptionParameter() {
            return this.data == ElementKind.EXCEPTION_PARAMETER;
        }

        public boolean isResourceVariable() {
            return this.data == ElementKind.RESOURCE_VARIABLE;
        }

        public Object getConstValue() {
            if (this.data == ElementKind.EXCEPTION_PARAMETER || this.data == ElementKind.RESOURCE_VARIABLE) {
                return null;
            }
            if (this.data instanceof Callable) {
                Callable callable = (Callable)this.data;
                this.data = null;
                try {
                    this.data = callable.call();
                } catch (Exception exception) {
                    throw new AssertionError((Object)exception);
                }
            }
            return this.data;
        }

        public void setData(Object object) {
            Assert.check(!(object instanceof Env), this);
            this.data = object;
        }

        @Override
        public <R, P> R accept(Visitor<R, P> visitor, P p) {
            return visitor.visitVarSymbol(this, p);
        }
    }

    public static interface Visitor<R, P> {
        public R visitClassSymbol(ClassSymbol var1, P var2);

        public R visitMethodSymbol(MethodSymbol var1, P var2);

        public R visitPackageSymbol(PackageSymbol var1, P var2);

        public R visitOperatorSymbol(OperatorSymbol var1, P var2);

        public R visitVarSymbol(VarSymbol var1, P var2);

        public R visitTypeSymbol(TypeSymbol var1, P var2);

        public R visitSymbol(Symbol var1, P var2);
    }
}

