/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.bean.field;

import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JExpr;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JMethod;
import com.sun.codemodel.internal.JPrimitiveType;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.JVar;
import com.sun.tools.internal.xjc.generator.bean.ClassOutlineImpl;
import com.sun.tools.internal.xjc.generator.bean.MethodWriter;
import com.sun.tools.internal.xjc.generator.bean.field.AbstractFieldWithVar;
import com.sun.tools.internal.xjc.generator.bean.field.Messages;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.FieldAccessor;
import com.sun.xml.internal.bind.api.impl.NameConverter;

public class UnboxedField
extends AbstractFieldWithVar {
    private final JPrimitiveType ptype;

    protected UnboxedField(ClassOutlineImpl outline, CPropertyInfo prop) {
        super(outline, prop);
        assert (this.implType == this.exposedType);
        this.ptype = (JPrimitiveType)this.implType;
        assert (this.ptype != null);
        this.createField();
        MethodWriter writer = outline.createMethodWriter();
        NameConverter nc = outline.parent().getModel().getNameConverter();
        JMethod $get = writer.declareMethod(this.ptype, this.getGetterMethod());
        String javadoc2 = prop.javadoc;
        if (javadoc2.length() == 0) {
            javadoc2 = Messages.DEFAULT_GETTER_JAVADOC.format(nc.toVariableName(prop.getName(true)));
        }
        writer.javadoc().append(javadoc2);
        $get.body()._return(this.ref());
        JMethod $set = writer.declareMethod(this.codeModel.VOID, "set" + prop.getName(true));
        JVar $value = writer.addParameter(this.ptype, "value");
        JBlock body = $set.body();
        body.assign(JExpr._this().ref(this.ref()), $value);
        writer.javadoc().append(Messages.DEFAULT_SETTER_JAVADOC.format(nc.toVariableName(prop.getName(true))));
    }

    @Override
    protected JType getType(Aspect aspect) {
        return super.getType(aspect).boxify().getPrimitiveType();
    }

    @Override
    protected JType getFieldType() {
        return this.ptype;
    }

    @Override
    public FieldAccessor create(JExpression targetObject) {
        return new AbstractFieldWithVar.Accessor(targetObject){

            @Override
            public void unsetValues(JBlock body) {
            }

            @Override
            public JExpression hasSetValue() {
                return JExpr.TRUE;
            }
        };
    }
}

