/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.SourcePosition;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePath;
import com.sun.tools.doclint.DocLint;
import com.sun.tools.javac.api.BasicJavacTask;
import com.sun.tools.javac.code.Source;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Symtab;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.Types;
import com.sun.tools.javac.comp.Check;
import com.sun.tools.javac.file.JavacFileManager;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Names;
import com.sun.tools.javadoc.AnnotationTypeDocImpl;
import com.sun.tools.javadoc.AnnotationTypeElementDocImpl;
import com.sun.tools.javadoc.ClassDocImpl;
import com.sun.tools.javadoc.ConstructorDocImpl;
import com.sun.tools.javadoc.DocImpl;
import com.sun.tools.javadoc.DocLocale;
import com.sun.tools.javadoc.ExecutableMemberDocImpl;
import com.sun.tools.javadoc.FieldDocImpl;
import com.sun.tools.javadoc.JavaScriptScanner;
import com.sun.tools.javadoc.JavadocClassReader;
import com.sun.tools.javadoc.JavadocEnter;
import com.sun.tools.javadoc.Messager;
import com.sun.tools.javadoc.MethodDocImpl;
import com.sun.tools.javadoc.ModifierFilter;
import com.sun.tools.javadoc.PackageDocImpl;
import com.sun.tools.javadoc.ParameterizedTypeImpl;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import javax.tools.JavaFileManager;

public class DocEnv {
    protected static final Context.Key<DocEnv> docEnvKey = new Context.Key();
    private Messager messager;
    DocLocale doclocale;
    Symtab syms;
    JavadocClassReader reader;
    JavadocEnter enter;
    private final Names names;
    private String encoding;
    final Symbol externalizableSym;
    protected ModifierFilter showAccess;
    boolean breakiterator;
    boolean quiet = false;
    Check chk;
    Types types;
    JavaFileManager fileManager;
    Context context;
    DocLint doclint;
    JavaScriptScanner javaScriptScanner;
    WeakHashMap<JCTree, TreePath> treePaths = new WeakHashMap();
    boolean docClasses = false;
    protected boolean legacyDoclet = true;
    private boolean silent = false;
    protected Source source;
    protected Map<Symbol.PackageSymbol, PackageDocImpl> packageMap = new HashMap<Symbol.PackageSymbol, PackageDocImpl>();
    protected Map<Symbol.ClassSymbol, ClassDocImpl> classMap = new HashMap<Symbol.ClassSymbol, ClassDocImpl>();
    protected Map<Symbol.VarSymbol, FieldDocImpl> fieldMap = new HashMap<Symbol.VarSymbol, FieldDocImpl>();
    protected Map<Symbol.MethodSymbol, ExecutableMemberDocImpl> methodMap = new HashMap<Symbol.MethodSymbol, ExecutableMemberDocImpl>();

    public static DocEnv instance(Context context) {
        DocEnv docEnv = context.get(docEnvKey);
        if (docEnv == null) {
            docEnv = new DocEnv(context);
        }
        return docEnv;
    }

    protected DocEnv(Context context) {
        context.put(docEnvKey, this);
        this.context = context;
        this.messager = Messager.instance0(context);
        this.syms = Symtab.instance(context);
        this.reader = JavadocClassReader.instance0(context);
        this.enter = JavadocEnter.instance0(context);
        this.names = Names.instance(context);
        this.externalizableSym = this.reader.enterClass(this.names.fromString("java.io.Externalizable"));
        this.chk = Check.instance(context);
        this.types = Types.instance(context);
        this.fileManager = context.get(JavaFileManager.class);
        if (this.fileManager instanceof JavacFileManager) {
            ((JavacFileManager)this.fileManager).setSymbolFileEnabled(false);
        }
        this.doclocale = new DocLocale(this, "", this.breakiterator);
        this.source = Source.instance(context);
    }

    public void setSilent(boolean bl) {
        this.silent = bl;
    }

    public ClassDocImpl lookupClass(String string) {
        Symbol.ClassSymbol classSymbol = this.getClassSymbol(string);
        if (classSymbol != null) {
            return this.getClassDoc(classSymbol);
        }
        return null;
    }

