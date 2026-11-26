/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.Vector;
import sun.tools.java.BinaryAttribute;
import sun.tools.java.BinaryConstantPool;
import sun.tools.java.BinaryMember;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.javac.Main;

public final class BinaryClass
extends ClassDefinition
implements Constants {
    BinaryConstantPool cpool;
    BinaryAttribute atts;
    Vector dependencies;
    private boolean haveLoadedNested = false;
    private boolean basicCheckDone = false;
    private boolean basicChecking = false;

    public BinaryClass(Object object, ClassDeclaration classDeclaration, int n, ClassDeclaration classDeclaration2, ClassDeclaration[] classDeclarationArray, Vector vector) {
        super(object, 0L, classDeclaration, n, null, null);
        this.dependencies = vector;
        this.superClass = classDeclaration2;
        this.interfaces = classDeclarationArray;
    }

    @Override
    protected void basicCheck(Environment environment) throws ClassNotFound {
        environment.dtEnter("BinaryClass.basicCheck: " + this.getName());
        if (this.basicChecking || this.basicCheckDone) {
            environment.dtExit("BinaryClass.basicCheck: OK " + this.getName());
            return;
        }
        environment.dtEvent("BinaryClass.basicCheck: CHECKING " + this.getName());
        this.basicChecking = true;
        super.basicCheck(environment);
        if (doInheritanceChecks) {
            this.collectInheritedMethods(environment);
        }
        this.basicCheckDone = true;
        this.basicChecking = false;
        environment.dtExit("BinaryClass.basicCheck: " + this.getName());
    }

    public static BinaryClass load(Environment environment, DataInputStream dataInputStream) throws IOException {
        return BinaryClass.load(environment, dataInputStream, -7);
    }

    public static BinaryClass load(Environment environment, DataInputStream dataInputStream, int n) throws IOException {
        Constants constants;
        Constants constants2;
        int n2;
        int n3;
        int n4 = dataInputStream.readInt();
        if (n4 != -889275714) {
            throw new ClassFormatError("wrong magic: " + n4 + ", expected " + -889275714);
        }
        int n5 = dataInputStream.readUnsignedShort();
        int n6 = dataInputStream.readUnsignedShort();
        if (n6 < 45) {
            throw new ClassFormatError(Main.getText("javac.err.version.too.old", String.valueOf(n6)));
        }
        if (n6 > 52 || n6 == 52 && n5 > 0) {
            throw new ClassFormatError(Main.getText("javac.err.version.too.recent", n6 + "." + n5));
        }
        BinaryConstantPool binaryConstantPool = new BinaryConstantPool(dataInputStream);
        Vector vector = binaryConstantPool.getDependencies(environment);
        int n7 = dataInputStream.readUnsignedShort() & 0xE31;
        ClassDeclaration classDeclaration = binaryConstantPool.getDeclaration(environment, dataInputStream.readUnsignedShort());
        ClassDeclaration classDeclaration2 = binaryConstantPool.getDeclaration(environment, dataInputStream.readUnsignedShort());
        ClassDeclaration[] classDeclarationArray = new ClassDeclaration[dataInputStream.readUnsignedShort()];
        for (int i = 0; i < classDeclarationArray.length; ++i) {
            classDeclarationArray[i] = binaryConstantPool.getDeclaration(environment, dataInputStream.readUnsignedShort());
        }
        BinaryClass binaryClass = new BinaryClass(null, classDeclaration, n7, classDeclaration2, classDeclarationArray, vector);
        binaryClass.cpool = binaryConstantPool;
        binaryClass.addDependency(classDeclaration2);
        int n8 = dataInputStream.readUnsignedShort();
        for (n3 = 0; n3 < n8; ++n3) {
            n2 = dataInputStream.readUnsignedShort() & 0xDF;
            Identifier identifier = binaryConstantPool.getIdentifier(dataInputStream.readUnsignedShort());
            constants2 = binaryConstantPool.getType(dataInputStream.readUnsignedShort());
            constants = BinaryAttribute.load(dataInputStream, binaryConstantPool, n);
            binaryClass.addMember(new BinaryMember(binaryClass, n2, (Type)constants2, identifier, (BinaryAttribute)constants));
        }
        n3 = dataInputStream.readUnsignedShort();
        for (n2 = 0; n2 < n3; ++n2) {
            int n9 = dataInputStream.readUnsignedShort() & 0xD3F;
            constants2 = binaryConstantPool.getIdentifier(dataInputStream.readUnsignedShort());
            constants = binaryConstantPool.getType(dataInputStream.readUnsignedShort());
            BinaryAttribute binaryAttribute = BinaryAttribute.load(dataInputStream, binaryConstantPool, n);
            binaryClass.addMember(new BinaryMember(binaryClass, n9, (Type)constants, (Identifier)constants2, binaryAttribute));
        }
        binaryClass.atts = BinaryAttribute.load(dataInputStream, binaryConstantPool, n);
        byte[] byArray = binaryClass.getAttribute(idSourceFile);
        if (byArray != null) {
            DataInputStream dataInputStream2 = new DataInputStream(new ByteArrayInputStream(byArray));
            binaryClass.source = binaryConstantPool.getString(dataInputStream2.readUnsignedShort());
        }
        if ((byArray = binaryClass.getAttribute(idDocumentation)) != null) {
            binaryClass.documentation = new DataInputStream(new ByteArrayInputStream(byArray)).readUTF();
        }
        if (binaryClass.getAttribute(idDeprecated) != null) {
            binaryClass.modifiers |= 0x40000;
        }
        if (binaryClass.getAttribute(idSynthetic) != null) {
            binaryClass.modifiers |= 0x80000;
        }
        return binaryClass;
    }

    public void loadNested(Environment environment) {
        this.loadNested(environment, 0);
    }

    public void loadNested(Environment environment, int n) {
        if (this.haveLoadedNested) {
            environment.dtEvent("loadNested: DUPLICATE CALL SKIPPED");
            return;
        }
        this.haveLoadedNested = true;
        try {
            byte[] byArray = this.getAttribute(idInnerClasses);
            if (byArray != null) {
                this.initInnerClasses(environment, byArray, n);
            }
        } catch (IOException iOException) {
            environment.error(0L, "malformed.attribute", this.getClassDeclaration(), idInnerClasses);
            environment.dtEvent("loadNested: MALFORMED ATTRIBUTE (InnerClasses)");
        }
    }

    private void initInnerClasses(Environment environment, byte[] byArray, int n) throws IOException {
        DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(byArray));
        int n2 = dataInputStream.readUnsignedShort();
        for (int i = 0; i < n2; ++i) {
            ClassDefinition classDefinition;
            boolean bl;
            int n3 = dataInputStream.readUnsignedShort();
            ClassDeclaration classDeclaration = this.cpool.getDeclaration(environment, n3);
            ClassDeclaration classDeclaration2 = null;
            int n4 = dataInputStream.readUnsignedShort();
            if (n4 != 0) {
                classDeclaration2 = this.cpool.getDeclaration(environment, n4);
            }
            Identifier identifier = idNull;
            int n5 = dataInputStream.readUnsignedShort();
            if (n5 != 0) {
                identifier = Identifier.lookup(this.cpool.getString(n5));
            }
            int n6 = dataInputStream.readUnsignedShort();
            boolean bl2 = bl = classDeclaration2 != null && !identifier.equals(idNull) && ((n6 & 2) == 0 || (n & 4) != 0);
            if (!bl) continue;
            Identifier identifier2 = Identifier.lookupInner(classDeclaration2.getName(), identifier);
            Type.tClass(identifier2);
            if (classDeclaration.equals(this.getClassDeclaration())) {
                try {
                    classDefinition = classDeclaration2.getClassDefinition(environment);
                    this.initInner(classDefinition, n6);
                } catch (ClassNotFound classNotFound) {}
                continue;
            }
            if (!classDeclaration2.equals(this.getClassDeclaration())) continue;
            try {
                classDefinition = classDeclaration.getClassDefinition(environment);
                this.initOuter(classDefinition, n6);
                continue;
            } catch (ClassNotFound classNotFound) {
                // empty catch block
            }
        }
    }

    private void initInner(ClassDefinition classDefinition, int n) {
        if (this.getOuterClass() != null) {
            return;
        }
        if ((n & 2) != 0) {
            n &= 0xFFFFFFFA;
        } else if ((n & 4) != 0) {
            n &= 0xFFFFFFFE;
        }
        if ((n & 0x200) != 0) {
            n |= 0x408;
        }
        if (classDefinition.isInterface()) {
            n |= 9;
            n &= 0xFFFFFFF9;
        }
        this.modifiers = n;
        this.setOuterClass(classDefinition);
        for (MemberDefinition memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (!memberDefinition.isUplevelValue() || !classDefinition.getType().equals(memberDefinition.getType()) || !memberDefinition.getName().toString().startsWith("this$")) continue;
            this.setOuterMember(memberDefinition);
        }
    }

    private void initOuter(ClassDefinition classDefinition, int n) {
        if (classDefinition instanceof BinaryClass) {
            ((BinaryClass)classDefinition).initInner(this, n);
        }
        this.addMember(new BinaryMember(classDefinition));
    }

    public void write(Environment environment, OutputStream outputStream2) throws IOException {
        String string;
        String string2;
        MemberDefinition memberDefinition;
        int n;
        DataOutputStream dataOutputStream = new DataOutputStream(outputStream2);
        dataOutputStream.writeInt(-889275714);
        dataOutputStream.writeShort(environment.getMinorVersion());
        dataOutputStream.writeShort(environment.getMajorVersion());
        this.cpool.write(dataOutputStream, environment);
        dataOutputStream.writeShort(this.getModifiers() & 0xE31);
        dataOutputStream.writeShort(this.cpool.indexObject(this.getClassDeclaration(), environment));
        dataOutputStream.writeShort(this.getSuperClass() != null ? this.cpool.indexObject(this.getSuperClass(), environment) : 0);
        dataOutputStream.writeShort(this.interfaces.length);
        for (n = 0; n < this.interfaces.length; ++n) {
            dataOutputStream.writeShort(this.cpool.indexObject(this.interfaces[n], environment));
        }
        n = 0;
        int n2 = 0;
        for (memberDefinition = this.firstMember; memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (memberDefinition.isMethod()) {
                ++n2;
                continue;
            }
            ++n;
        }
        dataOutputStream.writeShort(n);
        for (memberDefinition = this.firstMember; memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (memberDefinition.isMethod()) continue;
            dataOutputStream.writeShort(memberDefinition.getModifiers() & 0xDF);
            string2 = memberDefinition.getName().toString();
            string = memberDefinition.getType().getTypeSignature();
            dataOutputStream.writeShort(this.cpool.indexString(string2, environment));
            dataOutputStream.writeShort(this.cpool.indexString(string, environment));
            BinaryAttribute.write(((BinaryMember)memberDefinition).atts, dataOutputStream, this.cpool, environment);
        }
        dataOutputStream.writeShort(n2);
        for (memberDefinition = this.firstMember; memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (!memberDefinition.isMethod()) continue;
            dataOutputStream.writeShort(memberDefinition.getModifiers() & 0xD3F);
            string2 = memberDefinition.getName().toString();
            string = memberDefinition.getType().getTypeSignature();
            dataOutputStream.writeShort(this.cpool.indexString(string2, environment));
            dataOutputStream.writeShort(this.cpool.indexString(string, environment));
            BinaryAttribute.write(((BinaryMember)memberDefinition).atts, dataOutputStream, this.cpool, environment);
        }
        BinaryAttribute.write(this.atts, dataOutputStream, this.cpool, environment);
        dataOutputStream.flush();
    }

    public Enumeration getDependencies() {
        return this.dependencies.elements();
    }

    @Override
    public void addDependency(ClassDeclaration classDeclaration) {
        if (classDeclaration != null && !this.dependencies.contains(classDeclaration)) {
            this.dependencies.addElement(classDeclaration);
        }
    }

    public BinaryConstantPool getConstants() {
        return this.cpool;
    }

    public byte[] getAttribute(Identifier identifier) {
        BinaryAttribute binaryAttribute = this.atts;
        while (binaryAttribute != null) {
            if (binaryAttribute.name.equals(identifier)) {
                return binaryAttribute.data;
            }
            binaryAttribute = binaryAttribute.next;
        }
        return null;
    }
}

