/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.AttributeEntry;
import com.sun.tools.corba.se.idl.ConstEntry;
import com.sun.tools.corba.se.idl.EnumEntry;
import com.sun.tools.corba.se.idl.ExceptionEntry;
import com.sun.tools.corba.se.idl.ForwardEntry;
import com.sun.tools.corba.se.idl.ForwardValueEntry;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.IncludeEntry;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.MethodEntry;
import com.sun.tools.corba.se.idl.ModuleEntry;
import com.sun.tools.corba.se.idl.NativeEntry;
import com.sun.tools.corba.se.idl.ParameterEntry;
import com.sun.tools.corba.se.idl.PragmaEntry;
import com.sun.tools.corba.se.idl.PrimitiveEntry;
import com.sun.tools.corba.se.idl.SequenceEntry;
import com.sun.tools.corba.se.idl.StringEntry;
import com.sun.tools.corba.se.idl.StructEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.TypedefEntry;
import com.sun.tools.corba.se.idl.UnionEntry;
import com.sun.tools.corba.se.idl.ValueBoxEntry;
import com.sun.tools.corba.se.idl.ValueEntry;

public interface SymtabFactory {
    public AttributeEntry attributeEntry();

    public AttributeEntry attributeEntry(InterfaceEntry var1, IDLID var2);

    public ConstEntry constEntry();

    public ConstEntry constEntry(SymtabEntry var1, IDLID var2);

    public NativeEntry nativeEntry();

    public NativeEntry nativeEntry(SymtabEntry var1, IDLID var2);

    public EnumEntry enumEntry();

    public EnumEntry enumEntry(SymtabEntry var1, IDLID var2);

    public ExceptionEntry exceptionEntry();

    public ExceptionEntry exceptionEntry(SymtabEntry var1, IDLID var2);

    public ForwardEntry forwardEntry();

    public ForwardEntry forwardEntry(ModuleEntry var1, IDLID var2);

    public ForwardValueEntry forwardValueEntry();

    public ForwardValueEntry forwardValueEntry(ModuleEntry var1, IDLID var2);

    public IncludeEntry includeEntry();

    public IncludeEntry includeEntry(SymtabEntry var1);

    public InterfaceEntry interfaceEntry();

    public InterfaceEntry interfaceEntry(ModuleEntry var1, IDLID var2);

    public ValueEntry valueEntry();

    public ValueEntry valueEntry(ModuleEntry var1, IDLID var2);

    public ValueBoxEntry valueBoxEntry();

    public ValueBoxEntry valueBoxEntry(ModuleEntry var1, IDLID var2);

    public MethodEntry methodEntry();

    public MethodEntry methodEntry(InterfaceEntry var1, IDLID var2);

    public ModuleEntry moduleEntry();

    public ModuleEntry moduleEntry(ModuleEntry var1, IDLID var2);

    public ParameterEntry parameterEntry();

    public ParameterEntry parameterEntry(MethodEntry var1, IDLID var2);

    public PragmaEntry pragmaEntry();

    public PragmaEntry pragmaEntry(SymtabEntry var1);

    public PrimitiveEntry primitiveEntry();

    public PrimitiveEntry primitiveEntry(String var1);

    public SequenceEntry sequenceEntry();

    public SequenceEntry sequenceEntry(SymtabEntry var1, IDLID var2);

    public StringEntry stringEntry();

    public StructEntry structEntry();

    public StructEntry structEntry(SymtabEntry var1, IDLID var2);

    public TypedefEntry typedefEntry();

    public TypedefEntry typedefEntry(SymtabEntry var1, IDLID var2);

    public UnionEntry unionEntry();

    public UnionEntry unionEntry(SymtabEntry var1, IDLID var2);
}

