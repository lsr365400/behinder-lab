/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.ClassType;
import com.sun.codemodel.internal.JClassAlreadyExistsException;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JPackage;
import java.util.Iterator;

public interface JClassContainer {
    public boolean isClass();

    public boolean isPackage();

    public JDefinedClass _class(int var1, String var2) throws JClassAlreadyExistsException;

    public JDefinedClass _class(String var1) throws JClassAlreadyExistsException;

    public JDefinedClass _interface(int var1, String var2) throws JClassAlreadyExistsException;

    public JDefinedClass _interface(String var1) throws JClassAlreadyExistsException;

    public JDefinedClass _class(int var1, String var2, boolean var3) throws JClassAlreadyExistsException;

    public JDefinedClass _class(int var1, String var2, ClassType var3) throws JClassAlreadyExistsException;

    public Iterator<JDefinedClass> classes();

    public JClassContainer parentContainer();

    public JPackage getPackage();

    public JCodeModel owner();

    public JDefinedClass _annotationTypeDeclaration(String var1) throws JClassAlreadyExistsException;

    public JDefinedClass _enum(String var1) throws JClassAlreadyExistsException;
}

