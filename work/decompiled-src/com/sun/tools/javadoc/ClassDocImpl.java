/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.AnnotatedType;
import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ConstructorDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.javadoc.ParamTag;
import com.sun.javadoc.ParameterizedType;
import com.sun.javadoc.SourcePosition;
import com.sun.javadoc.TypeVariable;
import com.sun.javadoc.WildcardType;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeInfo;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javac.util.Names;
import com.sun.tools.javadoc.ConstructorDocImpl;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.FieldDocImpl;
import com.sun.tools.javadoc.JavadocTool;
import com.sun.tools.javadoc.MethodDocImpl;
import com.sun.tools.javadoc.PackageDocImpl;
import com.sun.tools.javadoc.ProgramElementDocImpl;
import com.sun.tools.javadoc.SerializedForm;
import com.sun.tools.javadoc.SourcePositionImpl;
import com.sun.tools.javadoc.TypeMaker;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.HashSet;
import java.util.Set;
import javax.tools.FileObject;
import javax.tools.JavaFileManager;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;

public class ClassDocImpl
extends ProgramElementDocImpl
implements ClassDoc {
    public final Type.ClassType type;
    protected final Symbol.ClassSymbol tsym;
    boolean isIncluded = false;
    private SerializedForm serializedForm;
    private String name;
    private String qualifiedName;
    private String simpleTypeName;

    public ClassDocImpl(DocEnv docEnv, Symbol.ClassSymbol classSymbol) {
        this(docEnv, classSymbol, null);
    }

    public ClassDocImpl(DocEnv docEnv, Symbol.ClassSymbol classSymbol, TreePath treePath) {
        super(docEnv, classSymbol, treePath);
        this.type = (Type.ClassType)classSymbol.type;
        this.tsym = classSymbol;
    }

    @Override
    public com.sun.javadoc.Type getElementType() {
        return null;
    }

    @Override
    protected long getFlags() {
        return ClassDocImpl.getFlags(this.tsym);
    }

    static long getFlags(Symbol.ClassSymbol classSymbol) {
        try {
            return classSymbol.flags();
        } catch (Symbol.CompletionFailure completionFailure) {
            return ClassDocImpl.getFlags(classSymbol);
        }
    }

    static boolean isAnnotationType(Symbol.ClassSymbol classSymbol) {
        return (ClassDocImpl.getFlags(classSymbol) & 0x2000L) != 0L;
    }

    @Override
    protected Symbol.ClassSymbol getContainingClass() {
        return this.tsym.owner.enclClass();
    }

    @Override
    public boolean isClass() {
        return !Modifier.isInterface(this.getModifiers());
    }

    @Override
    public boolean isOrdinaryClass() {
        if (this.isEnum() || this.isInterface() || this.isAnnotationType()) {
            return false;
        }
        Type type = this.type;
        while (type.hasTag(TypeTag.CLASS)) {
            if (type.tsym == this.env.syms.errorType.tsym || type.tsym == this.env.syms.exceptionType.tsym) {
                return false;
            }
            type = this.env.types.supertype(type);
        }
        return true;
    }

    @Override
    public boolean isEnum() {
        return (this.getFlags() & 0x4000L) != 0L && !this.env.legacyDoclet;
    }

    @Override
    public boolean isInterface() {
        return Modifier.isInterface(this.getModifiers());
    }

    @Override
    public boolean isException() {
        if (this.isEnum() || this.isInterface() || this.isAnnotationType()) {
            return false;
        }
        Type type = this.type;
        while (type.hasTag(TypeTag.CLASS)) {
            if (type.tsym == this.env.syms.exceptionType.tsym) {
                return true;
            }
            type = this.env.types.supertype(type);
        }
        return false;
    }

    @Override
    public boolean isError() {
        if (this.isEnum() || this.isInterface() || this.isAnnotationType()) {
            return false;
        }
        Type type = this.type;
        while (type.hasTag(TypeTag.CLASS)) {
            if (type.tsym == this.env.syms.errorType.tsym) {
                return true;
            }
            type = this.env.types.supertype(type);
        }
        return false;
    }

    public boolean isThrowable() {
        if (this.isEnum() || this.isInterface() || this.isAnnotationType()) {
            return false;
        }
        Type type = this.type;
        while (type.hasTag(TypeTag.CLASS)) {
            if (type.tsym == this.env.syms.throwableType.tsym) {
                return true;
            }
            type = this.env.types.supertype(type);
        }
        return false;
    }

    @Override
    public boolean isAbstract() {
        return Modifier.isAbstract(this.getModifiers());
    }

    public boolean isSynthetic() {
        return (this.getFlags() & 0x1000L) != 0L;
    }

    @Override
    public boolean isIncluded() {
        if (this.isIncluded) {
            return true;
        }
        if (this.env.shouldDocument(this.tsym)) {
            if (this.containingPackage().isIncluded()) {
                this.isIncluded = true;
                return true;
            }
            ClassDoc classDoc = this.containingClass();
            if (classDoc != null && classDoc.isIncluded()) {
                this.isIncluded = true;
                return true;
            }
        }
        return false;
    }

    @Override
    public PackageDoc containingPackage() {
        PackageDocImpl packageDocImpl = this.env.getPackageDoc(this.tsym.packge());
        if (!packageDocImpl.setDocPath) {
            FileObject fileObject;
            Object object;
            try {
                object = this.env.fileManager.hasLocation(StandardLocation.SOURCE_PATH) ? StandardLocation.SOURCE_PATH : StandardLocation.CLASS_PATH;
                fileObject = this.env.fileManager.getFileForInput((JavaFileManager.Location)object, packageDocImpl.qualifiedName(), "package.html");
            } catch (IOException iOException) {
                fileObject = null;
            }
            if (fileObject == null) {
                File file;
                File file2;
                File file3;
                URI uRI;
                object = this.position();
                if (this.env.fileManager instanceof StandardJavaFileManager && object instanceof SourcePositionImpl && "file".equals((uRI = ((SourcePositionImpl)object).filename.toUri()).getScheme()) && (file3 = (file2 = new File(uRI)).getParentFile()) != null && (file = new File(file3, "package.html")).exists()) {
                    StandardJavaFileManager standardJavaFileManager = (StandardJavaFileManager)this.env.fileManager;
                    fileObject = standardJavaFileManager.getJavaFileObjects(file).iterator().next();
                }
            }
            packageDocImpl.setDocPath(fileObject);
        }
        return packageDocImpl;
    }

    @Override
    public String name() {
        if (this.name == null) {
            this.name = ClassDocImpl.getClassName(this.tsym, false);
        }
        return this.name;
    }

    @Override
    public String qualifiedName() {
        if (this.qualifiedName == null) {
            this.qualifiedName = ClassDocImpl.getClassName(this.tsym, true);
        }
        return this.qualifiedName;
    }

    @Override
    public String typeName() {
        return this.name();
    }

    @Override
    public String qualifiedTypeName() {
        return this.qualifiedName();
    }

    @Override
    public String simpleTypeName() {
        if (this.simpleTypeName == null) {
            this.simpleTypeName = this.tsym.name.toString();
        }
        return this.simpleTypeName;
    }

    @Override
    public String toString() {
        return ClassDocImpl.classToString(this.env, this.tsym, true);
    }

    static String getClassName(Symbol.ClassSymbol classSymbol, boolean bl) {
        if (bl) {
            return classSymbol.getQualifiedName().toString();
        }
        String string = "";
        while (classSymbol != null) {
            string = classSymbol.name + (string.equals("") ? "" : ".") + string;
            classSymbol = classSymbol.owner.enclClass();
        }
        return string;
    }

    static String classToString(DocEnv docEnv, Symbol.ClassSymbol classSymbol, boolean bl) {
        StringBuilder stringBuilder = new StringBuilder();
        if (!classSymbol.isInner()) {
            stringBuilder.append(ClassDocImpl.getClassName(classSymbol, bl));
        } else {
            Symbol.ClassSymbol classSymbol2 = classSymbol.owner.enclClass();
            stringBuilder.append(ClassDocImpl.classToString(docEnv, classSymbol2, bl)).append('.').append(classSymbol.name);
        }
        stringBuilder.append(TypeMaker.typeParametersString(docEnv, classSymbol, bl));
        return stringBuilder.toString();
    }

    static boolean isGeneric(Symbol.ClassSymbol classSymbol) {
        return classSymbol.type.allparams().nonEmpty();
    }

    @Override
    public TypeVariable[] typeParameters() {
        if (this.env.legacyDoclet) {
            return new TypeVariable[0];
        }
        com.sun.javadoc.Type[] typeArray = new TypeVariable[((List)this.type.getTypeArguments()).length()];
        TypeMaker.getTypes(this.env, (List<Type>)this.type.getTypeArguments(), typeArray);
        return typeArray;
    }

    @Override
    public ParamTag[] typeParamTags() {
        return this.env.legacyDoclet ? new ParamTag[]{} : this.comment().typeParamTags();
    }

    @Override
    public String modifiers() {
        return Modifier.toString(this.modifierSpecifier());
    }

    @Override
    public int modifierSpecifier() {
        int n = this.getModifiers();
        return this.isInterface() || this.isAnnotationType() ? n & 0xFFFFFBFF : n;
    }

    @Override
    public ClassDoc superclass() {
        if (this.isInterface() || this.isAnnotationType()) {
            return null;
        }
        if (this.tsym == this.env.syms.objectType.tsym) {
            return null;
        }
        Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)this.env.types.supertype((Type)this.type).tsym;
        if (classSymbol == null || classSymbol == this.tsym) {
            classSymbol = (Symbol.ClassSymbol)this.env.syms.objectType.tsym;
        }
        return this.env.getClassDoc(classSymbol);
    }

    @Override
    public com.sun.javadoc.Type superclassType() {
        if (this.isInterface() || this.isAnnotationType() || this.tsym == this.env.syms.objectType.tsym) {
            return null;
        }
        Type type = this.env.types.supertype(this.type);
        return TypeMaker.getType(this.env, type.hasTag(TypeTag.NONE) ? this.env.syms.objectType : type);
    }

    @Override
    public boolean subclassOf(ClassDoc classDoc) {
        return this.tsym.isSubClass(((ClassDocImpl)classDoc).tsym, this.env.types);
    }

    @Override
    public ClassDoc[] interfaces() {
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        for (Type type : this.env.types.interfaces(this.type)) {
            listBuffer.append(this.env.getClassDoc((Symbol.ClassSymbol)type.tsym));
        }
        return listBuffer.toArray(new ClassDocImpl[listBuffer.length()]);
    }

    @Override
    public com.sun.javadoc.Type[] interfaceTypes() {
        return TypeMaker.getTypes(this.env, this.env.types.interfaces(this.type));
    }

    @Override
    public FieldDoc[] fields(boolean bl) {
        return this.fields(bl, false);
    }

    @Override
    public FieldDoc[] fields() {
        return this.fields(true, false);
    }

    @Override
    public FieldDoc[] enumConstants() {
        return this.fields(false, true);
    }

    private FieldDoc[] fields(boolean bl, boolean bl2) {
        List<FieldDocImpl> list = List.nil();
        Scope.Entry entry = this.tsym.members().elems;
        while (entry != null) {
            if (entry.sym != null && entry.sym.kind == 4) {
                boolean bl3;
                Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)entry.sym;
                boolean bl4 = bl3 = (varSymbol.flags() & 0x4000L) != 0L && !this.env.legacyDoclet;
                if (bl3 == bl2 && (!bl || this.env.shouldDocument(varSymbol))) {
                    list = list.prepend(this.env.getFieldDoc(varSymbol));
                }
            }
            entry = entry.sibling;
        }
        return list.toArray(new FieldDocImpl[list.length()]);
    }

    @Override
    public MethodDoc[] methods(boolean bl) {
        Names names = this.tsym.name.table.names;
        List<MethodDocImpl> list = List.nil();
        Scope.Entry entry = this.tsym.members().elems;
        while (entry != null) {
            if (entry.sym != null && entry.sym.kind == 16 && entry.sym.name != names.init && entry.sym.name != names.clinit) {
                Symbol.MethodSymbol methodSymbol = (Symbol.MethodSymbol)entry.sym;
                if (!bl || this.env.shouldDocument(methodSymbol)) {
                    list = list.prepend(this.env.getMethodDoc(methodSymbol));
                }
            }
            entry = entry.sibling;
        }
        return list.toArray(new MethodDocImpl[list.length()]);
    }

    @Override
    public MethodDoc[] methods() {
        return this.methods(true);
    }

    @Override
    public ConstructorDoc[] constructors(boolean bl) {
        Names names = this.tsym.name.table.names;
        List<ConstructorDocImpl> list = List.nil();
        Scope.Entry entry = this.tsym.members().elems;
        while (entry != null) {
            if (entry.sym != null && entry.sym.kind == 16 && entry.sym.name == names.init) {
                Symbol.MethodSymbol methodSymbol = (Symbol.MethodSymbol)entry.sym;
                if (!bl || this.env.shouldDocument(methodSymbol)) {
                    list = list.prepend(this.env.getConstructorDoc(methodSymbol));
                }
            }
            entry = entry.sibling;
        }
        return list.toArray(new ConstructorDocImpl[list.length()]);
    }

    @Override
    public ConstructorDoc[] constructors() {
        return this.constructors(true);
    }

    void addAllClasses(ListBuffer<ClassDocImpl> listBuffer, boolean bl) {
        try {
            if (this.isSynthetic()) {
                return;
            }
            if (!JavadocTool.isValidClassName(this.tsym.name.toString())) {
                return;
            }
            if (bl && !this.env.shouldDocument(this.tsym)) {
                return;
            }
            if (listBuffer.contains(this)) {
                return;
            }
            listBuffer.append(this);
            List<ClassDocImpl> list = List.nil();
            Scope.Entry entry = this.tsym.members().elems;
            while (entry != null) {
                Symbol.ClassSymbol classSymbol;
                ClassDocImpl classDocImpl;
                if (entry.sym != null && entry.sym.kind == 2 && !(classDocImpl = this.env.getClassDoc(classSymbol = (Symbol.ClassSymbol)entry.sym)).isSynthetic() && classDocImpl != null) {
                    list = list.prepend(classDocImpl);
                }
                entry = entry.sibling;
            }
            while (list.nonEmpty()) {
                ((ClassDocImpl)list.head).addAllClasses(listBuffer, bl);
                list = list.tail;
            }
        } catch (Symbol.CompletionFailure completionFailure) {
            // empty catch block
        }
    }

    @Override
    public ClassDoc[] innerClasses(boolean bl) {
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        Scope.Entry entry = this.tsym.members().elems;
        while (entry != null) {
            if (entry.sym != null && entry.sym.kind == 2) {
                Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)entry.sym;
                if ((classSymbol.flags_field & 0x1000L) == 0L && (!bl || this.env.isVisible(classSymbol))) {
                    listBuffer.prepend(this.env.getClassDoc(classSymbol));
                }
            }
            entry = entry.sibling;
        }
        return listBuffer.toArray(new ClassDocImpl[listBuffer.length()]);
    }

    @Override
    public ClassDoc[] innerClasses() {
        return this.innerClasses(true);
    }

    @Override
    public ClassDoc findClass(String string) {
        ClassDoc classDoc = this.searchClass(string);
        if (classDoc == null) {
            ClassDocImpl classDocImpl;
            for (classDocImpl = (ClassDocImpl)this.containingClass(); classDocImpl != null && classDocImpl.containingClass() != null; classDocImpl = (ClassDocImpl)classDocImpl.containingClass()) {
            }
            classDoc = classDocImpl == null ? null : classDocImpl.searchClass(string);
        }
        return classDoc;
    }

    private ClassDoc searchClass(String string) {
        Names names = this.tsym.name.table.names;
        ClassDoc classDoc = this.env.lookupClass(string);
        if (classDoc != null) {
            return classDoc;
        }
        for (ClassDoc classDoc2 : this.innerClasses()) {
            if (classDoc2.name().equals(string) || classDoc2.name().endsWith("." + string)) {
                return classDoc2;
            }
            ClassDoc classDoc3 = ((ClassDocImpl)classDoc2).searchClass(string);
            if (classDoc3 == null) continue;
            return classDoc3;
        }
        classDoc = this.containingPackage().findClass(string);
        if (classDoc != null) {
            return classDoc;
        }
        if (this.tsym.completer != null) {
            this.tsym.complete();
        }
        if (this.tsym.sourcefile != null) {
            ClassDoc classDoc2;
            Env<AttrContext> env = this.env.enter.getEnv(this.tsym);
            if (env == null) {
                return null;
            }
            Scope.ImportScope importScope = env.toplevel.namedImportScope;
            Scope.Entry entry = importScope.lookup(names.fromString(string));
            while (entry.scope != null) {
                if (entry.sym.kind == 2) {
                    classDoc2 = this.env.getClassDoc((Symbol.ClassSymbol)entry.sym);
                    return classDoc2;
                }
                entry = entry.next();
            }
            importScope = env.toplevel.starImportScope;
            entry = importScope.lookup(names.fromString(string));
            while (entry.scope != null) {
                if (entry.sym.kind == 2) {
                    classDoc2 = this.env.getClassDoc((Symbol.ClassSymbol)entry.sym);
                    return classDoc2;
                }
                entry = entry.next();
            }
        }
        return null;
    }

    private boolean hasParameterTypes(Symbol.MethodSymbol methodSymbol, String[] stringArray) {
        if (stringArray == null) {
            return true;
        }
        int n = 0;
        List<Type> list = methodSymbol.type.getParameterTypes();
        if (stringArray.length != list.length()) {
            return false;
        }
        for (Type type : list) {
            String string = stringArray[n++];
            if (n == stringArray.length) {
                string = string.replace("...", "[]");
            }
            if (this.hasTypeName(this.env.types.erasure(type), string)) continue;
            return false;
        }
        return true;
    }

    private boolean hasTypeName(Type type, String string) {
        return string.equals(TypeMaker.getTypeName(type, true)) || string.equals(TypeMaker.getTypeName(type, false)) || (this.qualifiedName() + "." + string).equals(TypeMaker.getTypeName(type, true));
    }

    public MethodDocImpl findMethod(String string, String[] stringArray) {
        return this.searchMethod(string, stringArray, new HashSet<ClassDocImpl>());
    }

    private MethodDocImpl searchMethod(String string, String[] stringArray, Set<ClassDocImpl> set) {
        MethodDocImpl methodDocImpl;
        ClassDocImpl classDocImpl;
        Object object;
        Names names = this.tsym.name.table.names;
        if (names.init.contentEquals(string)) {
            return null;
        }
        if (set.contains(this)) {
            return null;
        }
        set.add(this);
        Scope.Entry entry = this.tsym.members().lookup(names.fromString(string));
        if (stringArray == null) {
            object = null;
            while (entry.scope != null) {
                if (entry.sym.kind == 16 && entry.sym.name.toString().equals(string)) {
                    object = (Symbol.MethodSymbol)entry.sym;
                }
                entry = entry.next();
            }
            if (object != null) {
                return this.env.getMethodDoc((Symbol.MethodSymbol)object);
            }
        } else {
            while (entry.scope != null) {
                if (entry.sym != null && entry.sym.kind == 16 && this.hasParameterTypes((Symbol.MethodSymbol)entry.sym, stringArray)) {
                    return this.env.getMethodDoc((Symbol.MethodSymbol)entry.sym);
                }
                entry = entry.next();
            }
        }
        if ((classDocImpl = (ClassDocImpl)this.superclass()) != null && (methodDocImpl = classDocImpl.searchMethod(string, stringArray, set)) != null) {
            return methodDocImpl;
        }
        object = this.interfaces();
        for (int i = 0; i < ((ClassDoc[])object).length; ++i) {
            classDocImpl = (ClassDocImpl)object[i];
            methodDocImpl = classDocImpl.searchMethod(string, stringArray, set);
            if (methodDocImpl == null) continue;
            return methodDocImpl;
        }
        classDocImpl = (ClassDocImpl)this.containingClass();
        if (classDocImpl != null && (methodDocImpl = classDocImpl.searchMethod(string, stringArray, set)) != null) {
            return methodDocImpl;
        }
        return null;
    }

    public ConstructorDoc findConstructor(String string, String[] stringArray) {
        Names names = this.tsym.name.table.names;
        Scope.Entry entry = this.tsym.members().lookup(names.fromString("<init>"));
        while (entry.scope != null) {
            if (entry.sym.kind == 16 && this.hasParameterTypes((Symbol.MethodSymbol)entry.sym, stringArray)) {
                return this.env.getConstructorDoc((Symbol.MethodSymbol)entry.sym);
            }
            entry = entry.next();
        }
        return null;
    }

    public FieldDoc findField(String string) {
        return this.searchField(string, new HashSet<ClassDocImpl>());
    }

    private FieldDocImpl searchField(String string, Set<ClassDocImpl> set) {
        Object object;
        Names names = this.tsym.name.table.names;
        if (set.contains(this)) {
            return null;
        }
        set.add(this);
        Object object2 = this.tsym.members().lookup(names.fromString(string));
        while (((Scope.Entry)object2).scope != null) {
            if (((Scope.Entry)object2).sym.kind == 4) {
                return this.env.getFieldDoc((Symbol.VarSymbol)((Scope.Entry)object2).sym);
            }
            object2 = ((Scope.Entry)object2).next();
        }
        object2 = (ClassDocImpl)this.containingClass();
        if (object2 != null && (object = super.searchField(string, set)) != null) {
            return object;
        }
        object2 = (ClassDocImpl)this.superclass();
        if (object2 != null && (object = super.searchField(string, set)) != null) {
            return object;
        }
        object = this.interfaces();
        for (int i = 0; i < ((ClassDoc[])object).length; ++i) {
            object2 = (ClassDocImpl)object[i];
            FieldDocImpl fieldDocImpl = super.searchField(string, set);
            if (fieldDocImpl == null) continue;
            return fieldDocImpl;
        }
        return null;
    }

    @Override
    @Deprecated
    public ClassDoc[] importedClasses() {
        if (this.tsym.sourcefile == null) {
            return new ClassDoc[0];
        }
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        Env<AttrContext> env = this.env.enter.getEnv(this.tsym);
        if (env == null) {
            return new ClassDocImpl[0];
        }
        Name name = this.tsym.name.table.names.asterisk;
        for (JCTree jCTree : env.toplevel.defs) {
            JCTree jCTree2;
            if (!jCTree.hasTag(JCTree.Tag.IMPORT) || TreeInfo.name(jCTree2 = ((JCTree.JCImport)jCTree).qualid) == name || (jCTree2.type.tsym.kind & 2) == 0) continue;
            listBuffer.append(this.env.getClassDoc((Symbol.ClassSymbol)jCTree2.type.tsym));
        }
        return listBuffer.toArray(new ClassDocImpl[listBuffer.length()]);
    }

    @Override
    @Deprecated
    public PackageDoc[] importedPackages() {
        if (this.tsym.sourcefile == null) {
            return new PackageDoc[0];
        }
        ListBuffer<PackageDocImpl> listBuffer = new ListBuffer<PackageDocImpl>();
        Names names = this.tsym.name.table.names;
        listBuffer.append(this.env.getPackageDoc(this.env.reader.enterPackage(names.java_lang)));
        Env<AttrContext> env = this.env.enter.getEnv(this.tsym);
        if (env == null) {
            return new PackageDocImpl[0];
        }
        for (JCTree jCTree : env.toplevel.defs) {
            JCTree jCTree2;
            if (!jCTree.hasTag(JCTree.Tag.IMPORT) || TreeInfo.name(jCTree2 = ((JCTree.JCImport)jCTree).qualid) != names.asterisk) continue;
            JCTree.JCFieldAccess jCFieldAccess = (JCTree.JCFieldAccess)jCTree2;
            Symbol.TypeSymbol typeSymbol = jCFieldAccess.selected.type.tsym;
            PackageDocImpl packageDocImpl = this.env.getPackageDoc(typeSymbol.packge());
            if (listBuffer.contains(packageDocImpl)) continue;
            listBuffer.append(packageDocImpl);
        }
        return listBuffer.toArray(new PackageDocImpl[listBuffer.length()]);
    }

    @Override
    public String dimension() {
        return "";
    }

    @Override
    public ClassDoc asClassDoc() {
        return this;
    }

    @Override
    public AnnotationTypeDoc asAnnotationTypeDoc() {
        return null;
    }

    @Override
    public ParameterizedType asParameterizedType() {
        return null;
    }

    @Override
    public TypeVariable asTypeVariable() {
        return null;
    }

    @Override
    public WildcardType asWildcardType() {
        return null;
    }

    @Override
    public AnnotatedType asAnnotatedType() {
        return null;
    }

    @Override
    public boolean isPrimitive() {
        return false;
    }

    @Override
    public boolean isSerializable() {
        try {
            return this.env.types.isSubtype(this.type, this.env.syms.serializableType);
        } catch (Symbol.CompletionFailure completionFailure) {
            return false;
        }
    }

    @Override
    public boolean isExternalizable() {
        try {
            return this.env.types.isSubtype(this.type, this.env.externalizableSym.type);
        } catch (Symbol.CompletionFailure completionFailure) {
            return false;
        }
    }

    @Override
    public MethodDoc[] serializationMethods() {
        if (this.serializedForm == null) {
            this.serializedForm = new SerializedForm(this.env, this.tsym, this);
        }
        return this.serializedForm.methods();
    }

    @Override
    public FieldDoc[] serializableFields() {
        if (this.serializedForm == null) {
            this.serializedForm = new SerializedForm(this.env, this.tsym, this);
        }
        return this.serializedForm.fields();
    }

    @Override
    public boolean definesSerializableFields() {
        if (!this.isSerializable() || this.isExternalizable()) {
            return false;
        }
        if (this.serializedForm == null) {
            this.serializedForm = new SerializedForm(this.env, this.tsym, this);
        }
        return this.serializedForm.definesSerializableFields();
    }

    boolean isRuntimeException() {
        return this.tsym.isSubClass(this.env.syms.runtimeExceptionType.tsym, this.env.types);
    }

    @Override
    public SourcePosition position() {
        if (this.tsym.sourcefile == null) {
            return null;
        }
        return SourcePositionImpl.make(this.tsym.sourcefile, this.tree == null ? -1 : this.tree.pos, this.lineMap);
    }
}

