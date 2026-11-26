/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.bean;

import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JPackage;
import com.sun.tools.internal.xjc.generator.bean.BeanGenerator;
import com.sun.tools.internal.xjc.generator.bean.ClassOutlineImpl;
import com.sun.tools.internal.xjc.generator.bean.ObjectFactoryGenerator;
import com.sun.tools.internal.xjc.generator.bean.PrivateObjectFactoryGenerator;
import com.sun.tools.internal.xjc.generator.bean.PublicObjectFactoryGenerator;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.model.Model;

public final class DualObjectFactoryGenerator
extends ObjectFactoryGenerator {
    public final ObjectFactoryGenerator publicOFG;
    public final ObjectFactoryGenerator privateOFG;

    DualObjectFactoryGenerator(BeanGenerator outline, Model model, JPackage targetPackage) {
        this.publicOFG = new PublicObjectFactoryGenerator(outline, model, targetPackage);
        this.privateOFG = new PrivateObjectFactoryGenerator(outline, model, targetPackage);
        this.publicOFG.getObjectFactory().field(28, Void.class, "_useJAXBProperties", JExpr._null());
    }

    @Override
    void populate(CElementInfo ei) {
        this.publicOFG.populate(ei);
        this.privateOFG.populate(ei);
    }

    @Override
    void populate(ClassOutlineImpl cc) {
        this.publicOFG.populate(cc);
        this.privateOFG.populate(cc);
    }

    @Override
    public JDefinedClass getObjectFactory() {
        return this.privateOFG.getObjectFactory();
    }
}

