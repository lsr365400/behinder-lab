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
import com.sun.tools.corba.se.idl.SymtabFactory;
import com.sun.tools.corba.se.idl.TypedefEntry;
import com.sun.tools.corba.se.idl.UnionEntry;
import com.sun.tools.corba.se.idl.ValueBoxEntry;
import com.sun.tools.corba.se.idl.ValueEntry;

public class DefaultSymtabFactory
implements SymtabFactory {
    @Override
    public AttributeEntry attributeEntry() {
        return new AttributeEntry();
    }

    @Override
    public AttributeEntry attributeEntry(InterfaceEntry interfaceEntry, IDLID iDLID) {
        return new AttributeEntry(interfaceEntry, iDLID);
    }

    @Override
    public ConstEntry constEntry() {
        return new ConstEntry();
    }

    @Override
    public ConstEntry constEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        return new ConstEntry(symtabEntry, iDLID);
    }

    @Override
    public NativeEntry nativeEntry() {
        return new NativeEntry();
    }

    @Override
    public NativeEntry nativeEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        return new NativeEntry(symtabEntry, iDLID);
    }

    @Override
    public EnumEntry enumEntry() {
        return new EnumEntry();
    }

    @Override
    public EnumEntry enumEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        return new EnumEntry(symtabEntry, iDLID);
    }

    @Override
    public ExceptionEntry exceptionEntry() {
        return new ExceptionEntry();
    }

    @Override
    public ExceptionEntry exceptionEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        return new ExceptionEntry(symtabEntry, iDLID);
    }

    @Override
    public ForwardEntry forwardEntry() {
        return new ForwardEntry();
    }

    @Override
    public ForwardEntry forwardEntry(ModuleEntry moduleEntry, IDLID iDLID) {
        return new ForwardEntry(moduleEntry, iDLID);
    }

    @Override
    public ForwardValueEntry forwardValueEntry() {
        return new ForwardValueEntry();
    }

    @Override
    public ForwardValueEntry forwardValueEntry(ModuleEntry moduleEntry, IDLID iDLID) {
        return new ForwardValueEntry(moduleEntry, iDLID);
    }

    @Override
    public IncludeEntry includeEntry() {
        return new IncludeEntry();
    }

    @Override
    public IncludeEntry includeEntry(SymtabEntry symtabEntry) {
        return new IncludeEntry(symtabEntry);
    }

    @Override
    public InterfaceEntry interfaceEntry() {
        return new InterfaceEntry();
    }

    @Override
    public InterfaceEntry interfaceEntry(ModuleEntry moduleEntry, IDLID iDLID) {
        return new InterfaceEntry(moduleEntry, iDLID);
    }

    @Override
    public ValueEntry valueEntry() {
        return new ValueEntry();
    }

    @Override
    public ValueEntry valueEntry(ModuleEntry moduleEntry, IDLID iDLID) {
        return new ValueEntry(moduleEntry, iDLID);
    }

    @Override
    public ValueBoxEntry valueBoxEntry() {
        return new ValueBoxEntry();
    }

    @Override
    public ValueBoxEntry valueBoxEntry(ModuleEntry moduleEntry, IDLID iDLID) {
        return new ValueBoxEntry(moduleEntry, iDLID);
    }

    @Override
    public MethodEntry methodEntry() {
        return new MethodEntry();
    }

    @Override
    public MethodEntry methodEntry(InterfaceEntry interfaceEntry, IDLID iDLID) {
        return new MethodEntry(interfaceEntry, iDLID);
    }

    @Override
    public ModuleEntry moduleEntry() {
        return new ModuleEntry();
    }

    @Override
    public ModuleEntry moduleEntry(ModuleEntry moduleEntry, IDLID iDLID) {
        return new ModuleEntry(moduleEntry, iDLID);
    }

    @Override
    public ParameterEntry parameterEntry() {
        return new ParameterEntry();
    }

    @Override
    public ParameterEntry parameterEntry(MethodEntry methodEntry, IDLID iDLID) {
        return new ParameterEntry(methodEntry, iDLID);
    }

    @Override
    public PragmaEntry pragmaEntry() {
        return new PragmaEntry();
    }

    @Override
    public PragmaEntry pragmaEntry(SymtabEntry symtabEntry) {
        return new PragmaEntry(symtabEntry);
    }

    @Override
    public PrimitiveEntry primitiveEntry() {
        return new PrimitiveEntry();
    }

    @Override
    public PrimitiveEntry primitiveEntry(String string) {
        return new PrimitiveEntry(string);
    }

    @Override
    public SequenceEntry sequenceEntry() {
        return new SequenceEntry();
    }

    @Override
    public SequenceEntry sequenceEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        return new SequenceEntry(symtabEntry, iDLID);
    }

    @Override
    public StringEntry stringEntry() {
        return new StringEntry();
    }

    @Override
    public StructEntry structEntry() {
        return new StructEntry();
    }

    @Override
    public StructEntry structEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        return new StructEntry(symtabEntry, iDLID);
    }

    @Override
    public TypedefEntry typedefEntry() {
        return new TypedefEntry();
    }

    @Override
    public TypedefEntry typedefEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        return new TypedefEntry(symtabEntry, iDLID);
    }

    @Override
    public UnionEntry unionEntry() {
        return new UnionEntry();
    }

    @Override
    public UnionEntry unionEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        return new UnionEntry(symtabEntry, iDLID);
    }
}

