/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.ConstructorDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.javadoc.ParamTag;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Type;
import com.sun.javadoc.TypeVariable;

public interface ClassDoc
extends ProgramElementDoc,
Type {
    public boolean isAbstract();

    public boolean isSerializable();

    public boolean isExternalizable();

    public MethodDoc[] serializationMethods();

    public FieldDoc[] serializableFields();

    public boolean definesSerializableFields();

    public ClassDoc superclass();

    public Type superclassType();

    public boolean subclassOf(ClassDoc var1);

    public ClassDoc[] interfaces();

    public Type[] interfaceTypes();

    public TypeVariable[] typeParameters();

    public ParamTag[] typeParamTags();

    public FieldDoc[] fields();

    public FieldDoc[] fields(boolean var1);

    public FieldDoc[] enumConstants();

    public MethodDoc[] methods();

    public MethodDoc[] methods(boolean var1);

    public ConstructorDoc[] constructors();

    public ConstructorDoc[] constructors(boolean var1);

    public ClassDoc[] innerClasses();

    public ClassDoc[] innerClasses(boolean var1);

    public ClassDoc findClass(String var1);

    @Deprecated
    public ClassDoc[] importedClasses();

    @Deprecated
    public PackageDoc[] importedPackages();
}

