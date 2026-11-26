/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.AttributeGen;
import com.sun.tools.corba.se.idl.ExceptionGen;
import com.sun.tools.corba.se.idl.ForwardGen;
import com.sun.tools.corba.se.idl.ForwardValueGen;
import com.sun.tools.corba.se.idl.IncludeGen;
import com.sun.tools.corba.se.idl.MethodGen;
import com.sun.tools.corba.se.idl.NativeGen;
import com.sun.tools.corba.se.idl.ParameterGen;
import com.sun.tools.corba.se.idl.PragmaGen;
import com.sun.tools.corba.se.idl.PrimitiveGen;
import com.sun.tools.corba.se.idl.StringGen;
import com.sun.tools.corba.se.idl.StructGen;
import com.sun.tools.corba.se.idl.ValueGen;
import com.sun.tools.corba.se.idl.toJavaPortable.AttributeGen24;
import com.sun.tools.corba.se.idl.toJavaPortable.ConstGen;
import com.sun.tools.corba.se.idl.toJavaPortable.EnumGen;
import com.sun.tools.corba.se.idl.toJavaPortable.InterfaceGen;
import com.sun.tools.corba.se.idl.toJavaPortable.MethodGen24;
import com.sun.tools.corba.se.idl.toJavaPortable.ModuleGen;
import com.sun.tools.corba.se.idl.toJavaPortable.SequenceGen;
import com.sun.tools.corba.se.idl.toJavaPortable.TypedefGen;
import com.sun.tools.corba.se.idl.toJavaPortable.UnionGen;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import com.sun.tools.corba.se.idl.toJavaPortable.ValueBoxGen;
import com.sun.tools.corba.se.idl.toJavaPortable.ValueBoxGen24;
import com.sun.tools.corba.se.idl.toJavaPortable.ValueGen24;

public class GenFactory
implements com.sun.tools.corba.se.idl.GenFactory {
    @Override
    public AttributeGen createAttributeGen() {
        if (Util.corbaLevel(2.4f, 99.0f)) {
            return new AttributeGen24();
        }
        return new com.sun.tools.corba.se.idl.toJavaPortable.AttributeGen();
    }

    @Override
    public com.sun.tools.corba.se.idl.ConstGen createConstGen() {
        return new ConstGen();
    }

    @Override
    public NativeGen createNativeGen() {
        return new com.sun.tools.corba.se.idl.toJavaPortable.NativeGen();
    }

    @Override
    public com.sun.tools.corba.se.idl.EnumGen createEnumGen() {
        return new EnumGen();
    }

    @Override
    public ExceptionGen createExceptionGen() {
        return new com.sun.tools.corba.se.idl.toJavaPortable.ExceptionGen();
    }

    @Override
    public ForwardGen createForwardGen() {
        return null;
    }

    @Override
    public ForwardValueGen createForwardValueGen() {
        return null;
    }

    @Override
    public IncludeGen createIncludeGen() {
        return null;
    }

    @Override
    public com.sun.tools.corba.se.idl.InterfaceGen createInterfaceGen() {
        return new InterfaceGen();
    }

    @Override
    public ValueGen createValueGen() {
        if (Util.corbaLevel(2.4f, 99.0f)) {
            return new ValueGen24();
        }
        return new com.sun.tools.corba.se.idl.toJavaPortable.ValueGen();
    }

    @Override
    public com.sun.tools.corba.se.idl.ValueBoxGen createValueBoxGen() {
        if (Util.corbaLevel(2.4f, 99.0f)) {
            return new ValueBoxGen24();
        }
        return new ValueBoxGen();
    }

    @Override
    public MethodGen createMethodGen() {
        if (Util.corbaLevel(2.4f, 99.0f)) {
            return new MethodGen24();
        }
        return new com.sun.tools.corba.se.idl.toJavaPortable.MethodGen();
    }

    @Override
    public com.sun.tools.corba.se.idl.ModuleGen createModuleGen() {
        return new ModuleGen();
    }

    @Override
    public ParameterGen createParameterGen() {
        return null;
    }

    @Override
    public PragmaGen createPragmaGen() {
        return null;
    }

    @Override
    public PrimitiveGen createPrimitiveGen() {
        return new com.sun.tools.corba.se.idl.toJavaPortable.PrimitiveGen();
    }

    @Override
    public com.sun.tools.corba.se.idl.SequenceGen createSequenceGen() {
        return new SequenceGen();
    }

    @Override
    public StringGen createStringGen() {
        return new com.sun.tools.corba.se.idl.toJavaPortable.StringGen();
    }

    @Override
    public StructGen createStructGen() {
        return new com.sun.tools.corba.se.idl.toJavaPortable.StructGen();
    }

    @Override
    public com.sun.tools.corba.se.idl.TypedefGen createTypedefGen() {
        return new TypedefGen();
    }

    @Override
    public com.sun.tools.corba.se.idl.UnionGen createUnionGen() {
        return new UnionGen();
    }
}

