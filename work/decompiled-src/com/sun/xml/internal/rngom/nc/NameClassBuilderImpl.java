/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.nc;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.CommentList;
import com.sun.xml.internal.rngom.ast.builder.NameClassBuilder;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedElementAnnotation;
import com.sun.xml.internal.rngom.nc.AnyNameExceptNameClass;
import com.sun.xml.internal.rngom.nc.ChoiceNameClass;
import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NsNameClass;
import com.sun.xml.internal.rngom.nc.NsNameExceptNameClass;
import com.sun.xml.internal.rngom.nc.SimpleNameClass;
import java.util.List;

public class NameClassBuilderImpl<E extends ParsedElementAnnotation, L extends Location, A extends Annotations<E, L, CL>, CL extends CommentList<L>>
implements NameClassBuilder<NameClass, E, L, A, CL> {
    @Override
    public NameClass makeChoice(List<NameClass> nameClasses, L loc, A anno) {
        NameClass result = nameClasses.get(0);
        for (int i = 1; i < nameClasses.size(); ++i) {
            result = new ChoiceNameClass(result, nameClasses.get(i));
        }
        return result;
    }

    @Override
    public NameClass makeName(String ns, String localName, String prefix, L loc, A anno) {
        if (prefix == null) {
            return new SimpleNameClass(ns, localName);
        }
        return new SimpleNameClass(ns, localName, prefix);
    }

    @Override
    public NameClass makeNsName(String ns, L loc, A anno) {
        return new NsNameClass(ns);
    }

    @Override
    public NameClass makeNsName(String ns, NameClass except, L loc, A anno) {
        return new NsNameExceptNameClass(ns, except);
    }

    @Override
    public NameClass makeAnyName(L loc, A anno) {
        return NameClass.ANY;
    }

    @Override
    public NameClass makeAnyName(NameClass except, L loc, A anno) {
        return new AnyNameExceptNameClass(except);
    }

    @Override
    public NameClass makeErrorNameClass() {
        return NameClass.NULL;
    }

    @Override
    public NameClass annotate(NameClass nc, A anno) throws BuildException {
        return nc;
    }

    @Override
    public NameClass annotateAfter(NameClass nc, E e) throws BuildException {
        return nc;
    }

    @Override
    public NameClass commentAfter(NameClass nc, CL comments) throws BuildException {
        return nc;
    }
}

