/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.modeler.annotation;

import com.sun.tools.internal.ws.processor.modeler.annotation.TypeModeler;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.NoType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.SimpleTypeVisitor6;
import javax.lang.model.util.Types;

public class MakeSafeTypeVisitor
extends SimpleTypeVisitor6<TypeMirror, Types> {
    TypeElement collectionType;
    TypeElement mapType;

    public MakeSafeTypeVisitor(ProcessingEnvironment processingEnvironment) {
        this.collectionType = processingEnvironment.getElementUtils().getTypeElement(Collection.class.getName());
        this.mapType = processingEnvironment.getElementUtils().getTypeElement(Map.class.getName());
    }

    @Override
    public TypeMirror visitDeclared(DeclaredType t2, Types types) {
        if (TypeModeler.isSubElement((TypeElement)t2.asElement(), this.collectionType) || TypeModeler.isSubElement((TypeElement)t2.asElement(), this.mapType)) {
            List<? extends TypeMirror> args2 = t2.getTypeArguments();
            TypeMirror[] safeArgs = new TypeMirror[args2.size()];
            int i = 0;
            for (TypeMirror typeMirror : args2) {
                safeArgs[i++] = (TypeMirror)this.visit(typeMirror, types);
            }
            return types.getDeclaredType((TypeElement)t2.asElement(), safeArgs);
        }
        return types.erasure(t2);
    }

    @Override
    public TypeMirror visitNoType(NoType type, Types types) {
        return type;
    }

    @Override
    protected TypeMirror defaultAction(TypeMirror e, Types types) {
        return types.erasure(e);
    }
}

