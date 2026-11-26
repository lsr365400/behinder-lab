/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.javadoc.SourcePosition;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javadoc.AnnotationDescImpl;
import com.sun.tools.javadoc.AnnotationTypeDocImpl;
import com.sun.tools.javadoc.ClassDocImpl;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.DocImpl;
import com.sun.tools.javadoc.SourcePositionImpl;
import java.io.IOException;
import java.io.InputStream;
import javax.tools.FileObject;

public class PackageDocImpl
extends DocImpl
implements PackageDoc {
    protected Symbol.PackageSymbol sym;
    private JCTree.JCCompilationUnit tree = null;
    public FileObject docPath = null;
    private boolean foundDoc;
    boolean isIncluded = false;
    public boolean setDocPath = false;
    private List<ClassDocImpl> allClassesFiltered = null;
    private List<ClassDocImpl> allClasses = null;
    private String qualifiedName;
    private boolean checkDocWarningEmitted = false;

    public PackageDocImpl(DocEnv docEnv, Symbol.PackageSymbol packageSymbol) {
        this(docEnv, packageSymbol, null);
    }

    public PackageDocImpl(DocEnv docEnv, Symbol.PackageSymbol packageSymbol, TreePath treePath) {
        super(docEnv, treePath);
        this.sym = packageSymbol;
        this.tree = treePath == null ? null : (JCTree.JCCompilationUnit)treePath.getCompilationUnit();
        this.foundDoc = this.documentation != null;
    }

    void setTree(JCTree jCTree) {
        this.tree = (JCTree.JCCompilationUnit)jCTree;
    }

    @Override
    public void setTreePath(TreePath treePath) {
        super.setTreePath(treePath);
        this.checkDoc();
    }

    @Override
    protected String documentation() {
        if (this.documentation != null) {
            return this.documentation;
        }
        if (this.docPath != null) {
            try {
                InputStream inputStream2 = this.docPath.openInputStream();
                this.documentation = this.readHTMLDocumentation(inputStream2, this.docPath);
            } catch (IOException iOException) {
                this.documentation = "";
                this.env.error(null, "javadoc.File_Read_Error", this.docPath.getName());
            }
        } else {
            this.documentation = "";
        }
        return this.documentation;
    }

    private List<ClassDocImpl> getClasses(boolean bl) {
        if (this.allClasses != null && !bl) {
            return this.allClasses;
        }
        if (this.allClassesFiltered != null && bl) {
            return this.allClassesFiltered;
        }
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        Scope.Entry entry = this.sym.members().elems;
        while (entry != null) {
            Symbol.ClassSymbol classSymbol;
            ClassDocImpl classDocImpl;
            if (entry.sym != null && (classDocImpl = this.env.getClassDoc(classSymbol = (Symbol.ClassSymbol)entry.sym)) != null && !classDocImpl.isSynthetic()) {
                classDocImpl.addAllClasses(listBuffer, bl);
            }
            entry = entry.sibling;
        }
        if (bl) {
            this.allClassesFiltered = listBuffer.toList();
            return this.allClassesFiltered;
        }
        this.allClasses = listBuffer.toList();
        return this.allClasses;
    }

    public void addAllClassesTo(ListBuffer<ClassDocImpl> listBuffer) {
        listBuffer.appendList(this.getClasses(true));
    }

    @Override
    public ClassDoc[] allClasses(boolean bl) {
        List<ClassDocImpl> list = this.getClasses(bl);
        return list.toArray(new ClassDocImpl[list.length()]);
    }

    @Override
    public ClassDoc[] allClasses() {
        return this.allClasses(true);
    }

    @Override
    public ClassDoc[] ordinaryClasses() {
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        for (ClassDocImpl classDocImpl : this.getClasses(true)) {
            if (!classDocImpl.isOrdinaryClass()) continue;
            listBuffer.append(classDocImpl);
        }
        return listBuffer.toArray(new ClassDocImpl[listBuffer.length()]);
    }

    @Override
    public ClassDoc[] exceptions() {
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        for (ClassDocImpl classDocImpl : this.getClasses(true)) {
            if (!classDocImpl.isException()) continue;
            listBuffer.append(classDocImpl);
        }
        return listBuffer.toArray(new ClassDocImpl[listBuffer.length()]);
    }

    @Override
    public ClassDoc[] errors() {
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        for (ClassDocImpl classDocImpl : this.getClasses(true)) {
            if (!classDocImpl.isError()) continue;
            listBuffer.append(classDocImpl);
        }
        return listBuffer.toArray(new ClassDocImpl[listBuffer.length()]);
    }

    @Override
    public ClassDoc[] enums() {
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        for (ClassDocImpl classDocImpl : this.getClasses(true)) {
            if (!classDocImpl.isEnum()) continue;
            listBuffer.append(classDocImpl);
        }
        return listBuffer.toArray(new ClassDocImpl[listBuffer.length()]);
    }

    @Override
    public ClassDoc[] interfaces() {
        ListBuffer<ClassDocImpl> listBuffer = new ListBuffer<ClassDocImpl>();
        for (ClassDocImpl classDocImpl : this.getClasses(true)) {
            if (!classDocImpl.isInterface()) continue;
            listBuffer.append(classDocImpl);
        }
        return listBuffer.toArray(new ClassDocImpl[listBuffer.length()]);
    }

    @Override
    public AnnotationTypeDoc[] annotationTypes() {
        ListBuffer<AnnotationTypeDocImpl> listBuffer = new ListBuffer<AnnotationTypeDocImpl>();
        for (ClassDocImpl classDocImpl : this.getClasses(true)) {
            if (!classDocImpl.isAnnotationType()) continue;
            listBuffer.append((AnnotationTypeDocImpl)classDocImpl);
        }
        return listBuffer.toArray(new AnnotationTypeDocImpl[listBuffer.length()]);
    }

    @Override
    public AnnotationDesc[] annotations() {
        AnnotationDesc[] annotationDescArray = new AnnotationDesc[this.sym.getRawAttributes().length()];
        int n = 0;
        for (Attribute.Compound compound : this.sym.getRawAttributes()) {
            annotationDescArray[n++] = new AnnotationDescImpl(this.env, compound);
        }
        return annotationDescArray;
    }

    @Override
    public ClassDoc findClass(String string) {
        for (ClassDocImpl classDocImpl : this.getClasses(true)) {
            if (!classDocImpl.name().equals(string)) continue;
            return classDocImpl;
        }
        return null;
    }

    @Override
    public boolean isIncluded() {
        return this.isIncluded;
    }

    @Override
    public String name() {
        return this.qualifiedName();
    }

    @Override
    public String qualifiedName() {
        if (this.qualifiedName == null) {
            Name name = this.sym.getQualifiedName();
            this.qualifiedName = name.isEmpty() ? "" : name.toString();
        }
        return this.qualifiedName;
    }

    public void setDocPath(FileObject fileObject) {
        this.setDocPath = true;
        if (fileObject == null) {
            return;
        }
        if (!fileObject.equals(this.docPath)) {
            this.docPath = fileObject;
            this.checkDoc();
        }
    }

    private void checkDoc() {
        if (this.foundDoc) {
            if (!this.checkDocWarningEmitted) {
                this.env.warning(null, "javadoc.Multiple_package_comments", this.name());
                this.checkDocWarningEmitted = true;
            }
        } else {
            this.foundDoc = true;
        }
    }

    @Override
    public SourcePosition position() {
        return this.tree != null ? SourcePositionImpl.make(this.tree.sourcefile, this.tree.pos, this.tree.lineMap) : SourcePositionImpl.make(this.docPath, -1, null);
    }
}

