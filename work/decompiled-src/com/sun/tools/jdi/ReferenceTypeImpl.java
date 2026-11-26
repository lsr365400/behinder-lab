/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.ClassLoaderReference;
import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.ClassObjectReference;
import com.sun.jdi.Field;
import com.sun.jdi.InterfaceType;
import com.sun.jdi.InternalException;
import com.sun.jdi.Location;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.Type;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.ClassLoaderReferenceImpl;
import com.sun.tools.jdi.FieldImpl;
import com.sun.tools.jdi.InterfaceTypeImpl;
import com.sun.tools.jdi.JDWP;
import com.sun.tools.jdi.JDWPException;
import com.sun.tools.jdi.MethodImpl;
import com.sun.tools.jdi.ObsoleteMethodImpl;
import com.sun.tools.jdi.SDE;
import com.sun.tools.jdi.TypeImpl;
import com.sun.tools.jdi.ValueImpl;
import com.sun.tools.jdi.VirtualMachineImpl;
import java.io.File;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class ReferenceTypeImpl
extends TypeImpl
implements ReferenceType {
    protected long ref;
    private String signature = null;
    private String genericSignature = null;
    private boolean genericSignatureGotten = false;
    private String baseSourceName = null;
    private String baseSourceDir = null;
    private String baseSourcePath = null;
    protected int modifiers = -1;
    private SoftReference<List<Field>> fieldsRef = null;
    private SoftReference<List<Method>> methodsRef = null;
    private SoftReference<SDE> sdeRef = null;
    private boolean isClassLoaderCached = false;
    private ClassLoaderReference classLoader = null;
    private ClassObjectReference classObject = null;
    private int status = 0;
    private boolean isPrepared = false;
    private boolean versionNumberGotten = false;
    private int majorVersion;
    private int minorVersion;
    private boolean constantPoolInfoGotten = false;
    private int constanPoolCount;
    private byte[] constantPoolBytes;
    private SoftReference<byte[]> constantPoolBytesRef = null;
    private static final String ABSENT_BASE_SOURCE_NAME = "**ABSENT_BASE_SOURCE_NAME**";
    static final SDE NO_SDE_INFO_MARK = new SDE();
    private static final int INITIALIZED_OR_FAILED = 12;

    protected ReferenceTypeImpl(VirtualMachine virtualMachine, long l) {
        super(virtualMachine);
        this.ref = l;
        this.genericSignatureGotten = false;
    }

    void noticeRedefineClass() {
        this.baseSourceName = null;
        this.baseSourcePath = null;
        this.modifiers = -1;
        this.fieldsRef = null;
        this.methodsRef = null;
        this.sdeRef = null;
        this.versionNumberGotten = false;
        this.constantPoolInfoGotten = false;
    }

    Method getMethodMirror(long l) {
        if (l == 0L) {
            return new ObsoleteMethodImpl(this.vm, this);
        }
        for (MethodImpl methodImpl : this.methods()) {
            if (methodImpl.ref() != l) continue;
            return methodImpl;
        }
        throw new IllegalArgumentException("Invalid method id: " + l);
    }

    Field getFieldMirror(long l) {
        for (FieldImpl fieldImpl : this.fields()) {
            if (fieldImpl.ref() != l) continue;
            return fieldImpl;
        }
        throw new IllegalArgumentException("Invalid field id: " + l);
    }

    @Override
    public boolean equals(Object object) {
        if (object != null && object instanceof ReferenceTypeImpl) {
            ReferenceTypeImpl referenceTypeImpl = (ReferenceTypeImpl)object;
            return this.ref() == referenceTypeImpl.ref() && this.vm.equals(referenceTypeImpl.virtualMachine());
        }
        return false;
    }

    @Override
    public int hashCode() {
        return (int)this.ref();
    }

    @Override
    public int compareTo(ReferenceType referenceType) {
        ReferenceTypeImpl referenceTypeImpl = (ReferenceTypeImpl)referenceType;
        int n = this.name().compareTo(referenceTypeImpl.name());
        if (n == 0) {
            long l;
            long l2 = this.ref();
            n = l2 == (l = referenceTypeImpl.ref()) ? this.vm.sequenceNumber - ((VirtualMachineImpl)referenceTypeImpl.virtualMachine()).sequenceNumber : (l2 < l ? -1 : 1);
        }
        return n;
    }

    @Override
    public String signature() {
        if (this.signature == null) {
            if (this.vm.canGet1_5LanguageFeatures()) {
                this.genericSignature();
            } else {
                try {
                    this.signature = JDWP.ReferenceType.Signature.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).signature;
                } catch (JDWPException jDWPException) {
                    throw jDWPException.toJDIException();
                }
            }
        }
        return this.signature;
    }

    @Override
    public String genericSignature() {
        if (this.vm.canGet1_5LanguageFeatures() && !this.genericSignatureGotten) {
            JDWP.ReferenceType.SignatureWithGeneric signatureWithGeneric;
            try {
                signatureWithGeneric = JDWP.ReferenceType.SignatureWithGeneric.process(this.vm, this);
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
            this.signature = signatureWithGeneric.signature;
            this.setGenericSignature(signatureWithGeneric.genericSignature);
        }
        return this.genericSignature;
    }

    @Override
    public ClassLoaderReference classLoader() {
        if (!this.isClassLoaderCached) {
            try {
                this.classLoader = JDWP.ReferenceType.ClassLoader.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).classLoader;
                this.isClassLoaderCached = true;
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
        }
        return this.classLoader;
    }

    @Override
    public boolean isPublic() {
        if (this.modifiers == -1) {
            this.getModifiers();
        }
        return (this.modifiers & 1) > 0;
    }

    @Override
    public boolean isProtected() {
        if (this.modifiers == -1) {
            this.getModifiers();
        }
        return (this.modifiers & 4) > 0;
    }

    @Override
    public boolean isPrivate() {
        if (this.modifiers == -1) {
            this.getModifiers();
        }
        return (this.modifiers & 2) > 0;
    }

    @Override
    public boolean isPackagePrivate() {
        return !this.isPublic() && !this.isPrivate() && !this.isProtected();
    }

    @Override
    public boolean isAbstract() {
        if (this.modifiers == -1) {
            this.getModifiers();
        }
        return (this.modifiers & 0x400) > 0;
    }

    @Override
    public boolean isFinal() {
        if (this.modifiers == -1) {
            this.getModifiers();
        }
        return (this.modifiers & 0x10) > 0;
    }

    @Override
    public boolean isStatic() {
        if (this.modifiers == -1) {
            this.getModifiers();
        }
        return (this.modifiers & 8) > 0;
    }

    @Override
    public boolean isPrepared() {
        if (this.status == 0) {
            this.updateStatus();
        }
        return this.isPrepared;
    }

    @Override
    public boolean isVerified() {
        if ((this.status & 1) == 0) {
            this.updateStatus();
        }
        return (this.status & 1) != 0;
    }

    @Override
    public boolean isInitialized() {
        if ((this.status & 0xC) == 0) {
            this.updateStatus();
        }
        return (this.status & 4) != 0;
    }

    @Override
    public boolean failedToInitialize() {
        if ((this.status & 0xC) == 0) {
            this.updateStatus();
        }
        return (this.status & 8) != 0;
    }

    @Override
    public List<Field> fields() {
        List<Field> list;
        List<Field> list2 = list = this.fieldsRef == null ? null : this.fieldsRef.get();
        if (list == null) {
            if (this.vm.canGet1_5LanguageFeatures()) {
                JDWP.ReferenceType.FieldsWithGeneric.FieldInfo[] fieldInfoArray;
                try {
                    fieldInfoArray = JDWP.ReferenceType.FieldsWithGeneric.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).declared;
                } catch (JDWPException jDWPException) {
                    throw jDWPException.toJDIException();
                }
                list = new ArrayList<Field>(fieldInfoArray.length);
                for (int i = 0; i < fieldInfoArray.length; ++i) {
                    JDWP.ReferenceType.FieldsWithGeneric.FieldInfo fieldInfo = fieldInfoArray[i];
                    FieldImpl fieldImpl = new FieldImpl(this.vm, this, fieldInfo.fieldID, fieldInfo.name, fieldInfo.signature, fieldInfo.genericSignature, fieldInfo.modBits);
                    list.add(fieldImpl);
                }
            } else {
                JDWP.ReferenceType.Fields.FieldInfo[] fieldInfoArray;
                try {
                    fieldInfoArray = JDWP.ReferenceType.Fields.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).declared;
                } catch (JDWPException jDWPException) {
                    throw jDWPException.toJDIException();
                }
                list = new ArrayList<Field>(fieldInfoArray.length);
                for (int i = 0; i < fieldInfoArray.length; ++i) {
                    JDWP.ReferenceType.Fields.FieldInfo fieldInfo = fieldInfoArray[i];
                    FieldImpl fieldImpl = new FieldImpl(this.vm, this, fieldInfo.fieldID, fieldInfo.name, fieldInfo.signature, null, fieldInfo.modBits);
                    list.add(fieldImpl);
                }
            }
            list = Collections.unmodifiableList(list);
            this.fieldsRef = new SoftReference<List<Field>>(list);
        }
        return list;
    }

    abstract List<? extends ReferenceType> inheritedTypes();

    void addVisibleFields(List<Field> list, Map<String, Field> map, List<String> list2) {
        for (Field field : this.visibleFields()) {
            String string = field.name();
            if (list2.contains(string)) continue;
            Field field2 = map.get(string);
            if (field2 == null) {
                list.add(field);
                map.put(string, field);
                continue;
            }
            if (field.equals(field2)) continue;
            list2.add(string);
            map.remove(string);
            list.remove(field2);
        }
    }

    @Override
    public List<Field> visibleFields() {
        ArrayList<Field> arrayList = new ArrayList<Field>();
        HashMap<String, Field> hashMap = new HashMap<String, Field>();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        List<? extends ReferenceType> list = this.inheritedTypes();
        for (ReferenceTypeImpl object2 : list) {
            object2.addVisibleFields(arrayList, hashMap, arrayList2);
        }
        ArrayList<Field> arrayList3 = new ArrayList<Field>(this.fields());
        for (Field field : arrayList3) {
            Field field2 = (Field)hashMap.get(field.name());
            if (field2 == null) continue;
            arrayList.remove(field2);
        }
        arrayList3.addAll(arrayList);
        return arrayList3;
    }

    void addAllFields(List<Field> list, Set<ReferenceType> set) {
        if (!set.contains(this)) {
            set.add(this);
            list.addAll(this.fields());
            List<? extends ReferenceType> list2 = this.inheritedTypes();
            for (ReferenceTypeImpl referenceTypeImpl : list2) {
                referenceTypeImpl.addAllFields(list, set);
            }
        }
    }

    @Override
    public List<Field> allFields() {
        ArrayList<Field> arrayList = new ArrayList<Field>();
        HashSet<ReferenceType> hashSet = new HashSet<ReferenceType>();
        this.addAllFields(arrayList, hashSet);
        return arrayList;
    }

    @Override
    public Field fieldByName(String string) {
        List<Field> list = this.visibleFields();
        for (int i = 0; i < list.size(); ++i) {
            Field field = list.get(i);
            if (!field.name().equals(string)) continue;
            return field;
        }
        return null;
    }

    @Override
    public List<Method> methods() {
        List<Method> list;
        List<Method> list2 = list = this.methodsRef == null ? null : this.methodsRef.get();
        if (list == null) {
            if (!this.vm.canGet1_5LanguageFeatures()) {
                list = this.methods1_4();
            } else {
                JDWP.ReferenceType.MethodsWithGeneric.MethodInfo[] methodInfoArray;
                try {
                    methodInfoArray = JDWP.ReferenceType.MethodsWithGeneric.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).declared;
                } catch (JDWPException jDWPException) {
                    throw jDWPException.toJDIException();
                }
                list = new ArrayList<Method>(methodInfoArray.length);
                for (int i = 0; i < methodInfoArray.length; ++i) {
                    JDWP.ReferenceType.MethodsWithGeneric.MethodInfo methodInfo = methodInfoArray[i];
                    MethodImpl methodImpl = MethodImpl.createMethodImpl(this.vm, this, methodInfo.methodID, methodInfo.name, methodInfo.signature, methodInfo.genericSignature, methodInfo.modBits);
                    list.add(methodImpl);
                }
            }
            list = Collections.unmodifiableList(list);
            this.methodsRef = new SoftReference<List<Method>>(list);
        }
        return list;
    }

    private List<Method> methods1_4() {
        JDWP.ReferenceType.Methods.MethodInfo[] methodInfoArray;
        try {
            methodInfoArray = JDWP.ReferenceType.Methods.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).declared;
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
        ArrayList<Method> arrayList = new ArrayList<Method>(methodInfoArray.length);
        for (int i = 0; i < methodInfoArray.length; ++i) {
            JDWP.ReferenceType.Methods.MethodInfo methodInfo = methodInfoArray[i];
            MethodImpl methodImpl = MethodImpl.createMethodImpl(this.vm, this, methodInfo.methodID, methodInfo.name, methodInfo.signature, null, methodInfo.modBits);
            arrayList.add(methodImpl);
        }
        return arrayList;
    }

    void addToMethodMap(Map<String, Method> map, List<Method> list) {
        for (Method method : list) {
            map.put(method.name().concat(method.signature()), method);
        }
    }

    abstract void addVisibleMethods(Map<String, Method> var1, Set<InterfaceType> var2);

    @Override
    public List<Method> visibleMethods() {
        HashMap<String, Method> hashMap = new HashMap<String, Method>();
        this.addVisibleMethods(hashMap, new HashSet<InterfaceType>());
        List<Method> list = this.allMethods();
        list.retainAll(hashMap.values());
        return list;
    }

    @Override
    public abstract List<Method> allMethods();

    @Override
    public List<Method> methodsByName(String string) {
        List<Method> list = this.visibleMethods();
        ArrayList<Method> arrayList = new ArrayList<Method>(list.size());
        for (Method method : list) {
            if (!method.name().equals(string)) continue;
            arrayList.add(method);
        }
        arrayList.trimToSize();
        return arrayList;
    }

    @Override
    public List<Method> methodsByName(String string, String string2) {
        List<Method> list = this.visibleMethods();
        ArrayList<Method> arrayList = new ArrayList<Method>(list.size());
        for (Method method : list) {
            if (!method.name().equals(string) || !method.signature().equals(string2)) continue;
            arrayList.add(method);
        }
        arrayList.trimToSize();
        return arrayList;
    }

    List<InterfaceType> getInterfaces() {
        InterfaceTypeImpl[] interfaceTypeImplArray;
        try {
            interfaceTypeImplArray = JDWP.ReferenceType.Interfaces.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).interfaces;
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
        return Arrays.asList((InterfaceType[])interfaceTypeImplArray);
    }

    @Override
    public List<ReferenceType> nestedTypes() {
        List<ReferenceType> list = this.vm.allClasses();
        ArrayList<ReferenceType> arrayList = new ArrayList<ReferenceType>();
        String string = this.name();
        int n = string.length();
        for (ReferenceType referenceType : list) {
            char c;
            String string2 = referenceType.name();
            int n2 = string2.length();
            if (n2 <= n || !string2.startsWith(string) || (c = string2.charAt(n)) != '$' && c != '#') continue;
            arrayList.add(referenceType);
        }
        return arrayList;
    }

    @Override
    public Value getValue(Field field) {
        ArrayList<Field> arrayList = new ArrayList<Field>(1);
        arrayList.add(field);
        Map<Field, Value> map = this.getValues(arrayList);
        return map.get(field);
    }

    void validateFieldAccess(Field field) {
        ReferenceTypeImpl referenceTypeImpl = (ReferenceTypeImpl)field.declaringType();
        if (!referenceTypeImpl.isAssignableFrom(this)) {
            throw new IllegalArgumentException("Invalid field");
        }
    }

    void validateFieldSet(Field field) {
        this.validateFieldAccess(field);
        if (field.isFinal()) {
            throw new IllegalArgumentException("Cannot set value of final field");
        }
    }

    @Override
    public Map<Field, Value> getValues(List<? extends Field> list) {
        ValueImpl[] valueImplArray;
        this.validateMirrors(list);
        int n = list.size();
        JDWP.ReferenceType.GetValues.Field[] fieldArray = new JDWP.ReferenceType.GetValues.Field[n];
        for (int i = 0; i < n; ++i) {
            valueImplArray = (ValueImpl[])list.get(i);
            this.validateFieldAccess((Field)valueImplArray);
            if (!valueImplArray.isStatic()) {
                throw new IllegalArgumentException("Attempt to use non-static field with ReferenceType");
            }
            fieldArray[i] = new JDWP.ReferenceType.GetValues.Field(valueImplArray.ref());
        }
        HashMap<Field, Value> hashMap = new HashMap<Field, Value>(n);
        try {
            valueImplArray = JDWP.ReferenceType.GetValues.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this, (JDWP.ReferenceType.GetValues.Field[])fieldArray).values;
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
        if (n != valueImplArray.length) {
            throw new InternalException("Wrong number of values returned from target VM");
        }
        for (int i = 0; i < n; ++i) {
            FieldImpl fieldImpl = (FieldImpl)list.get(i);
            hashMap.put(fieldImpl, valueImplArray[i]);
        }
        return hashMap;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public ClassObjectReference classObject() {
        if (this.classObject == null) {
            ReferenceTypeImpl referenceTypeImpl = this;
            synchronized (referenceTypeImpl) {
                if (this.classObject == null) {
                    try {
                        this.classObject = JDWP.ReferenceType.ClassObject.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).classObject;
                    } catch (JDWPException jDWPException) {
                        throw jDWPException.toJDIException();
                    }
                }
            }
        }
        return this.classObject;
    }

    SDE.Stratum stratum(String string) {
        SDE sDE = this.sourceDebugExtensionInfo();
        if (!sDE.isValid()) {
            sDE = NO_SDE_INFO_MARK;
        }
        return sDE.stratum(string);
    }

    @Override
    public String sourceName() throws AbsentInformationException {
        return this.sourceNames(this.vm.getDefaultStratum()).get(0);
    }

    @Override
    public List<String> sourceNames(String string) throws AbsentInformationException {
        SDE.Stratum stratum = this.stratum(string);
        if (stratum.isJava()) {
            ArrayList<String> arrayList = new ArrayList<String>(1);
            arrayList.add(this.baseSourceName());
            return arrayList;
        }
        return stratum.sourceNames(this);
    }

    @Override
    public List<String> sourcePaths(String string) throws AbsentInformationException {
        SDE.Stratum stratum = this.stratum(string);
        if (stratum.isJava()) {
            ArrayList<String> arrayList = new ArrayList<String>(1);
            arrayList.add(this.baseSourceDir() + this.baseSourceName());
            return arrayList;
        }
        return stratum.sourcePaths(this);
    }

    String baseSourceName() throws AbsentInformationException {
        String string = this.baseSourceName;
        if (string == null) {
            try {
                string = JDWP.ReferenceType.SourceFile.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).sourceFile;
            } catch (JDWPException jDWPException) {
                if (jDWPException.errorCode() == 101) {
                    string = ABSENT_BASE_SOURCE_NAME;
                }
                throw jDWPException.toJDIException();
            }
            this.baseSourceName = string;
        }
        if (string == ABSENT_BASE_SOURCE_NAME) {
            throw new AbsentInformationException();
        }
        return string;
    }

    String baseSourcePath() throws AbsentInformationException {
        String string = this.baseSourcePath;
        if (string == null) {
            this.baseSourcePath = string = this.baseSourceDir() + this.baseSourceName();
        }
        return string;
    }

    String baseSourceDir() {
        if (this.baseSourceDir == null) {
            int n;
            String string = this.name();
            StringBuffer stringBuffer = new StringBuffer(string.length() + 10);
            int n2 = 0;
            while ((n = string.indexOf(46, n2)) > 0) {
                stringBuffer.append(string.substring(n2, n));
                stringBuffer.append(File.separatorChar);
                n2 = n + 1;
            }
            this.baseSourceDir = stringBuffer.toString();
        }
        return this.baseSourceDir;
    }

    @Override
    public String sourceDebugExtension() throws AbsentInformationException {
        if (!this.vm.canGetSourceDebugExtension()) {
            throw new UnsupportedOperationException();
        }
        SDE sDE = this.sourceDebugExtensionInfo();
        if (sDE == NO_SDE_INFO_MARK) {
            throw new AbsentInformationException();
        }
        return sDE.sourceDebugExtension;
    }

    private SDE sourceDebugExtensionInfo() {
        SDE sDE;
        if (!this.vm.canGetSourceDebugExtension()) {
            return NO_SDE_INFO_MARK;
        }
        SDE sDE2 = sDE = this.sdeRef == null ? null : this.sdeRef.get();
        if (sDE == null) {
            String string;
            block4: {
                string = null;
                try {
                    string = JDWP.ReferenceType.SourceDebugExtension.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).extension;
                } catch (JDWPException jDWPException) {
                    if (jDWPException.errorCode() == 101) break block4;
                    this.sdeRef = new SoftReference<SDE>(NO_SDE_INFO_MARK);
                    throw jDWPException.toJDIException();
                }
            }
            sDE = string == null ? NO_SDE_INFO_MARK : new SDE(string);
            this.sdeRef = new SoftReference<SDE>(sDE);
        }
        return sDE;
    }

    @Override
    public List<String> availableStrata() {
        SDE sDE = this.sourceDebugExtensionInfo();
        if (sDE.isValid()) {
            return sDE.availableStrata();
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add("Java");
        return arrayList;
    }

    @Override
    public String defaultStratum() {
        SDE sDE = this.sourceDebugExtensionInfo();
        if (sDE.isValid()) {
            return sDE.defaultStratumId;
        }
        return "Java";
    }

    @Override
    public int modifiers() {
        if (this.modifiers == -1) {
            this.getModifiers();
        }
        return this.modifiers;
    }

    @Override
    public List<Location> allLineLocations() throws AbsentInformationException {
        return this.allLineLocations(this.vm.getDefaultStratum(), null);
    }

    @Override
    public List<Location> allLineLocations(String string, String string2) throws AbsentInformationException {
        boolean bl = false;
        SDE.Stratum stratum = this.stratum(string);
        ArrayList<Location> arrayList = new ArrayList<Location>();
        for (MethodImpl methodImpl : this.methods()) {
            try {
                arrayList.addAll(methodImpl.allLineLocations(stratum, string2));
            } catch (AbsentInformationException absentInformationException) {
                bl = true;
            }
        }
        if (bl && arrayList.size() == 0) {
            throw new AbsentInformationException();
        }
        return arrayList;
    }

    @Override
    public List<Location> locationsOfLine(int n) throws AbsentInformationException {
        return this.locationsOfLine(this.vm.getDefaultStratum(), null, n);
    }

    @Override
    public List<Location> locationsOfLine(String string, String string2, int n) throws AbsentInformationException {
        boolean bl = false;
        boolean bl2 = false;
        List<Method> list = this.methods();
        SDE.Stratum stratum = this.stratum(string);
        ArrayList<Location> arrayList = new ArrayList<Location>();
        for (MethodImpl methodImpl : list) {
            if (methodImpl.isAbstract() || methodImpl.isNative()) continue;
            try {
                arrayList.addAll(methodImpl.locationsOfLine(stratum, string2, n));
                bl2 = true;
            } catch (AbsentInformationException absentInformationException) {
                bl = true;
            }
        }
        if (bl && !bl2) {
            throw new AbsentInformationException();
        }
        return arrayList;
    }

    @Override
    public List<ObjectReference> instances(long l) {
        if (!this.vm.canGetInstanceInfo()) {
            throw new UnsupportedOperationException("target does not support getting instances");
        }
        if (l < 0L) {
            throw new IllegalArgumentException("maxInstances is less than zero: " + l);
        }
        int n = l > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int)l;
        try {
            return Arrays.asList((ObjectReference[])JDWP.ReferenceType.Instances.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this, (int)n).instances);
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
    }

    private void getClassFileVersion() {
        JDWP.ReferenceType.ClassFileVersion classFileVersion;
        if (!this.vm.canGetClassFileVersion()) {
            throw new UnsupportedOperationException();
        }
        if (this.versionNumberGotten) {
            return;
        }
        try {
            classFileVersion = JDWP.ReferenceType.ClassFileVersion.process(this.vm, this);
        } catch (JDWPException jDWPException) {
            if (jDWPException.errorCode() == 101) {
                this.majorVersion = 0;
                this.minorVersion = 0;
                this.versionNumberGotten = true;
                return;
            }
            throw jDWPException.toJDIException();
        }
        this.majorVersion = classFileVersion.majorVersion;
        this.minorVersion = classFileVersion.minorVersion;
        this.versionNumberGotten = true;
    }

    @Override
    public int majorVersion() {
        this.getClassFileVersion();
        return this.majorVersion;
    }

    @Override
    public int minorVersion() {
        this.getClassFileVersion();
        return this.minorVersion;
    }

    private void getConstantPoolInfo() {
        JDWP.ReferenceType.ConstantPool constantPool;
        if (!this.vm.canGetConstantPool()) {
            throw new UnsupportedOperationException();
        }
        if (this.constantPoolInfoGotten) {
            return;
        }
        try {
            constantPool = JDWP.ReferenceType.ConstantPool.process(this.vm, this);
        } catch (JDWPException jDWPException) {
            if (jDWPException.errorCode() == 101) {
                this.constanPoolCount = 0;
                this.constantPoolBytesRef = null;
                this.constantPoolInfoGotten = true;
                return;
            }
            throw jDWPException.toJDIException();
        }
        this.constanPoolCount = constantPool.count;
        byte[] byArray = constantPool.bytes;
        this.constantPoolBytesRef = new SoftReference<byte[]>(byArray);
        this.constantPoolInfoGotten = true;
    }

    @Override
    public int constantPoolCount() {
        this.getConstantPoolInfo();
        return this.constanPoolCount;
    }

    @Override
    public byte[] constantPool() {
        this.getConstantPoolInfo();
        if (this.constantPoolBytesRef != null) {
            byte[] byArray = this.constantPoolBytesRef.get();
            return (byte[])byArray.clone();
        }
        return null;
    }

    void getModifiers() {
        if (this.modifiers != -1) {
            return;
        }
        try {
            this.modifiers = JDWP.ReferenceType.Modifiers.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).modBits;
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
    }

    void decodeStatus(int n) {
        this.status = n;
        if ((n & 2) != 0) {
            this.isPrepared = true;
        }
    }

    void updateStatus() {
        try {
            this.decodeStatus(JDWP.ReferenceType.Status.process((VirtualMachineImpl)this.vm, (ReferenceTypeImpl)this).status);
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
    }

    void markPrepared() {
        this.isPrepared = true;
    }

    long ref() {
        return this.ref;
    }

    int indexOf(Method method) {
        return this.methods().indexOf(method);
    }

    int indexOf(Field field) {
        return this.fields().indexOf(field);
    }

    abstract boolean isAssignableTo(ReferenceType var1);

    boolean isAssignableFrom(ReferenceType referenceType) {
        return ((ReferenceTypeImpl)referenceType).isAssignableTo(this);
    }

    boolean isAssignableFrom(ObjectReference objectReference) {
        return objectReference == null || this.isAssignableFrom(objectReference.referenceType());
    }

    void setStatus(int n) {
        this.decodeStatus(n);
    }

    void setSignature(String string) {
        this.signature = string;
    }

    void setGenericSignature(String string) {
        this.genericSignature = string != null && string.length() == 0 ? null : string;
        this.genericSignatureGotten = true;
    }

    private static boolean isPrimitiveArray(String string) {
        char c;
        int n = string.lastIndexOf(91);
        boolean bl = n < 0 ? false : (c = string.charAt(n + 1)) != 'L';
        return bl;
    }

    Type findType(String string) throws ClassNotLoadedException {
        ClassLoaderReferenceImpl classLoaderReferenceImpl;
        char c;
        Type type = string.length() == 1 ? ((c = string.charAt(0)) == 'V' ? this.vm.theVoidType() : this.vm.primitiveTypeMirror((byte)c)) : ((classLoaderReferenceImpl = (ClassLoaderReferenceImpl)this.classLoader()) == null || ReferenceTypeImpl.isPrimitiveArray(string) ? this.vm.findBootType(string) : classLoaderReferenceImpl.findType(string));
        return type;
    }

    String loaderString() {
        if (this.classLoader() != null) {
            return "loaded by " + this.classLoader().toString();
        }
        return "no class loader";
    }
}

