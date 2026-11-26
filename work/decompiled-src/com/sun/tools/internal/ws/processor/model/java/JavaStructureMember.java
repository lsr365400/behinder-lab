/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model.java;

import com.sun.tools.internal.ws.processor.model.java.JavaType;

public class JavaStructureMember {
    private String name;
    private JavaType type;
    private boolean isPublic = false;
    private boolean isInherited = false;
    private String readMethod;
    private String writeMethod;
    private String declaringClass;
    private Object owner;
    private int constructorPos;

    public JavaStructureMember() {
    }

    public JavaStructureMember(String name, JavaType type, Object owner) {
        this(name, type, owner, false);
    }

    public JavaStructureMember(String name, JavaType type, Object owner, boolean isPublic) {
        this.name = name;
        this.type = type;
        this.owner = owner;
        this.isPublic = isPublic;
        this.constructorPos = -1;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String s) {
        this.name = s;
    }

    public JavaType getType() {
        return this.type;
    }

    public void setType(JavaType t2) {
        this.type = t2;
    }

    public boolean isPublic() {
        return this.isPublic;
    }

    public void setPublic(boolean b) {
        this.isPublic = b;
    }

    public boolean isInherited() {
        return this.isInherited;
    }

    public void setInherited(boolean b) {
        this.isInherited = b;
    }

    public String getReadMethod() {
        return this.readMethod;
    }

    public void setReadMethod(String readMethod) {
        this.readMethod = readMethod;
    }

    public String getWriteMethod() {
        return this.writeMethod;
    }

    public void setWriteMethod(String writeMethod) {
        this.writeMethod = writeMethod;
    }

    public String getDeclaringClass() {
        return this.declaringClass;
    }

    public void setDeclaringClass(String declaringClass) {
        this.declaringClass = declaringClass;
    }

    public Object getOwner() {
        return this.owner;
    }

    public void setOwner(Object owner) {
        this.owner = owner;
    }

    public int getConstructorPos() {
        return this.constructorPos;
    }

    public void setConstructorPos(int idx) {
        this.constructorPos = idx;
    }
}

