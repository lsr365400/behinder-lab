/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Vector;
import sun.tools.java.ClassDefinition;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Node;

public class LocalMember
extends MemberDefinition {
    int number = -1;
    int readcount;
    int writecount;
    int scopeNumber;
    LocalMember originalOfCopy;
    LocalMember prev;

    public int getScopeNumber() {
        return this.scopeNumber;
    }

    public LocalMember(long l, ClassDefinition classDefinition, int n, Type type, Identifier identifier) {
        super(l, classDefinition, n, type, identifier, null, null);
    }

    public LocalMember(ClassDefinition classDefinition) {
        super(classDefinition);
        this.name = classDefinition.getLocalName();
    }

    LocalMember(MemberDefinition memberDefinition) {
        this(0L, null, 0, memberDefinition.getType(), idClass);
        this.accessPeer = memberDefinition;
    }

    final MemberDefinition getMember() {
        return this.name == idClass ? this.accessPeer : null;
    }

    @Override
    public boolean isLocal() {
        return true;
    }

    public LocalMember copyInline(Context context) {
        LocalMember localMember = new LocalMember(this.where, this.clazz, this.modifiers, this.type, this.name);
        localMember.readcount = this.readcount;
        localMember.writecount = this.writecount;
        localMember.originalOfCopy = this;
        localMember.addModifiers(131072);
        if (this.accessPeer != null && (this.accessPeer.getModifiers() & 0x20000) == 0) {
            throw new CompilerError("local copyInline");
        }
        this.accessPeer = localMember;
        return localMember;
    }

    public LocalMember getCurrentInlineCopy(Context context) {
        MemberDefinition memberDefinition = this.accessPeer;
        if (memberDefinition != null && (memberDefinition.getModifiers() & 0x20000) != 0) {
            LocalMember localMember = (LocalMember)memberDefinition;
            return localMember;
        }
        return this;
    }

    public static LocalMember[] copyArguments(Context context, MemberDefinition memberDefinition) {
        Vector vector = memberDefinition.getArguments();
        Object[] objectArray = new LocalMember[vector.size()];
        vector.copyInto(objectArray);
        for (int i = 0; i < objectArray.length; ++i) {
            objectArray[i] = ((LocalMember)objectArray[i]).copyInline(context);
        }
        return objectArray;
    }

    public static void doneWithArguments(Context context, LocalMember[] localMemberArray) {
        for (int i = 0; i < localMemberArray.length; ++i) {
            if (localMemberArray[i].originalOfCopy.accessPeer != localMemberArray[i]) continue;
            localMemberArray[i].originalOfCopy.accessPeer = null;
        }
    }

    @Override
    public boolean isInlineable(Environment environment, boolean bl) {
        return (this.getModifiers() & 0x100000) != 0;
    }

    public boolean isUsed() {
        return this.readcount != 0 || this.writecount != 0;
    }

    LocalMember getAccessVar() {
        return (LocalMember)this.accessPeer;
    }

    void setAccessVar(LocalMember localMember) {
        this.accessPeer = localMember;
    }

    MemberDefinition getAccessVarMember() {
        return this.accessPeer;
    }

    void setAccessVarMember(MemberDefinition memberDefinition) {
        this.accessPeer = memberDefinition;
    }

    @Override
    public Node getValue(Environment environment) {
        return (Expression)this.getValue();
    }

    public int getNumber(Context context) {
        return this.number;
    }
}

