/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.Arguments;
import com.sun.tools.corba.se.idl.GenFactory;
import com.sun.tools.corba.se.idl.toJavaPortable.DefaultFactory;
import com.sun.tools.corba.se.idl.toJavaPortable.Helper;
import com.sun.tools.corba.se.idl.toJavaPortable.Helper24;
import com.sun.tools.corba.se.idl.toJavaPortable.Holder;
import com.sun.tools.corba.se.idl.toJavaPortable.Skeleton;
import com.sun.tools.corba.se.idl.toJavaPortable.Stub;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import com.sun.tools.corba.se.idl.toJavaPortable.ValueFactory;

public class Factories
extends com.sun.tools.corba.se.idl.Factories {
    static String[] keywords = new String[]{"abstract", "break", "byte", "catch", "class", "continue", "do", "else", "extends", "false", "final", "finally", "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "native", "new", "null", "operator", "outer", "package", "private", "protected", "public", "return", "static", "super", "synchronized", "this", "throw", "throws", "transient", "true", "try", "volatile", "while", "+Helper", "+Holder", "+Package", "clone", "equals", "finalize", "getClass", "hashCode", "notify", "notifyAll", "toString", "wait"};
    private Helper _helper = null;
    private ValueFactory _valueFactory = null;
    private DefaultFactory _defaultFactory = null;
    private Holder _holder = new Holder();
    private Skeleton _skeleton = new Skeleton();
    private Stub _stub = new Stub();

    @Override
    public GenFactory genFactory() {
        return new com.sun.tools.corba.se.idl.toJavaPortable.GenFactory();
    }

    @Override
    public Arguments arguments() {
        return new com.sun.tools.corba.se.idl.toJavaPortable.Arguments();
    }

    @Override
    public String[] languageKeywords() {
        return keywords;
    }

    public Helper helper() {
        if (this._helper == null) {
            this._helper = Util.corbaLevel(2.4f, 99.0f) ? new Helper24() : new Helper();
        }
        return this._helper;
    }

    public ValueFactory valueFactory() {
        if (this._valueFactory == null && Util.corbaLevel(2.4f, 99.0f)) {
            this._valueFactory = new ValueFactory();
        }
        return this._valueFactory;
    }

    public DefaultFactory defaultFactory() {
        if (this._defaultFactory == null && Util.corbaLevel(2.4f, 99.0f)) {
            this._defaultFactory = new DefaultFactory();
        }
        return this._defaultFactory;
    }

    public Holder holder() {
        return this._holder;
    }

    public Skeleton skeleton() {
        return this._skeleton;
    }

    public Stub stub() {
        return this._stub;
    }
}

