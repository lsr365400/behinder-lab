/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.TaskListener;
import com.sun.tools.javac.api.BasicJavacTask;
import com.sun.tools.javac.processing.JavacProcessingEnvironment;
import com.sun.tools.javac.util.Context;
import java.io.IOException;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import jdk.Exported;

@Exported
public abstract class JavacTask
implements JavaCompiler.CompilationTask {
    public static JavacTask instance(ProcessingEnvironment processingEnvironment) {
        if (!processingEnvironment.getClass().getName().equals("com.sun.tools.javac.processing.JavacProcessingEnvironment")) {
            throw new IllegalArgumentException();
        }
        Context context = ((JavacProcessingEnvironment)processingEnvironment).getContext();
        JavacTask javacTask = context.get(JavacTask.class);
        return javacTask != null ? javacTask : new BasicJavacTask(context, true);
    }

    public abstract Iterable<? extends CompilationUnitTree> parse() throws IOException;

    public abstract Iterable<? extends Element> analyze() throws IOException;

    public abstract Iterable<? extends JavaFileObject> generate() throws IOException;

    public abstract void setTaskListener(TaskListener var1);

    public abstract void addTaskListener(TaskListener var1);

    public abstract void removeTaskListener(TaskListener var1);

    public abstract TypeMirror getTypeMirror(Iterable<? extends Tree> var1);

    public abstract Elements getElements();

    public abstract Types getTypes();
}

