/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.ClassType;
import com.sun.jdi.Field;
import com.sun.jdi.IncompatibleThreadStateException;
import com.sun.jdi.InterfaceType;
import com.sun.jdi.InternalException;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.InvocationException;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.Type;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.ClassTypeImpl;
import com.sun.tools.jdi.CommandSender;
import com.sun.tools.jdi.FieldImpl;
import com.sun.tools.jdi.InterfaceTypeImpl;
import com.sun.tools.jdi.JDWP;
import com.sun.tools.jdi.JDWPException;
import com.sun.tools.jdi.JNITypeParser;
import com.sun.tools.jdi.MethodImpl;
import com.sun.tools.jdi.PacketStream;
import com.sun.tools.jdi.ReferenceTypeImpl;
import com.sun.tools.jdi.ThreadReferenceImpl;
import com.sun.tools.jdi.VMAction;
import com.sun.tools.jdi.VMListener;
import com.sun.tools.jdi.VMState;
import com.sun.tools.jdi.ValueContainer;
import com.sun.tools.jdi.ValueImpl;
import com.sun.tools.jdi.VirtualMachineImpl;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ObjectReferenceImpl
extends ValueImpl
implements ObjectReference,
VMListener {
    protected long ref;
    private ReferenceType type = null;
    private int gcDisableCount = 0;
    boolean addedListener = false;
    private static final Cache noInitCache = new Cache();
    private static final Cache markerCache = new Cache();
    private Cache cache = noInitCache;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void disableCache() {
        VMState vMState = this.vm.state();
        synchronized (vMState) {
            this.cache = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void enableCache() {
        VMState vMState = this.vm.state();
        synchronized (vMState) {
            this.cache = markerCache;
        }
    }

    protected Cache newCache() {
        return new Cache();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected Cache getCache() {
        VMState vMState = this.vm.state();
        synchronized (vMState) {
            if (this.cache == noInitCache) {
                if (this.vm.state().isSuspended()) {
                    this.enableCache();
                } else {
                    this.disableCache();
                }
            }
            if (this.cache == markerCache) {
                this.cache = this.newCache();
            }
            return this.cache;
        }
    }

    protected ClassTypeImpl invokableReferenceType(Method method) {
        return (ClassTypeImpl)this.referenceType();
    }

    ObjectReferenceImpl(VirtualMachine virtualMachine, long l) {
        super(virtualMachine);
        this.ref = l;
    }

    protected String description() {
        return "ObjectReference " + this.uniqueID();
    }

    @Override
    public boolean vmSuspended(VMAction vMAction) {
        this.enableCache();
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean vmNotSuspended(VMAction vMAction) {
        VMState vMState = this.vm.state();
        synchronized (vMState) {
            if (this.cache != null && (this.vm.traceFlags & 0x10) != 0) {
                this.vm.printTrace("Clearing temporary cache for " + this.description());
            }
            this.disableCache();
            if (this.addedListener) {
                this.addedListener = false;
                return false;
            }
            return true;
        }
    }

    @Override
    public boolean equals(Object object) {
        if (object != null && object instanceof ObjectReferenceImpl) {
            ObjectReferenceImpl objectReferenceImpl = (ObjectReferenceImpl)object;
            return this.ref() == objectReferenceImpl.ref() && super.equals(object);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return (int)this.ref();
    }

    @Override
    public Type type() {
        return this.referenceType();
    }

    @Override
    public ReferenceType referenceType() {
        if (this.type == null) {
            try {
                JDWP.ObjectReference.ReferenceType referenceType = JDWP.ObjectReference.ReferenceType.process(this.vm, this);
                this.type = this.vm.referenceType(referenceType.typeID, referenceType.refTypeTag);
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
        }
        return this.type;
    }

    @Override
    public Value getValue(Field field) {
        ArrayList<Field> arrayList = new ArrayList<Field>(1);
        arrayList.add(field);
        Map<Field, Value> map = this.getValues(arrayList);
        return map.get(field);
    }

    @Override
    public Map<Field, Value> getValues(List<? extends Field> list) {
        ValueImpl[] valueImplArray;
        JDWP.ObjectReference.GetValues.Field[] fieldArray;
        this.validateMirrors(list);
        ArrayList<JDWP.ObjectReference.GetValues.Field[]> arrayList = new ArrayList<JDWP.ObjectReference.GetValues.Field[]>(0);
        int n = list.size();
        ArrayList<JDWP.ObjectReference.GetValues.Field[]> arrayList2 = new ArrayList<JDWP.ObjectReference.GetValues.Field[]>(n);
        for (int i = 0; i < n; ++i) {
            fieldArray = list.get(i);
            ((ReferenceTypeImpl)this.referenceType()).validateFieldAccess((Field)fieldArray);
            if (fieldArray.isStatic()) {
                arrayList.add(fieldArray);
                continue;
            }
            arrayList2.add(fieldArray);
        }
        Map<Field, Value> map = arrayList.size() > 0 ? this.referenceType().getValues(arrayList) : new HashMap<Field, Value>(n);
        n = arrayList2.size();
        fieldArray = new JDWP.ObjectReference.GetValues.Field[n];
        for (int i = 0; i < n; ++i) {
            FieldImpl fieldImpl = (FieldImpl)arrayList2.get(i);
            fieldArray[i] = new JDWP.ObjectReference.GetValues.Field(fieldImpl.ref());
        }
        try {
            valueImplArray = JDWP.ObjectReference.GetValues.process((VirtualMachineImpl)this.vm, (ObjectReferenceImpl)this, (JDWP.ObjectReference.GetValues.Field[])fieldArray).values;
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
        if (n != valueImplArray.length) {
            throw new InternalException("Wrong number of values returned from target VM");
        }
        for (int i = 0; i < n; ++i) {
            FieldImpl fieldImpl = (FieldImpl)arrayList2.get(i);
            map.put(fieldImpl, valueImplArray[i]);
        }
        return map;
    }

    @Override
    public void setValue(Field field, Value value) throws InvalidTypeException, ClassNotLoadedException {
        block6: {
            this.validateMirror(field);
            this.validateMirrorOrNull(value);
            ((ReferenceTypeImpl)this.referenceType()).validateFieldSet(field);
            if (field.isStatic()) {
                ReferenceType referenceType = this.referenceType();
                if (referenceType instanceof ClassType) {
                    ((ClassType)referenceType).setValue(field, value);
                    return;
                }
                throw new IllegalArgumentException("Invalid type for static field set");
            }
            try {
                JDWP.ObjectReference.SetValues.FieldValue[] fieldValueArray = new JDWP.ObjectReference.SetValues.FieldValue[]{new JDWP.ObjectReference.SetValues.FieldValue(((FieldImpl)field).ref(), ValueImpl.prepareForAssignment(value, (FieldImpl)field))};
                try {
                    JDWP.ObjectReference.SetValues.process(this.vm, this, fieldValueArray);
                } catch (JDWPException jDWPException) {
                    throw jDWPException.toJDIException();
                }
            } catch (ClassNotLoadedException classNotLoadedException) {
                if (value == null) break block6;
                throw classNotLoadedException;
            }
        }
    }

    void validateMethodInvocation(Method method, int n) throws InvalidTypeException, InvocationException {
        ReferenceTypeImpl referenceTypeImpl = (ReferenceTypeImpl)method.declaringType();
        if (!referenceTypeImpl.isAssignableFrom(this)) {
            throw new IllegalArgumentException("Invalid method");
        }
        if (referenceTypeImpl instanceof ClassTypeImpl) {
            this.validateClassMethodInvocation(method, n);
        } else if (referenceTypeImpl instanceof InterfaceTypeImpl) {
            this.validateIfaceMethodInvocation(method, n);
        } else {
            throw new InvalidTypeException();
        }
    }

    void validateClassMethodInvocation(Method method, int n) throws InvalidTypeException, InvocationException {
        ClassTypeImpl classTypeImpl = this.invokableReferenceType(method);
        if (method.isConstructor()) {
            throw new IllegalArgumentException("Cannot invoke constructor");
        }
        if (ObjectReferenceImpl.isNonVirtual(n) && method.isAbstract()) {
            throw new IllegalArgumentException("Abstract method");
        }
        if (ObjectReferenceImpl.isNonVirtual(n)) {
            ClassTypeImpl classTypeImpl2 = classTypeImpl;
        } else {
            Method method2 = classTypeImpl.concreteMethodByName(method.name(), method.signature());
            ClassTypeImpl classTypeImpl3 = (ClassTypeImpl)method2.declaringType();
        }
    }

    void validateIfaceMethodInvocation(Method method, int n) throws InvalidTypeException, InvocationException {
        if (ObjectReferenceImpl.isNonVirtual(n) && !method.isDefault()) {
            throw new IllegalArgumentException("Not a default method");
        }
    }

    PacketStream sendInvokeCommand(final ThreadReferenceImpl threadReferenceImpl, final ClassTypeImpl classTypeImpl, final MethodImpl methodImpl, final ValueImpl[] valueImplArray, final int n) {
        CommandSender commandSender = new CommandSender(){

            @Override
            public PacketStream send() {
                return JDWP.ObjectReference.InvokeMethod.enqueueCommand(ObjectReferenceImpl.this.vm, ObjectReferenceImpl.this, threadReferenceImpl, classTypeImpl, methodImpl.ref(), valueImplArray, n);
            }
        };
        PacketStream packetStream = (n & 1) != 0 ? threadReferenceImpl.sendResumingCommand(commandSender) : this.vm.sendResumingCommand(commandSender);
        return packetStream;
    }

    @Override
    public Value invokeMethod(ThreadReference threadReference, Method method, List<? extends Value> list, int n) throws InvalidTypeException, IncompatibleThreadStateException, InvocationException, ClassNotLoadedException {
        JDWP.ObjectReference.InvokeMethod invokeMethod;
        this.validateMirror(threadReference);
        this.validateMirror(method);
        this.validateMirrorsOrNulls(list);
        MethodImpl methodImpl = (MethodImpl)method;
        ThreadReferenceImpl threadReferenceImpl = (ThreadReferenceImpl)threadReference;
        if (methodImpl.isStatic()) {
            if (this.referenceType() instanceof InterfaceType) {
                InterfaceType interfaceType = (InterfaceType)this.referenceType();
                return interfaceType.invokeMethod(threadReferenceImpl, methodImpl, list, n);
            }
            if (this.referenceType() instanceof ClassType) {
                ClassType classType = (ClassType)this.referenceType();
                return classType.invokeMethod(threadReferenceImpl, methodImpl, list, n);
            }
            throw new IllegalArgumentException("Invalid type for static method invocation");
        }
        this.validateMethodInvocation(methodImpl, n);
        List<Value> list2 = methodImpl.validateAndPrepareArgumentsForInvoke(list);
        ValueImpl[] valueImplArray = list2.toArray(new ValueImpl[0]);
        try {
            PacketStream packetStream = this.sendInvokeCommand(threadReferenceImpl, this.invokableReferenceType(methodImpl), methodImpl, valueImplArray, n);
            invokeMethod = JDWP.ObjectReference.InvokeMethod.waitForReply(this.vm, packetStream);
        } catch (JDWPException jDWPException) {
            if (jDWPException.errorCode() == 10) {
                throw new IncompatibleThreadStateException();
            }
            throw jDWPException.toJDIException();
        }
        if ((n & 1) == 0) {
            this.vm.notifySuspend();
        }
        if (invokeMethod.exception != null) {
            throw new InvocationException(invokeMethod.exception);
        }
        return invokeMethod.returnValue;
    }

    @Override
    public synchronized void disableCollection() {
        if (this.gcDisableCount == 0) {
            try {
                JDWP.ObjectReference.DisableCollection.process(this.vm, this);
            } catch (JDWPException jDWPException) {
                throw jDWPException.toJDIException();
            }
        }
        ++this.gcDisableCount;
    }

    @Override
    public synchronized void enableCollection() {
        --this.gcDisableCount;
        if (this.gcDisableCount == 0) {
            try {
                JDWP.ObjectReference.EnableCollection.process(this.vm, this);
            } catch (JDWPException jDWPException) {
                if (jDWPException.errorCode() != 20) {
                    throw jDWPException.toJDIException();
                }
                return;
            }
        }
    }

    @Override
    public boolean isCollected() {
        try {
            return JDWP.ObjectReference.IsCollected.process((VirtualMachineImpl)this.vm, (ObjectReferenceImpl)this).isCollected;
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
    }

    @Override
    public long uniqueID() {
        return this.ref();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    JDWP.ObjectReference.MonitorInfo jdwpMonitorInfo() throws IncompatibleThreadStateException {
        JDWP.ObjectReference.MonitorInfo monitorInfo = null;
        try {
            Cache cache;
            VMState vMState = this.vm.state();
            synchronized (vMState) {
                cache = this.getCache();
                if (cache != null && (monitorInfo = cache.monitorInfo) == null && !this.vm.state().hasListener(this)) {
                    this.vm.state().addListener(this);
                    this.addedListener = true;
                }
            }
            if (monitorInfo == null) {
                monitorInfo = JDWP.ObjectReference.MonitorInfo.process(this.vm, this);
                if (cache != null) {
                    cache.monitorInfo = monitorInfo;
                    if ((this.vm.traceFlags & 0x10) != 0) {
                        this.vm.printTrace("ObjectReference " + this.uniqueID() + " temporarily caching monitor info");
                    }
                }
            }
        } catch (JDWPException jDWPException) {
            if (jDWPException.errorCode() == 13) {
                throw new IncompatibleThreadStateException();
            }
            throw jDWPException.toJDIException();
        }
        return monitorInfo;
    }

    @Override
    public List<ThreadReference> waitingThreads() throws IncompatibleThreadStateException {
        return Arrays.asList((ThreadReference[])this.jdwpMonitorInfo().waiters);
    }

    @Override
    public ThreadReference owningThread() throws IncompatibleThreadStateException {
        return this.jdwpMonitorInfo().owner;
    }

    @Override
    public int entryCount() throws IncompatibleThreadStateException {
        return this.jdwpMonitorInfo().entryCount;
    }

    @Override
    public List<ObjectReference> referringObjects(long l) {
        if (!this.vm.canGetInstanceInfo()) {
            throw new UnsupportedOperationException("target does not support getting referring objects");
        }
        if (l < 0L) {
            throw new IllegalArgumentException("maxReferrers is less than zero: " + l);
        }
        int n = l > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int)l;
        try {
            return Arrays.asList((ObjectReference[])JDWP.ObjectReference.ReferringObjects.process((VirtualMachineImpl)this.vm, (ObjectReferenceImpl)this, (int)n).referringObjects);
        } catch (JDWPException jDWPException) {
            throw jDWPException.toJDIException();
        }
    }

    long ref() {
        return this.ref;
    }

    boolean isClassObject() {
        return this.referenceType().name().equals("java.lang.Class");
    }

    @Override
    ValueImpl prepareForAssignmentTo(ValueContainer valueContainer) throws InvalidTypeException, ClassNotLoadedException {
        this.validateAssignment(valueContainer);
        return this;
    }

    void validateAssignment(ValueContainer valueContainer) throws InvalidTypeException, ClassNotLoadedException {
        if (valueContainer.signature().length() == 1) {
            throw new InvalidTypeException("Can't assign object value to primitive");
        }
        if (valueContainer.signature().charAt(0) == '[' && this.type().signature().charAt(0) != '[') {
            throw new InvalidTypeException("Can't assign non-array value to an array");
        }
        if ("void".equals(valueContainer.typeName())) {
            throw new InvalidTypeException("Can't assign object value to a void");
        }
        ReferenceTypeImpl referenceTypeImpl = (ReferenceTypeImpl)valueContainer.type();
        ReferenceTypeImpl referenceTypeImpl2 = (ReferenceTypeImpl)this.referenceType();
        if (!referenceTypeImpl2.isAssignableTo(referenceTypeImpl)) {
            JNITypeParser jNITypeParser = new JNITypeParser(referenceTypeImpl.signature());
            String string = jNITypeParser.typeName();
            throw new InvalidTypeException("Can't assign " + this.type().name() + " to " + string);
        }
    }

    @Override
    public String toString() {
        return "instance of " + this.referenceType().name() + "(id=" + this.uniqueID() + ")";
    }

    @Override
    byte typeValueKey() {
        return 76;
    }

    private static boolean isNonVirtual(int n) {
        return (n & 2) != 0;
    }

    protected static class Cache {
        JDWP.ObjectReference.MonitorInfo monitorInfo = null;

        protected Cache() {
        }
    }
}

