/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic;

import com.sun.corba.se.impl.util.Utility;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import sun.rmi.rmic.BatchEnvironment;
import sun.rmi.rmic.Generator;
import sun.rmi.rmic.IndentingWriter;
import sun.rmi.rmic.Main;
import sun.rmi.rmic.Names;
import sun.rmi.rmic.RMIConstants;
import sun.rmi.rmic.RemoteClass;
import sun.rmi.rmic.Util;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassFile;
import sun.tools.java.ClassNotFound;
import sun.tools.java.Identifier;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;

public class RMIGenerator
implements RMIConstants,
Generator {
    private static final Hashtable<String, Integer> versionOptions = new Hashtable();
    private BatchEnvironment env;
    private RemoteClass remoteClass;
    private int version;
    private RemoteClass.Method[] remoteMethods;
    private Identifier remoteClassName;
    private Identifier stubClassName;
    private Identifier skeletonClassName;
    private ClassDefinition cdef;
    private File destDir;
    private File stubFile;
    private File skeletonFile;
    private String[] methodFieldNames;
    private ClassDefinition defException;
    private ClassDefinition defRemoteException;
    private ClassDefinition defRuntimeException;

    public RMIGenerator() {
        this.version = 3;
    }

    @Override
    public boolean parseArgs(String[] stringArray, Main main) {
        String string = null;
        for (int i = 0; i < stringArray.length; ++i) {
            String string2;
            if (stringArray[i] == null || !versionOptions.containsKey(string2 = stringArray[i].toLowerCase())) continue;
            if (string != null && !string.equals(string2)) {
                main.error("rmic.cannot.use.both", string, string2);
                return false;
            }
            string = string2;
            this.version = versionOptions.get(string2);
            stringArray[i] = null;
        }
        return true;
    }

    @Override
    public void generate(BatchEnvironment batchEnvironment, ClassDefinition classDefinition, File file) {
        RMIGenerator rMIGenerator;
        RemoteClass remoteClass = RemoteClass.forClass(batchEnvironment, classDefinition);
        if (remoteClass == null) {
            return;
        }
        try {
            rMIGenerator = new RMIGenerator(batchEnvironment, classDefinition, file, remoteClass, this.version);
        } catch (ClassNotFound classNotFound) {
            batchEnvironment.error(0L, "rmic.class.not.found", classNotFound.name);
            return;
        }
        rMIGenerator.generate();
    }

    private void generate() {
        Object object;
        this.env.addGeneratedFile(this.stubFile);
        try {
            object = new IndentingWriter(new OutputStreamWriter(new FileOutputStream(this.stubFile)));
            this.writeStub((IndentingWriter)object);
            ((BufferedWriter)object).close();
            if (this.env.verbose()) {
                this.env.output(Main.getText("rmic.wrote", this.stubFile.getPath()));
            }
            this.env.parseFile(new ClassFile(this.stubFile));
        } catch (IOException iOException) {
            this.env.error(0L, "cant.write", this.stubFile.toString());
            return;
        }
        if (this.version == 1 || this.version == 2) {
            this.env.addGeneratedFile(this.skeletonFile);
            try {
                object = new IndentingWriter(new OutputStreamWriter(new FileOutputStream(this.skeletonFile)));
                this.writeSkeleton((IndentingWriter)object);
                ((BufferedWriter)object).close();
                if (this.env.verbose()) {
                    this.env.output(Main.getText("rmic.wrote", this.skeletonFile.getPath()));
                }
                this.env.parseFile(new ClassFile(this.skeletonFile));
            } catch (IOException iOException) {
                this.env.error(0L, "cant.write", this.stubFile.toString());
                return;
            }
        } else {
            object = Util.getOutputDirectoryFor(this.remoteClassName, this.destDir, this.env);
            File file = new File((File)object, this.skeletonClassName.getName().toString() + ".class");
            this.skeletonFile.delete();
            file.delete();
        }
    }

    protected static File sourceFileForClass(Identifier identifier, Identifier identifier2, File file, BatchEnvironment batchEnvironment) {
        String string;
        File file2;
        File file3 = Util.getOutputDirectoryFor(identifier, file, batchEnvironment);
        String string2 = Names.mangleClass(identifier2).getName().toString();
        if (string2.endsWith("_Skel") && (file2 = new File(file3, Utility.tieName(string = identifier.getName().toString()) + ".class")).exists() && !batchEnvironment.getMain().iiopGeneration) {
            batchEnvironment.error(0L, "warn.rmic.tie.found", string, file2.getAbsolutePath());
        }
        string = string2 + ".java";
        return new File(file3, string);
    }

    private RMIGenerator(BatchEnvironment batchEnvironment, ClassDefinition classDefinition, File file, RemoteClass remoteClass, int n) throws ClassNotFound {
        this.destDir = file;
        this.cdef = classDefinition;
        this.env = batchEnvironment;
        this.remoteClass = remoteClass;
        this.version = n;
        this.remoteMethods = remoteClass.getRemoteMethods();
        this.remoteClassName = remoteClass.getName();
        this.stubClassName = Names.stubFor(this.remoteClassName);
        this.skeletonClassName = Names.skeletonFor(this.remoteClassName);
        this.methodFieldNames = RMIGenerator.nameMethodFields(this.remoteMethods);
        this.stubFile = RMIGenerator.sourceFileForClass(this.remoteClassName, this.stubClassName, file, batchEnvironment);
        this.skeletonFile = RMIGenerator.sourceFileForClass(this.remoteClassName, this.skeletonClassName, file, batchEnvironment);
        this.defException = batchEnvironment.getClassDeclaration(idJavaLangException).getClassDefinition(batchEnvironment);
        this.defRemoteException = batchEnvironment.getClassDeclaration(idRemoteException).getClassDefinition(batchEnvironment);
        this.defRuntimeException = batchEnvironment.getClassDeclaration(idJavaLangRuntimeException).getClassDefinition(batchEnvironment);
    }

    private void writeStub(IndentingWriter indentingWriter) throws IOException {
        int n;
        indentingWriter.pln("// Stub class generated by rmic, do not edit.");
        indentingWriter.pln("// Contents subject to change without notice.");
        indentingWriter.pln();
        if (this.remoteClassName.isQualified()) {
            indentingWriter.pln("package " + this.remoteClassName.getQualifier() + ";");
            indentingWriter.pln();
        }
        indentingWriter.plnI("public final class " + Names.mangleClass(this.stubClassName.getName()));
        indentingWriter.pln("extends " + idRemoteStub);
        ClassDefinition[] classDefinitionArray = this.remoteClass.getRemoteInterfaces();
        if (classDefinitionArray.length > 0) {
            indentingWriter.p("implements ");
            for (n = 0; n < classDefinitionArray.length; ++n) {
                if (n > 0) {
                    indentingWriter.p(", ");
                }
                indentingWriter.p(classDefinitionArray[n].getName().toString());
            }
            indentingWriter.pln();
        }
        indentingWriter.pOlnI("{");
        if (this.version == 1 || this.version == 2) {
            this.writeOperationsArray(indentingWriter);
            indentingWriter.pln();
            this.writeInterfaceHash(indentingWriter);
            indentingWriter.pln();
        }
        if (this.version == 2 || this.version == 3) {
            indentingWriter.pln("private static final long serialVersionUID = 2;");
            indentingWriter.pln();
            if (this.methodFieldNames.length > 0) {
                if (this.version == 2) {
                    indentingWriter.pln("private static boolean useNewInvoke;");
                }
                this.writeMethodFieldDeclarations(indentingWriter);
                indentingWriter.pln();
                indentingWriter.plnI("static {");
                indentingWriter.plnI("try {");
                if (this.version == 2) {
                    indentingWriter.plnI(idRemoteRef + ".class.getMethod(\"invoke\",");
                    indentingWriter.plnI("new java.lang.Class[] {");
                    indentingWriter.pln(idRemote + ".class,");
                    indentingWriter.pln("java.lang.reflect.Method.class,");
                    indentingWriter.pln("java.lang.Object[].class,");
                    indentingWriter.pln("long.class");
                    indentingWriter.pOln("});");
                    indentingWriter.pO();
                    indentingWriter.pln("useNewInvoke = true;");
                }
                this.writeMethodFieldInitializers(indentingWriter);
                indentingWriter.pOlnI("} catch (java.lang.NoSuchMethodException e) {");
                if (this.version == 2) {
                    indentingWriter.pln("useNewInvoke = false;");
                } else {
                    indentingWriter.plnI("throw new java.lang.NoSuchMethodError(");
                    indentingWriter.pln("\"stub class initialization failed\");");
                    indentingWriter.pO();
                }
                indentingWriter.pOln("}");
                indentingWriter.pOln("}");
                indentingWriter.pln();
            }
        }
        this.writeStubConstructors(indentingWriter);
        indentingWriter.pln();
        if (this.remoteMethods.length > 0) {
            indentingWriter.pln("// methods from remote interfaces");
            for (n = 0; n < this.remoteMethods.length; ++n) {
                indentingWriter.pln();
                this.writeStubMethod(indentingWriter, n);
            }
        }
        indentingWriter.pOln("}");
    }

    private void writeStubConstructors(IndentingWriter indentingWriter) throws IOException {
        indentingWriter.pln("// constructors");
        if (this.version == 1 || this.version == 2) {
            indentingWriter.plnI("public " + Names.mangleClass(this.stubClassName.getName()) + "() {");
            indentingWriter.pln("super();");
            indentingWriter.pOln("}");
        }
        indentingWriter.plnI("public " + Names.mangleClass(this.stubClassName.getName()) + "(" + idRemoteRef + " ref) {");
        indentingWriter.pln("super(ref);");
        indentingWriter.pOln("}");
    }

    private void writeStubMethod(IndentingWriter indentingWriter, int n) throws IOException {
        int n2;
        int n3;
        RemoteClass.Method method = this.remoteMethods[n];
        Identifier identifier = method.getName();
        Type type = method.getType();
        Type[] typeArray = type.getArgumentTypes();
        String[] stringArray = RMIGenerator.nameParameters(typeArray);
        Type type2 = type.getReturnType();
        ClassDeclaration[] classDeclarationArray = method.getExceptions();
        indentingWriter.pln("// implementation of " + type.typeString(identifier.toString(), true, false));
        indentingWriter.p("public " + type2 + " " + identifier + "(");
        for (n3 = 0; n3 < typeArray.length; ++n3) {
            if (n3 > 0) {
                indentingWriter.p(", ");
            }
            indentingWriter.p(typeArray[n3] + " " + stringArray[n3]);
        }
        indentingWriter.plnI(")");
        if (classDeclarationArray.length > 0) {
            indentingWriter.p("throws ");
            for (n3 = 0; n3 < classDeclarationArray.length; ++n3) {
                if (n3 > 0) {
                    indentingWriter.p(", ");
                }
                indentingWriter.p(classDeclarationArray[n3].getName().toString());
            }
            indentingWriter.pln();
        }
        indentingWriter.pOlnI("{");
        Vector<ClassDefinition> vector = this.computeUniqueCatchList(classDeclarationArray);
        if (vector.size() > 0) {
            indentingWriter.plnI("try {");
        }
        if (this.version == 2) {
            indentingWriter.plnI("if (useNewInvoke) {");
        }
        if (this.version == 2 || this.version == 3) {
            if (!type2.isType(11)) {
                indentingWriter.p("Object $result = ");
            }
            indentingWriter.p("ref.invoke(this, " + this.methodFieldNames[n] + ", ");
            if (typeArray.length > 0) {
                indentingWriter.p("new java.lang.Object[] {");
                for (n2 = 0; n2 < typeArray.length; ++n2) {
                    if (n2 > 0) {
                        indentingWriter.p(", ");
                    }
                    indentingWriter.p(RMIGenerator.wrapArgumentCode(typeArray[n2], stringArray[n2]));
                }
                indentingWriter.p("}");
            } else {
                indentingWriter.p("null");
            }
            indentingWriter.pln(", " + method.getMethodHash() + "L);");
            if (!type2.isType(11)) {
                indentingWriter.pln("return " + RMIGenerator.unwrapArgumentCode(type2, "$result") + ";");
            }
        }
        if (this.version == 2) {
            indentingWriter.pOlnI("} else {");
        }
        if (this.version == 1 || this.version == 2) {
            indentingWriter.pln(idRemoteCall + " call = ref.newCall((" + idRemoteObject + ") this, operations, " + n + ", interfaceHash);");
            if (typeArray.length > 0) {
                indentingWriter.plnI("try {");
                indentingWriter.pln("java.io.ObjectOutput out = call.getOutputStream();");
                RMIGenerator.writeMarshalArguments(indentingWriter, "out", typeArray, stringArray);
                indentingWriter.pOlnI("} catch (java.io.IOException e) {");
                indentingWriter.pln("throw new " + idMarshalException + "(\"error marshalling arguments\", e);");
                indentingWriter.pOln("}");
            }
            indentingWriter.pln("ref.invoke(call);");
            if (type2.isType(11)) {
                indentingWriter.pln("ref.done(call);");
            } else {
                indentingWriter.pln(type2 + " $result;");
                indentingWriter.plnI("try {");
                indentingWriter.pln("java.io.ObjectInput in = call.getInputStream();");
                n2 = RMIGenerator.writeUnmarshalArgument(indentingWriter, "in", type2, "$result") ? 1 : 0;
                indentingWriter.pln(";");
                indentingWriter.pOlnI("} catch (java.io.IOException e) {");
                indentingWriter.pln("throw new " + idUnmarshalException + "(\"error unmarshalling return\", e);");
                if (n2 != 0) {
                    indentingWriter.pOlnI("} catch (java.lang.ClassNotFoundException e) {");
                    indentingWriter.pln("throw new " + idUnmarshalException + "(\"error unmarshalling return\", e);");
                }
                indentingWriter.pOlnI("} finally {");
                indentingWriter.pln("ref.done(call);");
                indentingWriter.pOln("}");
                indentingWriter.pln("return $result;");
            }
        }
        if (this.version == 2) {
            indentingWriter.pOln("}");
        }
        if (vector.size() > 0) {
            Enumeration<ClassDefinition> enumeration = vector.elements();
            while (enumeration.hasMoreElements()) {
                ClassDefinition classDefinition = enumeration.nextElement();
                indentingWriter.pOlnI("} catch (" + classDefinition.getName() + " e) {");
                indentingWriter.pln("throw e;");
            }
            indentingWriter.pOlnI("} catch (java.lang.Exception e) {");
            indentingWriter.pln("throw new " + idUnexpectedException + "(\"undeclared checked exception\", e);");
            indentingWriter.pOln("}");
        }
        indentingWriter.pOln("}");
    }

    private Vector<ClassDefinition> computeUniqueCatchList(ClassDeclaration[] classDeclarationArray) {
        Vector<ClassDefinition> vector = new Vector<ClassDefinition>();
        vector.addElement(this.defRuntimeException);
        vector.addElement(this.defRemoteException);
        block2: for (int i = 0; i < classDeclarationArray.length; ++i) {
            ClassDeclaration classDeclaration = classDeclarationArray[i];
            try {
                if (this.defException.subClassOf(this.env, classDeclaration)) {
                    vector.clear();
                    break;
                }
                if (!this.defException.superClassOf(this.env, classDeclaration)) continue;
                int n = 0;
                while (n < vector.size()) {
                    ClassDefinition classDefinition = vector.elementAt(n);
                    if (classDefinition.superClassOf(this.env, classDeclaration)) continue block2;
                    if (classDefinition.subClassOf(this.env, classDeclaration)) {
                        vector.removeElementAt(n);
                        continue;
                    }
                    ++n;
                }
                vector.addElement(classDeclaration.getClassDefinition(this.env));
                continue;
            } catch (ClassNotFound classNotFound) {
                this.env.error(0L, "class.not.found", classNotFound.name, classDeclaration.getName());
            }
        }
        return vector;
    }

    private void writeSkeleton(IndentingWriter indentingWriter) throws IOException {
        int n;
        if (this.version == 3) {
            throw new Error("should not generate skeleton for version");
        }
        indentingWriter.pln("// Skeleton class generated by rmic, do not edit.");
        indentingWriter.pln("// Contents subject to change without notice.");
        indentingWriter.pln();
        if (this.remoteClassName.isQualified()) {
            indentingWriter.pln("package " + this.remoteClassName.getQualifier() + ";");
            indentingWriter.pln();
        }
        indentingWriter.plnI("public final class " + Names.mangleClass(this.skeletonClassName.getName()));
        indentingWriter.pln("implements " + idSkeleton);
        indentingWriter.pOlnI("{");
        this.writeOperationsArray(indentingWriter);
        indentingWriter.pln();
        this.writeInterfaceHash(indentingWriter);
        indentingWriter.pln();
        indentingWriter.plnI("public " + idOperation + "[] getOperations() {");
        indentingWriter.pln("return (" + idOperation + "[]) operations.clone();");
        indentingWriter.pOln("}");
        indentingWriter.pln();
        indentingWriter.plnI("public void dispatch(" + idRemote + " obj, " + idRemoteCall + " call, int opnum, long hash)");
        indentingWriter.pln("throws java.lang.Exception");
        indentingWriter.pOlnI("{");
        if (this.version == 2) {
            indentingWriter.plnI("if (opnum < 0) {");
            if (this.remoteMethods.length > 0) {
                for (n = 0; n < this.remoteMethods.length; ++n) {
                    if (n > 0) {
                        indentingWriter.pO("} else ");
                    }
                    indentingWriter.plnI("if (hash == " + this.remoteMethods[n].getMethodHash() + "L) {");
                    indentingWriter.pln("opnum = " + n + ";");
                }
                indentingWriter.pOlnI("} else {");
            }
            indentingWriter.pln("throw new " + idUnmarshalException + "(\"invalid method hash\");");
            if (this.remoteMethods.length > 0) {
                indentingWriter.pOln("}");
            }
            indentingWriter.pOlnI("} else {");
        }
        indentingWriter.plnI("if (hash != interfaceHash)");
        indentingWriter.pln("throw new " + idSkeletonMismatchException + "(\"interface hash mismatch\");");
        indentingWriter.pO();
        if (this.version == 2) {
            indentingWriter.pOln("}");
        }
        indentingWriter.pln();
        indentingWriter.pln(this.remoteClassName + " server = (" + this.remoteClassName + ") obj;");
        indentingWriter.plnI("switch (opnum) {");
        for (n = 0; n < this.remoteMethods.length; ++n) {
            this.writeSkeletonDispatchCase(indentingWriter, n);
        }
        indentingWriter.pOlnI("default:");
        indentingWriter.pln("throw new " + idUnmarshalException + "(\"invalid method number\");");
        indentingWriter.pOln("}");
        indentingWriter.pOln("}");
        indentingWriter.pOln("}");
    }

    private void writeSkeletonDispatchCase(IndentingWriter indentingWriter, int n) throws IOException {
        int n2;
        RemoteClass.Method method = this.remoteMethods[n];
        Identifier identifier = method.getName();
        Type type = method.getType();
        Type[] typeArray = type.getArgumentTypes();
        String[] stringArray = RMIGenerator.nameParameters(typeArray);
        Type type2 = type.getReturnType();
        indentingWriter.pOlnI("case " + n + ": // " + type.typeString(identifier.toString(), true, false));
        indentingWriter.pOlnI("{");
        if (typeArray.length > 0) {
            for (n2 = 0; n2 < typeArray.length; ++n2) {
                indentingWriter.pln(typeArray[n2] + " " + stringArray[n2] + ";");
            }
            indentingWriter.plnI("try {");
            indentingWriter.pln("java.io.ObjectInput in = call.getInputStream();");
            n2 = RMIGenerator.writeUnmarshalArguments(indentingWriter, "in", typeArray, stringArray) ? 1 : 0;
            indentingWriter.pOlnI("} catch (java.io.IOException e) {");
            indentingWriter.pln("throw new " + idUnmarshalException + "(\"error unmarshalling arguments\", e);");
            if (n2 != 0) {
                indentingWriter.pOlnI("} catch (java.lang.ClassNotFoundException e) {");
                indentingWriter.pln("throw new " + idUnmarshalException + "(\"error unmarshalling arguments\", e);");
            }
            indentingWriter.pOlnI("} finally {");
            indentingWriter.pln("call.releaseInputStream();");
            indentingWriter.pOln("}");
        } else {
            indentingWriter.pln("call.releaseInputStream();");
        }
        if (!type2.isType(11)) {
            indentingWriter.p(type2 + " $result = ");
        }
        indentingWriter.p("server." + identifier + "(");
        for (n2 = 0; n2 < stringArray.length; ++n2) {
            if (n2 > 0) {
                indentingWriter.p(", ");
            }
            indentingWriter.p(stringArray[n2]);
        }
        indentingWriter.pln(");");
        indentingWriter.plnI("try {");
        if (!type2.isType(11)) {
            indentingWriter.p("java.io.ObjectOutput out = ");
        }
        indentingWriter.pln("call.getResultStream(true);");
        if (!type2.isType(11)) {
            RMIGenerator.writeMarshalArgument(indentingWriter, "out", type2, "$result");
            indentingWriter.pln(";");
        }
        indentingWriter.pOlnI("} catch (java.io.IOException e) {");
        indentingWriter.pln("throw new " + idMarshalException + "(\"error marshalling return\", e);");
        indentingWriter.pOln("}");
        indentingWriter.pln("break;");
        indentingWriter.pOlnI("}");
        indentingWriter.pln();
    }

    private void writeOperationsArray(IndentingWriter indentingWriter) throws IOException {
        indentingWriter.plnI("private static final " + idOperation + "[] operations = {");
        for (int i = 0; i < this.remoteMethods.length; ++i) {
            if (i > 0) {
                indentingWriter.pln(",");
            }
            indentingWriter.p("new " + idOperation + "(\"" + this.remoteMethods[i].getOperationString() + "\")");
        }
        indentingWriter.pln();
        indentingWriter.pOln("};");
    }

    private void writeInterfaceHash(IndentingWriter indentingWriter) throws IOException {
        indentingWriter.pln("private static final long interfaceHash = " + this.remoteClass.getInterfaceHash() + "L;");
    }

    private void writeMethodFieldDeclarations(IndentingWriter indentingWriter) throws IOException {
        for (int i = 0; i < this.methodFieldNames.length; ++i) {
            indentingWriter.pln("private static java.lang.reflect.Method " + this.methodFieldNames[i] + ";");
        }
    }

    private void writeMethodFieldInitializers(IndentingWriter indentingWriter) throws IOException {
        for (int i = 0; i < this.methodFieldNames.length; ++i) {
            indentingWriter.p(this.methodFieldNames[i] + " = ");
            RemoteClass.Method method = this.remoteMethods[i];
            MemberDefinition memberDefinition = method.getMemberDefinition();
            Identifier identifier = method.getName();
            Type type = method.getType();
            Type[] typeArray = type.getArgumentTypes();
            indentingWriter.p(memberDefinition.getClassDefinition().getName() + ".class.getMethod(\"" + identifier + "\", new java.lang.Class[] {");
            for (int j = 0; j < typeArray.length; ++j) {
                if (j > 0) {
                    indentingWriter.p(", ");
                }
                indentingWriter.p(typeArray[j] + ".class");
            }
            indentingWriter.pln("});");
        }
    }

    private static String[] nameMethodFields(RemoteClass.Method[] methodArray) {
        String[] stringArray = new String[methodArray.length];
        for (int i = 0; i < stringArray.length; ++i) {
            stringArray[i] = "$method_" + methodArray[i].getName() + "_" + i;
        }
        return stringArray;
    }

    private static String[] nameParameters(Type[] typeArray) {
        String[] stringArray = new String[typeArray.length];
        for (int i = 0; i < stringArray.length; ++i) {
            stringArray[i] = "$param_" + RMIGenerator.generateNameFromType(typeArray[i]) + "_" + (i + 1);
        }
        return stringArray;
    }

    private static String generateNameFromType(Type type) {
        int n = type.getTypeCode();
        switch (n) {
            case 0: 
            case 1: 
            case 2: 
            case 3: 
            case 4: 
            case 5: 
            case 6: 
            case 7: {
                return type.toString();
            }
            case 9: {
                return "arrayOf_" + RMIGenerator.generateNameFromType(type.getElementType());
            }
            case 10: {
                return Names.mangleClass(type.getClassName().getName()).toString();
            }
        }
        throw new Error("unexpected type code: " + n);
    }

    private static void writeMarshalArgument(IndentingWriter indentingWriter, String string, Type type, String string2) throws IOException {
        int n = type.getTypeCode();
        switch (n) {
            case 0: {
                indentingWriter.p(string + ".writeBoolean(" + string2 + ")");
                break;
            }
            case 1: {
                indentingWriter.p(string + ".writeByte(" + string2 + ")");
                break;
            }
            case 2: {
                indentingWriter.p(string + ".writeChar(" + string2 + ")");
                break;
            }
            case 3: {
                indentingWriter.p(string + ".writeShort(" + string2 + ")");
                break;
            }
            case 4: {
                indentingWriter.p(string + ".writeInt(" + string2 + ")");
                break;
            }
            case 5: {
                indentingWriter.p(string + ".writeLong(" + string2 + ")");
                break;
            }
            case 6: {
                indentingWriter.p(string + ".writeFloat(" + string2 + ")");
                break;
            }
            case 7: {
                indentingWriter.p(string + ".writeDouble(" + string2 + ")");
                break;
            }
            case 9: 
            case 10: {
                indentingWriter.p(string + ".writeObject(" + string2 + ")");
                break;
            }
            default: {
                throw new Error("unexpected type code: " + n);
            }
        }
    }

    private static void writeMarshalArguments(IndentingWriter indentingWriter, String string, Type[] typeArray, String[] stringArray) throws IOException {
        if (typeArray.length != stringArray.length) {
            throw new Error("parameter type and name arrays different sizes");
        }
        for (int i = 0; i < typeArray.length; ++i) {
            RMIGenerator.writeMarshalArgument(indentingWriter, string, typeArray[i], stringArray[i]);
            indentingWriter.pln(";");
        }
    }

    private static boolean writeUnmarshalArgument(IndentingWriter indentingWriter, String string, Type type, String string2) throws IOException {
        boolean bl = false;
        if (string2 != null) {
            indentingWriter.p(string2 + " = ");
        }
        int n = type.getTypeCode();
        switch (type.getTypeCode()) {
            case 0: {
                indentingWriter.p(string + ".readBoolean()");
                break;
            }
            case 1: {
                indentingWriter.p(string + ".readByte()");
                break;
            }
            case 2: {
                indentingWriter.p(string + ".readChar()");
                break;
            }
            case 3: {
                indentingWriter.p(string + ".readShort()");
                break;
            }
            case 4: {
                indentingWriter.p(string + ".readInt()");
                break;
            }
            case 5: {
                indentingWriter.p(string + ".readLong()");
                break;
            }
            case 6: {
                indentingWriter.p(string + ".readFloat()");
                break;
            }
            case 7: {
                indentingWriter.p(string + ".readDouble()");
                break;
            }
            case 9: 
            case 10: {
                indentingWriter.p("(" + type + ") " + string + ".readObject()");
                bl = true;
                break;
            }
            default: {
                throw new Error("unexpected type code: " + n);
            }
        }
        return bl;
    }

    private static boolean writeUnmarshalArguments(IndentingWriter indentingWriter, String string, Type[] typeArray, String[] stringArray) throws IOException {
        if (typeArray.length != stringArray.length) {
            throw new Error("parameter type and name arrays different sizes");
        }
        boolean bl = false;
        for (int i = 0; i < typeArray.length; ++i) {
            if (RMIGenerator.writeUnmarshalArgument(indentingWriter, string, typeArray[i], stringArray[i])) {
                bl = true;
            }
            indentingWriter.pln(";");
        }
        return bl;
    }

    private static String wrapArgumentCode(Type type, String string) {
        int n = type.getTypeCode();
        switch (n) {
            case 0: {
                return "(" + string + " ? java.lang.Boolean.TRUE : java.lang.Boolean.FALSE)";
            }
            case 1: {
                return "new java.lang.Byte(" + string + ")";
            }
            case 2: {
                return "new java.lang.Character(" + string + ")";
            }
            case 3: {
                return "new java.lang.Short(" + string + ")";
            }
            case 4: {
                return "new java.lang.Integer(" + string + ")";
            }
            case 5: {
                return "new java.lang.Long(" + string + ")";
            }
            case 6: {
                return "new java.lang.Float(" + string + ")";
            }
            case 7: {
                return "new java.lang.Double(" + string + ")";
            }
            case 9: 
            case 10: {
                return string;
            }
        }
        throw new Error("unexpected type code: " + n);
    }

    private static String unwrapArgumentCode(Type type, String string) {
        int n = type.getTypeCode();
        switch (n) {
            case 0: {
                return "((java.lang.Boolean) " + string + ").booleanValue()";
            }
            case 1: {
                return "((java.lang.Byte) " + string + ").byteValue()";
            }
            case 2: {
                return "((java.lang.Character) " + string + ").charValue()";
            }
            case 3: {
                return "((java.lang.Short) " + string + ").shortValue()";
            }
            case 4: {
                return "((java.lang.Integer) " + string + ").intValue()";
            }
            case 5: {
                return "((java.lang.Long) " + string + ").longValue()";
            }
            case 6: {
                return "((java.lang.Float) " + string + ").floatValue()";
            }
            case 7: {
                return "((java.lang.Double) " + string + ").doubleValue()";
            }
            case 9: 
            case 10: {
                return "((" + type + ") " + string + ")";
            }
        }
        throw new Error("unexpected type code: " + n);
    }

    static {
        versionOptions.put("-v1.1", new Integer(1));
        versionOptions.put("-vcompat", new Integer(2));
        versionOptions.put("-v1.2", new Integer(3));
    }
}

