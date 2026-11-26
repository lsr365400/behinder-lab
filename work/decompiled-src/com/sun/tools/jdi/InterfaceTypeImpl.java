/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ClassType;
import com.sun.jdi.InterfaceType;
import com.sun.jdi.Method;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.VirtualMachine;
import com.sun.tools.jdi.CommandSender;
import com.sun.tools.jdi.InvokableTypeImpl;
import com.sun.tools.jdi.JDWP;
import com.sun.tools.jdi.JDWPException;
import com.sun.tools.jdi.MethodImpl;
import com.sun.tools.jdi.ObjectReferenceImpl;
import com.sun.tools.jdi.PacketStream;
import com.sun.tools.jdi.ThreadReferenceImpl;
import com.sun.tools.jdi.ValueImpl;
import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class InterfaceTypeImpl
extends InvokableTypeImpl
implements InterfaceType {
    private SoftReference<List<InterfaceType>> superinterfacesRef = null;

    protected InterfaceTypeImpl(VirtualMachine virtualMachine, long l) {
        super(virtualMachine, l);
    }

    @Override
    public List<InterfaceType> superinterfaces() {
        List<InterfaceType> list;
        List<InterfaceType> list2 = list = this.superinterfacesRef == null ? null : this.superinterfacesRef.get();
        if (list == null) {
            list = this.getInterfaces();
            list = Collections.unmodifiableList(list);
            this.superinterfacesRef = new SoftReference<List<InterfaceType>>(list);
        }
        return list;
    }

    @Override
    public List<InterfaceType> subinterfaces() {
        ArrayList<InterfaceType> arrayList = new ArrayList<InterfaceType>();
        for (ReferenceType referenceType : this.vm.allClasses()) {
            InterfaceType interfaceType;
            if (!(referenceType instanceof InterfaceType) || !(interfaceType = (InterfaceType)referenceType).isPrepared() || !interfaceType.superinterfaces().contains(this)) continue;
            arrayList.add(interfaceType);
        }
        return arrayList;
    }

    @Override
    public List<ClassType> implementors() {
        ArrayList<ClassType> arrayList = new ArrayList<ClassType>();
        for (ReferenceType referenceType : this.vm.allClasses()) {
            ClassType classType;
            if (!(referenceType instanceof ClassType) || !(classType = (ClassType)referenceType).isPrepared() || !classType.interfaces().contains(this)) continue;
            arrayList.add(classType);
        }
        return arrayList;
    }

    @Override
    public boolean isInitialized() {
        return this.isPrepared();
    }

    @Override
    public String toString() {
        return "interface " + this.name() + " (" + this.loaderString() + ")";
    }

    @Override
    InvokableTypeImpl.InvocationResult waitForReply(PacketStream packetStream) throws JDWPException {
        return new IResult(JDWP.InterfaceType.InvokeMethod.waitForReply(this.vm, packetStream));
    }

    @Override
    CommandSender getInvokeMethodSender(ThreadReferenceImpl threadReferenceImpl, MethodImpl methodImpl, ValueImpl[] valueImplArray, int n) {
        return () -> JDWP.InterfaceType.InvokeMethod.enqueueCommand(this.vm, this, threadReferenceImpl, methodImpl.ref(), valueImplArray, n);
    }

    @Override
    ClassType superclass() {
        return null;
    }

    @Override
    boolean isAssignableTo(ReferenceType referenceType) {
        if (referenceType.name().equals("java.lang.Object")) {
            return true;
        }
        return super.isAssignableTo(referenceType);
    }

    @Override
    List<InterfaceType> interfaces() {
        return this.superinterfaces();
    }

    @Override
    boolean canInvoke(Method method) {
        return this.equals(method.declaringType());
    }

    private static class IResult
    implements InvokableTypeImpl.InvocationResult {
        private final JDWP.InterfaceType.InvokeMethod rslt;

        public IResult(JDWP.InterfaceType.InvokeMethod invokeMethod) {
            this.rslt = invokeMethod;
        }

        @Override
        public ObjectReferenceImpl getException() {
            return this.rslt.exception;
        }

        @Override
        public ValueImpl getResult() {
            return this.rslt.returnValue;
        }
    }
}

