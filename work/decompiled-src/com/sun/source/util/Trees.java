/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.tree.CatchTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Scope;
import com.sun.source.tree.Tree;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.TreePath;
import java.lang.reflect.Method;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.ErrorType;
import javax.lang.model.type.TypeMirror;
import javax.tools.Diagnostic;
import javax.tools.JavaCompiler;
import jdk.Exported;

@Exported
public abstract class Trees {
    public static Trees instance(JavaCompiler.CompilationTask compilationTask) {
        String string = compilationTask.getClass().getName();
        if (!string.equals("com.sun.tools.javac.api.JavacTaskImpl") && !string.equals("com.sun.tools.javac.api.BasicJavacTask")) {
            throw new IllegalArgumentException();
        }
        return Trees.getJavacTrees(JavaCompiler.CompilationTask.class, compilationTask);
    }

    public static Trees instance(ProcessingEnvironment processingEnvironment) {
        if (!processingEnvironment.getClass().getName().equals("com.sun.tools.javac.processing.JavacProcessingEnvironment")) {
            throw new IllegalArgumentException();
        }
        return Trees.getJavacTrees(ProcessingEnvironment.class, processingEnvironment);
    }

    static Trees getJavacTrees(Class<?> clazz, Object object) {
        try {
            ClassLoader classLoader = object.getClass().getClassLoader();
            Class<?> clazz2 = Class.forName("com.sun.tools.javac.api.JavacTrees", false, classLoader);
            clazz = Class.forName(clazz.getName(), false, classLoader);
            Method method = clazz2.getMethod("instance", clazz);
            return (Trees)method.invoke(null, object);
        } catch (Throwable throwable) {
            throw new AssertionError((Object)throwable);
        }
    }

    public abstract SourcePositions getSourcePositions();

    public abstract Tree getTree(Element var1);

    public abstract ClassTree getTree(TypeElement var1);

    public abstract MethodTree getTree(ExecutableElement var1);

    public abstract Tree getTree(Element var1, AnnotationMirror var2);

    public abstract Tree getTree(Element var1, AnnotationMirror var2, AnnotationValue var3);

    public abstract TreePath getPath(CompilationUnitTree var1, Tree var2);

    public abstract TreePath getPath(Element var1);

    public abstract TreePath getPath(Element var1, AnnotationMirror var2);

    public abstract TreePath getPath(Element var1, AnnotationMirror var2, AnnotationValue var3);

    public abstract Element getElement(TreePath var1);

    public abstract TypeMirror getTypeMirror(TreePath var1);

    public abstract Scope getScope(TreePath var1);

    public abstract String getDocComment(TreePath var1);

    public abstract boolean isAccessible(Scope var1, TypeElement var2);

    public abstract boolean isAccessible(Scope var1, Element var2, DeclaredType var3);

    public abstract TypeMirror getOriginalType(ErrorType var1);

    public abstract void printMessage(Diagnostic.Kind var1, CharSequence var2, Tree var3, CompilationUnitTree var4);

    public abstract TypeMirror getLub(CatchTree var1);
}

