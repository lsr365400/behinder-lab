/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal.fmt;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JPackage;
import com.sun.codemodel.internal.JResourceFile;
import com.sun.codemodel.internal.JTypeVar;
import com.sun.codemodel.internal.fmt.SecureLoader;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.URL;
import java.text.ParseException;
import java.util.Iterator;
import java.util.List;

public final class JStaticJavaFile
extends JResourceFile {
    private final JPackage pkg;
    private final String className;
    private final URL source;
    private final JStaticClass clazz;
    private final LineFilter filter;

    public JStaticJavaFile(JPackage _pkg, String className, String _resourceName) {
        this(_pkg, className, SecureLoader.getClassClassLoader(JStaticJavaFile.class).getResource(_resourceName), null);
    }

    public JStaticJavaFile(JPackage _pkg, String _className, URL _source, LineFilter _filter) {
        super(_className + ".java");
        if (_source == null) {
            throw new NullPointerException();
        }
        this.pkg = _pkg;
        this.clazz = new JStaticClass();
        this.className = _className;
        this.source = _source;
        this.filter = _filter;
    }

    public final JClass getJClass() {
        return this.clazz;
    }

    @Override
    protected boolean isResource() {
        return false;
    }

    @Override
    protected void build(OutputStream os) throws IOException {
        InputStream is = this.source.openStream();
        BufferedReader r = new BufferedReader(new InputStreamReader(is));
        PrintWriter w = new PrintWriter(new BufferedWriter(new OutputStreamWriter(os)));
        LineFilter filter = this.createLineFilter();
        int lineNumber = 1;
        try {
            String line;
            while ((line = r.readLine()) != null) {
                if ((line = filter.process(line)) != null) {
                    w.println(line);
                }
                ++lineNumber;
            }
        } catch (ParseException e) {
            throw new IOException("unable to process " + this.source + " line:" + lineNumber + "\n" + e.getMessage());
        }
        w.close();
        r.close();
    }

    private LineFilter createLineFilter() {
        LineFilter f = new LineFilter(){

            @Override
            public String process(String line) {
                if (!line.startsWith("package ")) {
                    return line;
                }
                if (JStaticJavaFile.this.pkg.isUnnamed()) {
                    return null;
                }
                return "package " + JStaticJavaFile.this.pkg.name() + ";";
            }
        };
        if (this.filter != null) {
            return new ChainFilter(this.filter, f);
        }
        return f;
    }

    public static final class ChainFilter
    implements LineFilter {
        private final LineFilter first;
        private final LineFilter second;

        public ChainFilter(LineFilter first, LineFilter second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public String process(String line) throws ParseException {
            if ((line = this.first.process(line)) == null) {
                return null;
            }
            return this.second.process(line);
        }
    }

    private class JStaticClass
    extends JClass {
        private final JTypeVar[] typeParams;

        JStaticClass() {
            super(JStaticJavaFile.this.pkg.owner());
            this.typeParams = new JTypeVar[0];
        }

        @Override
        public String name() {
            return JStaticJavaFile.this.className;
        }

        @Override
        public String fullName() {
            if (JStaticJavaFile.this.pkg.isUnnamed()) {
                return JStaticJavaFile.this.className;
            }
            return JStaticJavaFile.this.pkg.name() + '.' + JStaticJavaFile.this.className;
        }

        @Override
        public JPackage _package() {
            return JStaticJavaFile.this.pkg;
        }

        @Override
        public JClass _extends() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<JClass> _implements() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isInterface() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isAbstract() {
            throw new UnsupportedOperationException();
        }

        @Override
        public JTypeVar[] typeParams() {
            return this.typeParams;
        }

        @Override
        protected JClass substituteParams(JTypeVar[] variables, List<JClass> bindings) {
            return this;
        }
    }

    public static interface LineFilter {
        public String process(String var1) throws ParseException;
    }
}

