/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.ClassType;
import com.sun.jdi.IncompatibleThreadStateException;
import com.sun.jdi.InterfaceType;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.InvocationException;
import com.sun.jdi.Method;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.ClassTypeImpl;
import com.sun.tools.jdi.CommandSender;
import com.sun.tools.jdi.InterfaceTypeImpl;
import com.sun.tools.jdi.JDWPException;
import com.sun.tools.jdi.MethodImpl;
import com.sun.tools.jdi.ObjectReferenceImpl;
import com.sun.tools.jdi.PacketStream;
import com.sun.tools.jdi.ReferenceTypeImpl;
import com.sun.tools.jdi.ThreadReferenceImpl;
import com.sun.tools.jdi.ValueImpl;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

abstract class InvokableTypeImpl
extends ReferenceTypeImpl {
    InvokableTypeImpl(VirtualMachine virtualMachine, long l) {
        super(virtualMachine, l);
    }

    public final Value invokeMethod(ThreadReference threadReference, Method method, List<? extends Value> list, int n) throws InvalidTypeException, ClassNotLoadedException, IncompatibleThreadStateException, InvocationException {
        InvocationResult invocationResult;
        this.validateMirror(threadReference);
        this.validateMirror(method);
        this.validateMirrorsOrNulls(list);
        MethodImpl methodImpl = (MethodImpl)method;
        ThreadReferenceImpl threadReferenceImpl = (ThreadReferenceImpl)threadReference;
        this.validateMethodInvocation(methodImpl);
        List<Value> list2 = methodImpl.validateAndPrepareArgumentsForInvoke(list);
        ValueImpl[] valueImplArray = list2.toArray(new ValueImpl[0]);
        try {
            PacketStream packetStream = this.sendInvokeCommand(threadReferenceImpl, methodImpl, valueImplArray, n);
            invocationResult = this.waitForReply(packetStream);
        } catch (JDWPException jDWPException) {
            if (jDWPException.errorCode() == 10) {
                throw new IncompatibleThreadStateException();
            }
            throw jDWPException.toJDIException();
        }
        if ((n & 1) == 0) {
            this.vm.notifySuspend();
        }
        if (invocationResult.getException() != null) {
            throw new InvocationException(invocationResult.getException());
        }
        return invocationResult.getResult();
    }

    @Override
    boolean isAssignableTo(ReferenceType referenceType) {
        ClassTypeImpl classTypeImpl = (ClassTypeImpl)this.superclass();
        if (this.equals(referenceType)) {
            return true;
        }
        if (classTypeImpl != null && classTypeImpl.isAssignableTo(referenceType)) {
            return true;
        }
        List<InterfaceType> list = this.interfaces();
        for (InterfaceTypeImpl interfaceTypeImpl : list) {
            if (!interfaceTypeImpl.isAssignableTo(referenceType)) continue;
            return true;
        }
        return false;
    }

    @Override
    final void addVisibleMethods(Map<String, Method> map, Set<InterfaceType> set) {
        for (InterfaceTypeImpl invokableTypeImpl2 : this.interfaces()) {
            if (set.contains(invokableTypeImpl2)) continue;
            invokableTypeImpl2.addVisibleMethods(map, set);
            set.add(invokableTypeImpl2);
        }
        ClassTypeImpl classTypeImpl = (ClassTypeImpl)this.superclass();
        if (classTypeImpl != null) {
            classTypeImpl.addVisibleMethods(map, set);
        }
        this.addToMethodMap(map, this.methods());
    }

    final void addInterfaces(List<InterfaceType> list) {
        List<InterfaceType> list2 = this.interfaces();
        list.addAll(this.interfaces());
        for (InterfaceTypeImpl invokableTypeImpl2 : list2) {
            invokableTypeImpl2.addInterfaces(list);
        }
        ClassTypeImpl classTypeImpl = (ClassTypeImpl)this.superclass();
        if (classTypeImpl != null) {
            classTypeImpl.addInterfaces(list);
        }
    }

    final List<InterfaceType> getAllInterfaces() {
        ArrayList<InterfaceType> arrayList = new ArrayList<InterfaceType>();
        this.addInterfaces(arrayList);
        return arrayList;
    }

    @Override
    public final List<Method> allMethods() {
        ArrayList<Method> arrayList = new ArrayList<Method>(this.methods());
        for (ClassType classType = this.superclass(); classType != null; classType = classType.superclass()) {
            arrayList.addAll(classType.methods());
        }
        for (InterfaceType interfaceType : this.getAllInterfaces()) {
            arrayList.addAll(interfaceType.methods());
        }
        return arrayList;
    }

    final List<ReferenceType> inheritedTypes() {
        ArrayList<ReferenceType> arrayList = new ArrayList<ReferenceType>();
        if (this.superclass() != null) {
            arrayList.add(0, this.superclass());
        }
        for (ReferenceType referenceType : this.interfaces()) {
            arrayList.add(referenceType);
        }
        return arrayList;
    }

    private PacketStream sendInvokeCommand(ThreadReferenceImpl threadReferenceImpl, MethodImpl methodImpl, ValueImpl[] valueImplArray, int n) {
        if ((this.vm.traceFlags & 1) != 0) {
            for (ValueImpl valueImpl : valueImplArray) {
                valueImpl.toString();
            }
        }
        CommandSender commandSender = this.getInvokeMethodSender(threadReferenceImpl, methodImpl, valueImplArray, n);
        PacketStream packetStream = (n & 1) != 0 ? threadReferenceImpl.sendResumingCommand(commandSender) : this.vm.sendResumingCommand(commandSender);
        return packetStream;
    }

    private void validateMethodInvocation(Method method) throws InvalidTypeException, InvocationException {
        if (!this.canInvoke(method)) {
            throw new IllegalArgumentException("Invalid method");
        }
        if (!method.isStatic()) {
            throw new IllegalArgumentException("Cannot invoke instance method on a class/interface type");
        }
        if (method.isStaticInitializer()) {
            throw new IllegalArgumentException("Cannot invoke static initializer");
        }
    }

    abstract CommandSender getInvokeMethodSender(ThreadReferenceImpl var1, MethodImpl var2, ValueImpl[] var3, int var4);

    abstract InvocationResult waitForReply(PacketStream var1) throws JDWPException;

    abstract ClassType superclass();

    abstract List<InterfaceType> interfaces();

    abstract boolean canInvoke(Method var1);

    static interface InvocationResult {
        public ObjectReferenceImpl getException();

        public ValueImpl getResult();
    }
}