    public ClassDocImpl loadClass(String string) {
        try {
            Symbol.ClassSymbol classSymbol = this.reader.loadClass(this.names.fromString(string));
            return this.getClassDoc(classSymbol);
        } catch (Symbol.CompletionFailure completionFailure) {
            this.chk.completionError(null, completionFailure);
            return null;
        }
    }

    public PackageDocImpl lookupPackage(String string) {
        Symbol.PackageSymbol packageSymbol = this.syms.packages.get(this.names.fromString(string));
        Symbol.ClassSymbol classSymbol = this.getClassSymbol(string);
        if (packageSymbol != null && classSymbol == null) {
            return this.getPackageDoc(packageSymbol);
        }
        return null;
    }

    Symbol.ClassSymbol getClassSymbol(String string) {
        int n = string.length();
        char[] cArray = string.toCharArray();
        int n2 = string.length();
        while (true) {
            Symbol.ClassSymbol classSymbol;
            if ((classSymbol = this.syms.classes.get(this.names.fromChars(cArray, 0, n))) != null) {
                return classSymbol;
            }
            if ((n2 = string.substring(0, n2).lastIndexOf(46)) < 0) break;
            cArray[n2] = 36;
        }
        return null;
    }

    public void setLocale(String string) {
        this.doclocale = new DocLocale(this, string, this.breakiterator);
        this.messager.setLocale(this.doclocale.locale);
    }

    public boolean shouldDocument(Symbol.VarSymbol varSymbol) {
        long l = varSymbol.flags();
        if ((l & 0x1000L) != 0L) {
            return false;
        }
        return this.showAccess.checkModifier(DocEnv.translateModifiers(l));
    }

    public boolean shouldDocument(Symbol.MethodSymbol methodSymbol) {
        long l = methodSymbol.flags();
        if ((l & 0x1000L) != 0L) {
            return false;
        }
        return this.showAccess.checkModifier(DocEnv.translateModifiers(l));
    }

    public boolean shouldDocument(Symbol.ClassSymbol classSymbol) {
        return (classSymbol.flags_field & 0x1000L) == 0L && (this.docClasses || this.getClassDoc((Symbol.ClassSymbol)classSymbol).tree != null) && this.isVisible(classSymbol);
    }

    protected boolean isVisible(Symbol.ClassSymbol classSymbol) {
        long l = classSymbol.flags_field;
        if (!this.showAccess.checkModifier(DocEnv.translateModifiers(l))) {
            return false;
        }
        Symbol.ClassSymbol classSymbol2 = classSymbol.owner.enclClass();
        return classSymbol2 == null || (l & 8L) != 0L || this.isVisible(classSymbol2);
    }

    public void printError(String string) {
        if (this.silent) {
            return;
        }
        this.messager.printError(string);
    }

    public void error(DocImpl docImpl, String string) {
        if (this.silent) {
            return;
        }
        this.messager.error(docImpl == null ? null : docImpl.position(), string, new Object[0]);
    }

    public void error(SourcePosition sourcePosition, String string) {
        if (this.silent) {
            return;
        }
        this.messager.error(sourcePosition, string, new Object[0]);
    }

    public void printError(SourcePosition sourcePosition, String string) {
        if (this.silent) {
            return;
        }
        this.messager.printError(sourcePosition, string);
    }

    public void error(DocImpl docImpl, String string, String string2) {
        if (this.silent) {
            return;
        }
        this.messager.error(docImpl == null ? null : docImpl.position(), string, string2);
    }

    public void error(DocImpl docImpl, String string, String string2, String string3) {
        if (this.silent) {
            return;
        }
        this.messager.error(docImpl == null ? null : docImpl.position(), string, string2, string3);
    }

    public void error(DocImpl docImpl, String string, String string2, String string3, String string4) {
        if (this.silent) {
            return;
        }
        this.messager.error(docImpl == null ? null : docImpl.position(), string, string2, string3, string4);
    }

    public void printWarning(String string) {
        if (this.silent) {
            return;
        }
        this.messager.printWarning(string);
    }

    public void warning(DocImpl docImpl, String string) {
        if (this.silent) {
            return;
        }
        this.messager.warning(docImpl == null ? null : docImpl.position(), string, new Object[0]);
    }

