/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.relaxng;

import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JPackage;
import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CClassInfoParent;
import com.sun.tools.internal.xjc.model.CEnumConstant;
import com.sun.tools.internal.xjc.model.CEnumLeafInfo;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.model.CTypeInfo;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.reader.relaxng.ContentModelBinder;
import com.sun.tools.internal.xjc.reader.relaxng.DatatypeLib;
import com.sun.tools.internal.xjc.reader.relaxng.DefineFinder;
import com.sun.tools.internal.xjc.reader.relaxng.TypeUseBinder;
import com.sun.xml.internal.bind.api.impl.NameConverter;
import com.sun.xml.internal.rngom.digested.DChoicePattern;
import com.sun.xml.internal.rngom.digested.DDefine;
import com.sun.xml.internal.rngom.digested.DElementPattern;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternWalker;
import com.sun.xml.internal.rngom.digested.DRefPattern;
import com.sun.xml.internal.rngom.digested.DValuePattern;
import com.sun.xml.internal.rngom.nc.NameClass;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.xml.namespace.QName;

public final class RELAXNGCompiler {
    final DPattern grammar;
    final Set<DDefine> defs;
    final Options opts;
    final Model model;
    final JPackage pkg;
    final Map<String, DatatypeLib> datatypes = new HashMap<String, DatatypeLib>();
    final Map<DPattern, CTypeInfo[]> classes = new HashMap<DPattern, CTypeInfo[]>();
    final Map<CClassInfo, DPattern> bindQueue = new HashMap<CClassInfo, DPattern>();
    final TypeUseBinder typeUseBinder = new TypeUseBinder(this);

    public static Model build(DPattern grammar, JCodeModel codeModel, Options opts) {
        RELAXNGCompiler compiler2 = new RELAXNGCompiler(grammar, codeModel, opts);
        compiler2.compile();
        return compiler2.model;
    }

    public RELAXNGCompiler(DPattern grammar, JCodeModel codeModel, Options opts) {
        this.grammar = grammar;
        this.opts = opts;
        this.model = new Model(opts, codeModel, NameConverter.smart, opts.classNameAllocator, null);
        this.datatypes.put("", DatatypeLib.BUILTIN);
        this.datatypes.put("http://www.w3.org/2001/XMLSchema-datatypes", DatatypeLib.XMLSCHEMA);
        DefineFinder deff = new DefineFinder();
        grammar.accept(deff);
        this.defs = deff.defs;
        this.pkg = opts.defaultPackage2 != null ? codeModel._package(opts.defaultPackage2) : (opts.defaultPackage != null ? codeModel._package(opts.defaultPackage) : codeModel.rootPackage());
    }

    private void compile() {
        this.promoteElementDefsToClasses();
        this.promoteTypeSafeEnums();
        this.promoteTypePatternsToClasses();
        for (Map.Entry<CClassInfo, DPattern> e : this.bindQueue.entrySet()) {
            this.bindContentModel(e.getKey(), e.getValue());
        }
    }

    private void bindContentModel(CClassInfo clazz, DPattern pattern) {
        pattern.accept(new ContentModelBinder(this, clazz));
    }

    private void promoteTypeSafeEnums() {
        ArrayList<CEnumConstant> members = new ArrayList<CEnumConstant>();
        block0: for (DDefine def : this.defs) {
            TypeUse use;
            DPattern p = def.getPattern();
            if (!(p instanceof DChoicePattern)) continue;
            DChoicePattern cp = (DChoicePattern)p;
            members.clear();
            DValuePattern vp = null;
            for (DPattern child : cp) {
                if (!(child instanceof DValuePattern)) continue block0;
                DValuePattern c = (DValuePattern)child;
                if (vp == null) {
                    vp = c;
                } else if (!vp.getDatatypeLibrary().equals(c.getDatatypeLibrary()) || !vp.getType().equals(c.getType())) continue block0;
                members.add(new CEnumConstant(this.model.getNameConverter().toConstantName(c.getValue()), null, c.getValue(), null, null, c.getLocation()));
            }
            if (members.isEmpty()) continue;
            CNonElement base = CBuiltinLeafInfo.STRING;
            DatatypeLib lib = this.datatypes.get(vp.getNs());
            if (lib != null && (use = lib.get(vp.getType())) instanceof CNonElement) {
                base = (CNonElement)use;
            }
            CEnumLeafInfo xducer = new CEnumLeafInfo(this.model, null, new CClassInfoParent.Package(this.pkg), def.getName(), base, new ArrayList<CEnumConstant>(members), null, null, cp.getLocation());
            this.classes.put(cp, new CTypeInfo[]{xducer});
        }
    }

    private void promoteElementDefsToClasses() {
        for (DDefine def : this.defs) {
            DPattern p = def.getPattern();
            if (!(p instanceof DElementPattern)) continue;
            DElementPattern ep = (DElementPattern)p;
            this.mapToClass(ep);
        }
        this.grammar.accept(new DPatternWalker(){

            @Override
            public Void onRef(DRefPattern p) {
                return null;
            }

            @Override
            public Void onElement(DElementPattern p) {
                RELAXNGCompiler.this.mapToClass(p);
                return null;
            }
        });
    }

    private void mapToClass(DElementPattern p) {
        NameClass nc = p.getName();
        if (nc.isOpen()) {
            return;
        }
        Set<QName> names = nc.listNames();
        CClassInfo[] types = new CClassInfo[names.size()];
        int i = 0;
        for (QName n : names) {
            String name = this.model.getNameConverter().toClassName(n.getLocalPart());
            int n2 = i++;
            CClassInfo cClassInfo = new CClassInfo(this.model, this.pkg, name, p.getLocation(), null, n, null, null);
            types[n2] = cClassInfo;
            this.bindQueue.put(cClassInfo, p.getChild());
        }
        this.classes.put(p, types);
    }

    private void promoteTypePatternsToClasses() {
    }
}

