/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.api;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TaskListener;
import com.sun.tools.javac.api.MultiTaskListener;
import com.sun.tools.javac.model.JavacElements;
import com.sun.tools.javac.model.JavacTypes;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.util.Context;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import javax.annotation.processing.Processor;
import javax.lang.model.element.Element;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.JavaFileObject;

public class BasicJavacTask
extends JavacTask {
    protected Context context;
    private TaskListener taskListener;

    public static JavacTask instance(Context context) {
        JavacTask javacTask = context.get(JavacTask.class);
        if (javacTask == null) {
            javacTask = new BasicJavacTask(context, true);
        }
        return javacTask;
    }

    public BasicJavacTask(Context context, boolean bl) {
        this.context = context;
        if (bl) {
            this.context.put(JavacTask.class, this);
        }
    }

    @Override
    public Iterable<? extends CompilationUnitTree> parse() throws IOException {
        throw new IllegalStateException();
    }

    @Override
    public Iterable<? extends Element> analyze() throws IOException {
        throw new IllegalStateException();
    }

    @Override
    public Iterable<? extends JavaFileObject> generate() throws IOException {
        throw new IllegalStateException();
    }

    @Override
    public void setTaskListener(TaskListener taskListener) {
        MultiTaskListener multiTaskListener = MultiTaskListener.instance(this.context);
        if (this.taskListener != null) {
            multiTaskListener.remove(this.taskListener);
        }
        if (taskListener != null) {
            multiTaskListener.add(taskListener);
        }
        this.taskListener = taskListener;
    }

    @Override
    public void addTaskListener(TaskListener taskListener) {
        MultiTaskListener multiTaskListener = MultiTaskListener.instance(this.context);
        multiTaskListener.add(taskListener);
    }

    @Override
    public void removeTaskListener(TaskListener taskListener) {
        MultiTaskListener multiTaskListener = MultiTaskListener.instance(this.context);
        multiTaskListener.remove(taskListener);
    }

    public Collection<TaskListener> getTaskListeners() {
        MultiTaskListener multiTaskListener = MultiTaskListener.instance(this.context);
        return multiTaskListener.getTaskListeners();
    }

    @Override
    public TypeMirror getTypeMirror(Iterable<? extends Tree> iterable) {
        Tree tree = null;
        Iterator<? extends Tree> iterator2 = iterable.iterator();
        while (iterator2.hasNext()) {
            Tree tree2;
            tree = tree2 = iterator2.next();
        }
        return ((JCTree)tree).type;
    }

    @Override
    public Elements getElements() {
        return JavacElements.instance(this.context);
    }

    @Override
    public Types getTypes() {
        return JavacTypes.instance(this.context);
    }

    @Override
    public void setProcessors(Iterable<? extends Processor> iterable) {
        throw new IllegalStateException();
    }

    @Override
    public void setLocale(Locale locale) {
        throw new IllegalStateException();
    }

    @Override
    public Boolean call() {
        throw new IllegalStateException();
    }

    public Context getContext() {
        return this.context;
    }

    public void updateContext(Context context) {
        this.context = context;
    }
}