    public void printWarning(SourcePosition sourcePosition, String string) {
        if (this.silent) {
            return;
        }
        this.messager.printWarning(sourcePosition, string);
    }

    public void warning(DocImpl docImpl, String string, String string2) {
        if (this.silent) {
            return;
        }
        if (this.doclint != null && docImpl != null && string.startsWith("tag")) {
            return;
        }
        this.messager.warning(docImpl == null ? null : docImpl.position(), string, string2);
    }

    public void warning(DocImpl docImpl, String string, String string2, String string3) {
        if (this.silent) {
            return;
        }
        this.messager.warning(docImpl == null ? null : docImpl.position(), string, string2, string3);
    }

    public void warning(DocImpl docImpl, String string, String string2, String string3, String string4) {
        if (this.silent) {
            return;
        }
        this.messager.warning(docImpl == null ? null : docImpl.position(), string, string2, string3, string4);
    }

    public void warning(DocImpl docImpl, String string, String string2, String string3, String string4, String string5) {
        if (this.silent) {
            return;
        }
        this.messager.warning(docImpl == null ? null : docImpl.position(), string, string2, string3, string4, string5);
    }

    public void printNotice(String string) {
        if (this.silent || this.quiet) {
            return;
        }
        this.messager.printNotice(string);
    }

    public void notice(String string) {
        if (this.silent || this.quiet) {
            return;
        }
        this.messager.notice(string, new Object[0]);
    }

    public void printNotice(SourcePosition sourcePosition, String string) {
        if (this.silent || this.quiet) {
            return;
        }
        this.messager.printNotice(sourcePosition, string);
    }

    public void notice(String string, String string2) {
        if (this.silent || this.quiet) {
            return;
        }
        this.messager.notice(string, string2);
    }

    public void notice(String string, String string2, String string3) {
        if (this.silent || this.quiet) {
            return;
        }
        this.messager.notice(string, string2, string3);
    }

    public void notice(String string, String string2, String string3, String string4) {
        if (this.silent || this.quiet) {
            return;
        }
        this.messager.notice(string, string2, string3, string4);
    }

    public void exit() {
        this.messager.exit();
    }

    public PackageDocImpl getPackageDoc(Symbol.PackageSymbol packageSymbol) {
        PackageDocImpl packageDocImpl = this.packageMap.get(packageSymbol);
        if (packageDocImpl != null) {
            return packageDocImpl;
        }
        packageDocImpl = new PackageDocImpl(this, packageSymbol);
        this.packageMap.put(packageSymbol, packageDocImpl);
        return packageDocImpl;
    }

    void makePackageDoc(Symbol.PackageSymbol packageSymbol, TreePath treePath) {
        PackageDocImpl packageDocImpl = this.packageMap.get(packageSymbol);
        if (packageDocImpl != null) {
            if (treePath != null) {
                packageDocImpl.setTreePath(treePath);
            }
        } else {
            packageDocImpl = new PackageDocImpl(this, packageSymbol, treePath);
            this.packageMap.put(packageSymbol, packageDocImpl);
        }
    }

    public ClassDocImpl getClassDoc(Symbol.ClassSymbol classSymbol) {
        ClassDocImpl classDocImpl = this.classMap.get(classSymbol);
        if (classDocImpl != null) {
            return classDocImpl;
        }
        classDocImpl = DocEnv.isAnnotationType(classSymbol) ? new AnnotationTypeDocImpl(this, classSymbol) : new ClassDocImpl(this, classSymbol);
        this.classMap.put(classSymbol, classDocImpl);
        return classDocImpl;
    }

    protected void makeClassDoc(Symbol.ClassSymbol classSymbol, TreePath treePath) {
        ClassDocImpl classDocImpl = this.classMap.get(classSymbol);
        if (classDocImpl != null) {
            if (treePath != null) {
                classDocImpl.setTreePath(treePath);
            }
            return;
        }
        classDocImpl = DocEnv.isAnnotationType((JCTree.JCClassDecl)treePath.getLeaf()) ? new AnnotationTypeDocImpl(this, classSymbol, treePath) : new ClassDocImpl(this, classSymbol, treePath);
        this.classMap.put(classSymbol, classDocImpl);
    }

