/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

import java.io.OutputStream;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Hashtable;
import sun.rmi.rmic.Main;
import sun.rmi.rmic.iiop.ClassPathLoader;
import sun.rmi.rmic.iiop.Constants;
import sun.rmi.rmic.iiop.ContextStack;
import sun.rmi.rmic.iiop.DirectoryLoader;
import sun.rmi.rmic.iiop.NameContext;
import sun.rmi.rmic.iiop.Type;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.ClassPath;

public class BatchEnvironment
extends sun.rmi.rmic.BatchEnvironment
implements Constants {
    private boolean parseNonConforming = false;
    private boolean standardPackage;
    HashSet alreadyChecked = new HashSet();
    Hashtable allTypes = new Hashtable(3001, 0.5f);
    Hashtable invalidTypes = new Hashtable(256, 0.5f);
    DirectoryLoader loader = null;
    ClassPathLoader classPathLoader = null;
    Hashtable nameContexts = null;
    Hashtable namesCache = new Hashtable();
    NameContext modulesContext = new NameContext(false);
    ClassDefinition defRemote = null;
    ClassDefinition defError = null;
    ClassDefinition defException = null;
    ClassDefinition defRemoteException = null;
    ClassDefinition defCorbaObject = null;
    ClassDefinition defSerializable = null;
    ClassDefinition defExternalizable = null;
    ClassDefinition defThrowable = null;
    ClassDefinition defRuntimeException = null;
    ClassDefinition defIDLEntity = null;
    ClassDefinition defValueBase = null;
    sun.tools.java.Type typeRemoteException = null;
    sun.tools.java.Type typeIOException = null;
    sun.tools.java.Type typeException = null;
    sun.tools.java.Type typeThrowable = null;
    ContextStack contextStack = null;

    public BatchEnvironment(OutputStream outputStream2, ClassPath classPath, Main main) {
        super(outputStream2, classPath, main);
        try {
            this.defRemote = this.getClassDeclaration(idRemote).getClassDefinition(this);
            this.defError = this.getClassDeclaration(idJavaLangError).getClassDefinition(this);
            this.defException = this.getClassDeclaration(idJavaLangException).getClassDefinition(this);
            this.defRemoteException = this.getClassDeclaration(idRemoteException).getClassDefinition(this);
            this.defCorbaObject = this.getClassDeclaration(idCorbaObject).getClassDefinition(this);
            this.defSerializable = this.getClassDeclaration(idJavaIoSerializable).getClassDefinition(this);
            this.defRuntimeException = this.getClassDeclaration(idJavaLangRuntimeException).getClassDefinition(this);
            this.defExternalizable = this.getClassDeclaration(idJavaIoExternalizable).getClassDefinition(this);
            this.defThrowable = this.getClassDeclaration(idJavaLangThrowable).getClassDefinition(this);
            this.defIDLEntity = this.getClassDeclaration(idIDLEntity).getClassDefinition(this);
            this.defValueBase = this.getClassDeclaration(idValueBase).getClassDefinition(this);
            this.typeRemoteException = this.defRemoteException.getClassDeclaration().getType();
            this.typeException = this.defException.getClassDeclaration().getType();
            this.typeIOException = this.getClassDeclaration(idJavaIoIOException).getType();
            this.typeThrowable = this.getClassDeclaration(idJavaLangThrowable).getType();
            this.classPathLoader = new ClassPathLoader(classPath);
        } catch (ClassNotFound classNotFound) {
            this.error(0L, "rmic.class.not.found", classNotFound.name);
            throw new Error();
        }
    }

    public boolean getParseNonConforming() {
        return this.parseNonConforming;
    }

    public void setParseNonConforming(boolean bl) {
        if (bl && !this.parseNonConforming) {
            this.reset();
        }
        this.parseNonConforming = bl;
    }

    void setStandardPackage(boolean bl) {
        this.standardPackage = bl;
    }

    boolean getStandardPackage() {
        return this.standardPackage;
    }

    @Override
    public void reset() {
        Object object2;
        Enumeration enumeration = this.allTypes.elements();
        while (enumeration.hasMoreElements()) {
            object2 = (Type)enumeration.nextElement();
            ((Type)object2).destroy();
        }
        enumeration = this.invalidTypes.keys();
        while (enumeration.hasMoreElements()) {
            object2 = (Type)enumeration.nextElement();
            ((Type)object2).destroy();
        }
        for (Object object2 : this.alreadyChecked) {
            ((Type)object2).destroy();
        }
        if (this.contextStack != null) {
            this.contextStack.clear();
        }
        if (this.nameContexts != null) {
            enumeration = this.nameContexts.elements();
            while (enumeration.hasMoreElements()) {
                object2 = (NameContext)enumeration.nextElement();
                ((NameContext)object2).clear();
            }
            this.nameContexts.clear();
        }
        this.allTypes.clear();
        this.invalidTypes.clear();
        this.alreadyChecked.clear();
        this.namesCache.clear();
        this.modulesContext.clear();
        this.loader = null;
        this.parseNonConforming = false;
    }

    @Override
    public void shutdown() {
        if (this.alreadyChecked != null) {
            this.reset();
            this.alreadyChecked = null;
            this.allTypes = null;
            this.invalidTypes = null;
            this.nameContexts = null;
            this.namesCache = null;
            this.modulesContext = null;
            this.defRemote = null;
            this.defError = null;
            this.defException = null;
            this.defRemoteException = null;
            this.defCorbaObject = null;
            this.defSerializable = null;
            this.defExternalizable = null;
            this.defThrowable = null;
            this.defRuntimeException = null;
            this.defIDLEntity = null;
            this.defValueBase = null;
            this.typeRemoteException = null;
            this.typeIOException = null;
            this.typeException = null;
            this.typeThrowable = null;
            super.shutdown();
        }
    }
}

