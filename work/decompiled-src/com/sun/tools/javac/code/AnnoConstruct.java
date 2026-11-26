/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.code;

import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.model.AnnotationProxyMaker;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Name;
import java.lang.annotation.Annotation;
import java.lang.annotation.Inherited;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import javax.lang.model.AnnotatedConstruct;

public abstract class AnnoConstruct
implements AnnotatedConstruct {
    private static final Class<? extends Annotation> REPEATABLE_CLASS = AnnoConstruct.initRepeatable();
    private static final Method VALUE_ELEMENT_METHOD = AnnoConstruct.initValueElementMethod();

    public abstract List<? extends Attribute.Compound> getAnnotationMirrors();

    protected <A extends Annotation> Attribute.Compound getAttribute(Class<A> clazz) {
        String string = clazz.getName();
        for (Attribute.Compound compound : this.getAnnotationMirrors()) {
            if (!string.equals(compound.type.tsym.flatName().toString())) continue;
            return compound;
        }
        return null;
    }

    protected <A extends Annotation> A[] getInheritedAnnotations(Class<A> clazz) {
        return (Annotation[])Array.newInstance(clazz, 0);
    }

    @Override
    public <A extends Annotation> A[] getAnnotationsByType(Class<A> clazz) {
        if (!clazz.isAnnotation()) {
            throw new IllegalArgumentException("Not an annotation type: " + clazz);
        }
        Class<? extends Annotation> clazz2 = AnnoConstruct.getContainer(clazz);
        if (clazz2 == null) {
            A a = this.getAnnotation(clazz);
            int n = a == null ? 0 : 1;
            Annotation[] annotationArray = (Annotation[])Array.newInstance(clazz, n);
            if (a != null) {
                annotationArray[0] = a;
            }
            return annotationArray;
        }
        String string = clazz.getName();
        String string2 = clazz2.getName();
        int n = -1;
        int n2 = -1;
        Attribute.Compound compound = null;
        Attribute.Compound compound2 = null;
        int n3 = -1;
        for (Attribute.Compound compound3 : this.getAnnotationMirrors()) {
            ++n3;
            if (compound3.type.tsym.flatName().contentEquals(string)) {
                n = n3;
                compound = compound3;
                continue;
            }
            if (string2 == null || !compound3.type.tsym.flatName().contentEquals(string2)) continue;
            n2 = n3;
            compound2 = compound3;
        }
        if (compound == null && compound2 == null && clazz.isAnnotationPresent(Inherited.class)) {
            return this.getInheritedAnnotations(clazz);
        }
        Attribute.Compound[] compoundArray = this.unpackContained(compound2);
        if (compound == null && compoundArray.length == 0 && clazz.isAnnotationPresent(Inherited.class)) {
            return this.getInheritedAnnotations(clazz);
        }
        int n4 = (compound == null ? 0 : 1) + compoundArray.length;
        Annotation[] annotationArray = (Annotation[])Array.newInstance(clazz, n4);
        int n5 = -1;
        int n6 = annotationArray.length;
        if (n >= 0 && n2 >= 0) {
            if (n < n2) {
                annotationArray[0] = AnnotationProxyMaker.generateAnnotation(compound, clazz);
                n5 = 1;
            } else {
                annotationArray[annotationArray.length - 1] = AnnotationProxyMaker.generateAnnotation(compound, clazz);
                n5 = 0;
                --n6;
            }
        } else {
            if (n >= 0) {
                annotationArray[0] = AnnotationProxyMaker.generateAnnotation(compound, clazz);
                return annotationArray;
            }
            n5 = 0;
        }
        int n7 = 0;
        while (n7 + n5 < n6) {
            annotationArray[n5 + n7] = AnnotationProxyMaker.generateAnnotation(compoundArray[n7], clazz);
            ++n7;
        }
        return annotationArray;
    }

    private Attribute.Compound[] unpackContained(Attribute.Compound compound) {
        Attribute[] attributeArray = null;
        if (compound != null) {
            attributeArray = AnnoConstruct.unpackAttributes(compound);
        }
        ListBuffer<Attribute.Compound> listBuffer = new ListBuffer<Attribute.Compound>();
        if (attributeArray != null) {
            for (Attribute attribute : attributeArray) {
                if (!(attribute instanceof Attribute.Compound)) continue;
                listBuffer = listBuffer.append((Attribute.Compound)attribute);
            }
        }
        return listBuffer.toArray(new Attribute.Compound[listBuffer.size()]);
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> clazz) {
        if (!clazz.isAnnotation()) {
            throw new IllegalArgumentException("Not an annotation type: " + clazz);
        }
        Attribute.Compound compound = this.getAttribute(clazz);
        return compound == null ? null : (A)AnnotationProxyMaker.generateAnnotation(compound, clazz);
    }

    private static Class<? extends Annotation> initRepeatable() {
        try {
            return Class.forName("java.lang.annotation.Repeatable").asSubclass(Annotation.class);
        } catch (ClassNotFoundException | SecurityException exception) {
            return null;
        }
    }

    private static Method initValueElementMethod() {
        if (REPEATABLE_CLASS == null) {
            return null;
        }
        Method method = null;
        try {
            method = REPEATABLE_CLASS.getMethod("value", new Class[0]);
            if (method != null) {
                method.setAccessible(true);
            }
            return method;
        } catch (NoSuchMethodException noSuchMethodException) {
            return null;
        }
    }

    private static Class<? extends Annotation> getContainer(Class<? extends Annotation> clazz) {
        Annotation annotation2;
        if (REPEATABLE_CLASS != null && VALUE_ELEMENT_METHOD != null && (annotation2 = clazz.getAnnotation(REPEATABLE_CLASS)) != null) {
            try {
                Class clazz2 = (Class)VALUE_ELEMENT_METHOD.invoke(annotation2, new Object[0]);
                if (clazz2 == null) {
                    return null;
                }
                return clazz2;
            } catch (ClassCastException | IllegalAccessException | InvocationTargetException exception) {
                return null;
            }
        }
        return null;
    }

    private static Attribute[] unpackAttributes(Attribute.Compound compound) {
        return ((Attribute.Array)compound.member((Name)compound.type.tsym.name.table.names.value)).values;
    }
}

