/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.comp.Todo;
import com.sun.tools.javac.util.Context;

public class JavadocTodo
extends Todo {
    public static void preRegister(Context context) {
        context.put(todoKey, new Context.Factory<Todo>(){

            @Override
            public Todo make(Context context) {
                return new JavadocTodo(context);
            }
        });
    }

    protected JavadocTodo(Context context) {
        super(context);
    }

    @Override
    public void append(Env<AttrContext> env) {
    }

    @Override
    public boolean offer(Env<AttrContext> env) {
        return false;
    }
}

