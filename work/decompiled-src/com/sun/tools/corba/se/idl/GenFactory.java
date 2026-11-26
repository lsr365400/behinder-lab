/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.AttributeGen;
import com.sun.tools.corba.se.idl.ConstGen;
import com.sun.tools.corba.se.idl.EnumGen;
import com.sun.tools.corba.se.idl.ExceptionGen;
import com.sun.tools.corba.se.idl.ForwardGen;
import com.sun.tools.corba.se.idl.ForwardValueGen;
import com.sun.tools.corba.se.idl.IncludeGen;
import com.sun.tools.corba.se.idl.InterfaceGen;
import com.sun.tools.corba.se.idl.MethodGen;
import com.sun.tools.corba.se.idl.ModuleGen;
import com.sun.tools.corba.se.idl.NativeGen;
import com.sun.tools.corba.se.idl.ParameterGen;
import com.sun.tools.corba.se.idl.PragmaGen;
import com.sun.tools.corba.se.idl.PrimitiveGen;
import com.sun.tools.corba.se.idl.SequenceGen;
import com.sun.tools.corba.se.idl.StringGen;
import com.sun.tools.corba.se.idl.StructGen;
import com.sun.tools.corba.se.idl.TypedefGen;
import com.sun.tools.corba.se.idl.UnionGen;
import com.sun.tools.corba.se.idl.ValueBoxGen;
import com.sun.tools.corba.se.idl.ValueGen;

public interface GenFactory {
    public AttributeGen createAttributeGen();

    public ConstGen createConstGen();

    public EnumGen createEnumGen();

    public ExceptionGen createExceptionGen();

    public ForwardGen createForwardGen();

    public ForwardValueGen createForwardValueGen();

    public IncludeGen createIncludeGen();

    public InterfaceGen createInterfaceGen();

    public ValueGen createValueGen();

    public ValueBoxGen createValueBoxGen();

    public MethodGen createMethodGen();

    public ModuleGen createModuleGen();

    public NativeGen createNativeGen();

    public ParameterGen createParameterGen();

    public PragmaGen createPragmaGen();

    public PrimitiveGen createPrimitiveGen();

    public SequenceGen createSequenceGen();

    public StringGen createStringGen();

    public StructGen createStructGen();

    public TypedefGen createTypedefGen();

    public UnionGen createUnionGen();
}