    protected static boolean isAnnotationType(Symbol.ClassSymbol classSymbol) {
        return ClassDocImpl.isAnnotationType(classSymbol);
    }

    protected static boolean isAnnotationType(JCTree.JCClassDecl jCClassDecl) {
        return (jCClassDecl.mods.flags & 0x2000L) != 0L;
    }

    public FieldDocImpl getFieldDoc(Symbol.VarSymbol varSymbol) {
        FieldDocImpl fieldDocImpl = this.fieldMap.get(varSymbol);
        if (fieldDocImpl != null) {
            return fieldDocImpl;
        }
        fieldDocImpl = new FieldDocImpl(this, varSymbol);
        this.fieldMap.put(varSymbol, fieldDocImpl);
        return fieldDocImpl;
    }

    protected void makeFieldDoc(Symbol.VarSymbol varSymbol, TreePath treePath) {
        FieldDocImpl fieldDocImpl = this.fieldMap.get(varSymbol);
        if (fieldDocImpl != null) {
            if (treePath != null) {
                fieldDocImpl.setTreePath(treePath);
            }
        } else {
            fieldDocImpl = new FieldDocImpl(this, varSymbol, treePath);
            this.fieldMap.put(varSymbol, fieldDocImpl);
        }
    }

    protected void makeMethodDoc(Symbol.MethodSymbol methodSymbol, TreePath treePath) {
        MethodDocImpl methodDocImpl = (MethodDocImpl)this.methodMap.get(methodSymbol);
        if (methodDocImpl != null) {
            if (treePath != null) {
                methodDocImpl.setTreePath(treePath);
            }
        } else {
            methodDocImpl = new MethodDocImpl(this, methodSymbol, treePath);
            this.methodMap.put(methodSymbol, methodDocImpl);
        }
    }

    public MethodDocImpl getMethodDoc(Symbol.MethodSymbol methodSymbol) {
        assert (!methodSymbol.isConstructor()) : "not expecting a constructor symbol";
        MethodDocImpl methodDocImpl = (MethodDocImpl)this.methodMap.get(methodSymbol);
        if (methodDocImpl != null) {
            return methodDocImpl;
        }
        methodDocImpl = new MethodDocImpl(this, methodSymbol);
        this.methodMap.put(methodSymbol, methodDocImpl);
        return methodDocImpl;
    }

    protected void makeConstructorDoc(Symbol.MethodSymbol methodSymbol, TreePath treePath) {
        ConstructorDocImpl constructorDocImpl = (ConstructorDocImpl)this.methodMap.get(methodSymbol);
        if (constructorDocImpl != null) {
            if (treePath != null) {
                constructorDocImpl.setTreePath(treePath);
            }
        } else {
            constructorDocImpl = new ConstructorDocImpl(this, methodSymbol, treePath);
            this.methodMap.put(methodSymbol, constructorDocImpl);
        }
    }

    public ConstructorDocImpl getConstructorDoc(Symbol.MethodSymbol methodSymbol) {
        assert (methodSymbol.isConstructor()) : "expecting a constructor symbol";
        ConstructorDocImpl constructorDocImpl = (ConstructorDocImpl)this.methodMap.get(methodSymbol);
        if (constructorDocImpl != null) {
            return constructorDocImpl;
        }
        constructorDocImpl = new ConstructorDocImpl(this, methodSymbol);
        this.methodMap.put(methodSymbol, constructorDocImpl);
        return constructorDocImpl;
    }

    protected void makeAnnotationTypeElementDoc(Symbol.MethodSymbol methodSymbol, TreePath treePath) {
        AnnotationTypeElementDocImpl annotationTypeElementDocImpl = (AnnotationTypeElementDocImpl)this.methodMap.get(methodSymbol);
        if (annotationTypeElementDocImpl != null) {
            if (treePath != null) {
                annotationTypeElementDocImpl.setTreePath(treePath);
            }
        } else {
            annotationTypeElementDocImpl = new AnnotationTypeElementDocImpl(this, methodSymbol, treePath);
            this.methodMap.put(methodSymbol, annotationTypeElementDocImpl);
        }
    }

