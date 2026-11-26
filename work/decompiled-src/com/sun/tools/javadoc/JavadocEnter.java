/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.comp.Enter;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.List;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.Messager;
import javax.tools.JavaFileObject;

public class JavadocEnter
extends Enter {
    final Messager messager;
    final DocEnv docenv;

    public static JavadocEnter instance0(Context context) {
        Enter enter = (Enter)context.get(enterKey);
        if (enter == null) {
            enter = new JavadocEnter(context);
        }
        return (JavadocEnter)enter;
    }

    public static void preRegister(Context context) {
        context.put(enterKey, new Context.Factory<Enter>(){

            @Override
            public Enter make(Context context) {
                return new JavadocEnter(context);
            }
        });
    }

    protected JavadocEnter(Context context) {
        super(context);
        this.messager = Messager.instance0(context);
        this.docenv = DocEnv.instance(context);
    }

    @Override
    public void main(List<JCTree.JCCompilationUnit> list) {
        int n = this.messager.nerrors;
        super.main(list);
        this.messager.nwarnings += this.messager.nerrors - n;
        this.messager.nerrors = n;
    }

    @Override
    public void visitTopLevel(JCTree.JCCompilationUnit jCCompilationUnit) {
        super.visitTopLevel(jCCompilationUnit);
        if (jCCompilationUnit.sourcefile.isNameCompatible("package-info", JavaFileObject.Kind.SOURCE)) {
            this.docenv.makePackageDoc(jCCompilationUnit.packge, this.docenv.getTreePath(jCCompilationUnit));
        }
    }

    @Override
    public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
        super.visitClassDef(jCClassDecl);
        if (jCClassDecl.sym == null) {
            return;
        }
        if (jCClassDecl.sym.kind == 2 || jCClassDecl.sym.kind == 63) {
            Symbol.ClassSymbol classSymbol = jCClassDecl.sym;
            this.docenv.makeClassDoc(classSymbol, this.docenv.getTreePath(this.env.toplevel, jCClassDecl));
        }
    }

    @Override
    protected void duplicateClass(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.ClassSymbol classSymbol) {
    }
}