    public AnnotationTypeElementDocImpl getAnnotationTypeElementDoc(Symbol.MethodSymbol methodSymbol) {
        AnnotationTypeElementDocImpl annotationTypeElementDocImpl = (AnnotationTypeElementDocImpl)this.methodMap.get(methodSymbol);
        if (annotationTypeElementDocImpl != null) {
            return annotationTypeElementDocImpl;
        }
        annotationTypeElementDocImpl = new AnnotationTypeElementDocImpl(this, methodSymbol);
        this.methodMap.put(methodSymbol, annotationTypeElementDocImpl);
        return annotationTypeElementDocImpl;
    }

    ParameterizedTypeImpl getParameterizedType(Type.ClassType classType) {
        return new ParameterizedTypeImpl(this, classType);
    }

    TreePath getTreePath(JCTree.JCCompilationUnit jCCompilationUnit) {
        TreePath treePath = this.treePaths.get(jCCompilationUnit);
        if (treePath == null) {
            treePath = new TreePath(jCCompilationUnit);
            this.treePaths.put(jCCompilationUnit, treePath);
        }
        return treePath;
    }

    TreePath getTreePath(JCTree.JCCompilationUnit jCCompilationUnit, JCTree.JCClassDecl jCClassDecl) {
        TreePath treePath = this.treePaths.get(jCClassDecl);
        if (treePath == null) {
            treePath = new TreePath(this.getTreePath(jCCompilationUnit), jCClassDecl);
            this.treePaths.put(jCClassDecl, treePath);
        }
        return treePath;
    }

    TreePath getTreePath(JCTree.JCCompilationUnit jCCompilationUnit, JCTree.JCClassDecl jCClassDecl, JCTree jCTree) {
        return new TreePath(this.getTreePath(jCCompilationUnit, jCClassDecl), jCTree);
    }

    public void setEncoding(String string) {
        this.encoding = string;
    }

    public String getEncoding() {
        return this.encoding;
    }

    static int translateModifiers(long l) {
        int n = 0;
        if ((l & 0x400L) != 0L) {
            n |= 0x400;
        }
        if ((l & 0x10L) != 0L) {
            n |= 0x10;
        }
        if ((l & 0x200L) != 0L) {
            n |= 0x200;
        }
        if ((l & 0x100L) != 0L) {
            n |= 0x100;
        }
        if ((l & 2L) != 0L) {
            n |= 2;
        }
        if ((l & 4L) != 0L) {
            n |= 4;
        }
        if ((l & 1L) != 0L) {
            n |= 1;
        }
        if ((l & 8L) != 0L) {
            n |= 8;
        }
        if ((l & 0x20L) != 0L) {
            n |= 0x20;
        }
        if ((l & 0x80L) != 0L) {
            n |= 0x80;
        }
        if ((l & 0x40L) != 0L) {
            n |= 0x40;
        }
        return n;
    }

    void initDoclint(Collection<String> collection, Collection<String> collection2) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String charSequence2 : collection) {
            arrayList.add(charSequence2 == null ? "-Xmsgs" : "-Xmsgs:" + charSequence2);
        }
        if (arrayList.isEmpty()) {
            arrayList.add("-Xmsgs");
        } else if (arrayList.size() == 1 && ((String)arrayList.get(0)).equals("-Xmsgs:none")) {
            return;
        }
        Object object = "";
        StringBuilder stringBuilder = new StringBuilder();
        for (String string : collection2) {
            stringBuilder.append((String)object);
            stringBuilder.append(string);
            object = ",";
        }
        arrayList.add("-XcustomTags:" + stringBuilder.toString());
        JavacTask javacTask = BasicJavacTask.instance(this.context);
        this.doclint = new DocLint();
        arrayList.add("-XimplicitHeaders:2");
        this.doclint.init(javacTask, arrayList.toArray(new String[arrayList.size()]), false);
    }

    JavaScriptScanner initJavaScriptScanner(boolean bl) {
        this.javaScriptScanner = bl ? null : new JavaScriptScanner();
        return this.javaScriptScanner;
    }

    boolean showTagMessages() {
        return this.doclint == null;
    }
}

