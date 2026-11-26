/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.AnnotationDefault_attribute;
import com.sun.tools.classfile.BootstrapMethods_attribute;
import com.sun.tools.classfile.CharacterRangeTable_attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.Code_attribute;
import com.sun.tools.classfile.CompilationID_attribute;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import com.sun.tools.classfile.ConstantValue_attribute;
import com.sun.tools.classfile.DefaultAttribute;
import com.sun.tools.classfile.Deprecated_attribute;
import com.sun.tools.classfile.EnclosingMethod_attribute;
import com.sun.tools.classfile.Exceptions_attribute;
import com.sun.tools.classfile.InnerClasses_attribute;
import com.sun.tools.classfile.LineNumberTable_attribute;
import com.sun.tools.classfile.LocalVariableTable_attribute;
import com.sun.tools.classfile.LocalVariableTypeTable_attribute;
import com.sun.tools.classfile.MethodParameters_attribute;
import com.sun.tools.classfile.RuntimeInvisibleAnnotations_attribute;
import com.sun.tools.classfile.RuntimeInvisibleParameterAnnotations_attribute;
import com.sun.tools.classfile.RuntimeInvisibleTypeAnnotations_attribute;
import com.sun.tools.classfile.RuntimeVisibleAnnotations_attribute;
import com.sun.tools.classfile.RuntimeVisibleParameterAnnotations_attribute;
import com.sun.tools.classfile.RuntimeVisibleTypeAnnotations_attribute;
import com.sun.tools.classfile.Signature_attribute;
import com.sun.tools.classfile.SourceDebugExtension_attribute;
import com.sun.tools.classfile.SourceFile_attribute;
import com.sun.tools.classfile.SourceID_attribute;
import com.sun.tools.classfile.StackMapTable_attribute;
import com.sun.tools.classfile.StackMap_attribute;
import com.sun.tools.classfile.Synthetic_attribute;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

public abstract class Attribute {
    public static final String AnnotationDefault = "AnnotationDefault";
    public static final String BootstrapMethods = "BootstrapMethods";
    public static final String CharacterRangeTable = "CharacterRangeTable";
    public static final String Code = "Code";
    public static final String ConstantValue = "ConstantValue";
    public static final String CompilationID = "CompilationID";
    public static final String Deprecated = "Deprecated";
    public static final String EnclosingMethod = "EnclosingMethod";
    public static final String Exceptions = "Exceptions";
    public static final String InnerClasses = "InnerClasses";
    public static final String LineNumberTable = "LineNumberTable";
    public static final String LocalVariableTable = "LocalVariableTable";
    public static final String LocalVariableTypeTable = "LocalVariableTypeTable";
    public static final String MethodParameters = "MethodParameters";
    public static final String RuntimeVisibleAnnotations = "RuntimeVisibleAnnotations";
    public static final String RuntimeInvisibleAnnotations = "RuntimeInvisibleAnnotations";
    public static final String RuntimeVisibleParameterAnnotations = "RuntimeVisibleParameterAnnotations";
    public static final String RuntimeInvisibleParameterAnnotations = "RuntimeInvisibleParameterAnnotations";
    public static final String RuntimeVisibleTypeAnnotations = "RuntimeVisibleTypeAnnotations";
    public static final String RuntimeInvisibleTypeAnnotations = "RuntimeInvisibleTypeAnnotations";
    public static final String Signature = "Signature";
    public static final String SourceDebugExtension = "SourceDebugExtension";
    public static final String SourceFile = "SourceFile";
    public static final String SourceID = "SourceID";
    public static final String StackMap = "StackMap";
    public static final String StackMapTable = "StackMapTable";
    public static final String Synthetic = "Synthetic";
    public final int attribute_name_index;
    public final int attribute_length;

    public static Attribute read(ClassReader classReader) throws IOException {
        return classReader.readAttribute();
    }

    protected Attribute(int n, int n2) {
        this.attribute_name_index = n;
        this.attribute_length = n2;
    }

    public String getName(ConstantPool constantPool) throws ConstantPoolException {
        return constantPool.getUTF8Value(this.attribute_name_index);
    }

    public abstract <R, D> R accept(Visitor<R, D> var1, D var2);

    public int byteLength() {
        return 6 + this.attribute_length;
    }

    public static class Factory {
        private Map<String, Class<? extends Attribute>> standardAttributes;

        public Attribute createAttribute(ClassReader classReader, int n, byte[] byArray) throws IOException {
            String string;
            if (this.standardAttributes == null) {
                this.init();
            }
            ConstantPool constantPool = classReader.getConstantPool();
            try {
                String string2 = constantPool.getUTF8Value(n);
                Class<? extends Attribute> clazz = this.standardAttributes.get(string2);
                if (clazz != null) {
                    try {
                        Class[] classArray = new Class[]{ClassReader.class, Integer.TYPE, Integer.TYPE};
                        Constructor<? extends Attribute> constructor = clazz.getDeclaredConstructor(classArray);
                        return constructor.newInstance(classReader, n, byArray.length);
                    } catch (Throwable throwable) {
                        string = throwable.toString();
                    }
                } else {
                    string = "unknown attribute";
                }
            } catch (ConstantPoolException constantPoolException) {
                string = constantPoolException.toString();
            }
            return new DefaultAttribute(classReader, n, byArray, string);
        }

        protected void init() {
            this.standardAttributes = new HashMap<String, Class<? extends Attribute>>();
            this.standardAttributes.put(Attribute.AnnotationDefault, AnnotationDefault_attribute.class);
            this.standardAttributes.put(Attribute.BootstrapMethods, BootstrapMethods_attribute.class);
            this.standardAttributes.put(Attribute.CharacterRangeTable, CharacterRangeTable_attribute.class);
            this.standardAttributes.put(Attribute.Code, Code_attribute.class);
            this.standardAttributes.put(Attribute.CompilationID, CompilationID_attribute.class);
            this.standardAttributes.put(Attribute.ConstantValue, ConstantValue_attribute.class);
            this.standardAttributes.put(Attribute.Deprecated, Deprecated_attribute.class);
            this.standardAttributes.put(Attribute.EnclosingMethod, EnclosingMethod_attribute.class);
            this.standardAttributes.put(Attribute.Exceptions, Exceptions_attribute.class);
            this.standardAttributes.put(Attribute.InnerClasses, InnerClasses_attribute.class);
            this.standardAttributes.put(Attribute.LineNumberTable, LineNumberTable_attribute.class);
            this.standardAttributes.put(Attribute.LocalVariableTable, LocalVariableTable_attribute.class);
            this.standardAttributes.put(Attribute.LocalVariableTypeTable, LocalVariableTypeTable_attribute.class);
            this.standardAttributes.put(Attribute.MethodParameters, MethodParameters_attribute.class);
            this.standardAttributes.put(Attribute.RuntimeInvisibleAnnotations, RuntimeInvisibleAnnotations_attribute.class);
            this.standardAttributes.put(Attribute.RuntimeInvisibleParameterAnnotations, RuntimeInvisibleParameterAnnotations_attribute.class);
            this.standardAttributes.put(Attribute.RuntimeVisibleAnnotations, RuntimeVisibleAnnotations_attribute.class);
            this.standardAttributes.put(Attribute.RuntimeVisibleParameterAnnotations, RuntimeVisibleParameterAnnotations_attribute.class);
            this.standardAttributes.put(Attribute.RuntimeVisibleTypeAnnotations, RuntimeVisibleTypeAnnotations_attribute.class);
            this.standardAttributes.put(Attribute.RuntimeInvisibleTypeAnnotations, RuntimeInvisibleTypeAnnotations_attribute.class);
            this.standardAttributes.put(Attribute.Signature, Signature_attribute.class);
            this.standardAttributes.put(Attribute.SourceDebugExtension, SourceDebugExtension_attribute.class);
            this.standardAttributes.put(Attribute.SourceFile, SourceFile_attribute.class);
            this.standardAttributes.put(Attribute.SourceID, SourceID_attribute.class);
            this.standardAttributes.put(Attribute.StackMap, StackMap_attribute.class);
            this.standardAttributes.put(Attribute.StackMapTable, StackMapTable_attribute.class);
            this.standardAttributes.put(Attribute.Synthetic, Synthetic_attribute.class);
        }
    }

    public static interface Visitor<R, P> {
        public R visitBootstrapMethods(BootstrapMethods_attribute var1, P var2);

        public R visitDefault(DefaultAttribute var1, P var2);

        public R visitAnnotationDefault(AnnotationDefault_attribute var1, P var2);

        public R visitCharacterRangeTable(CharacterRangeTable_attribute var1, P var2);

        public R visitCode(Code_attribute var1, P var2);

        public R visitCompilationID(CompilationID_attribute var1, P var2);

        public R visitConstantValue(ConstantValue_attribute var1, P var2);

        public R visitDeprecated(Deprecated_attribute var1, P var2);

        public R visitEnclosingMethod(EnclosingMethod_attribute var1, P var2);

        public R visitExceptions(Exceptions_attribute var1, P var2);

        public R visitInnerClasses(InnerClasses_attribute var1, P var2);

        public R visitLineNumberTable(LineNumberTable_attribute var1, P var2);

        public R visitLocalVariableTable(LocalVariableTable_attribute var1, P var2);

        public R visitLocalVariableTypeTable(LocalVariableTypeTable_attribute var1, P var2);

        public R visitMethodParameters(MethodParameters_attribute var1, P var2);

        public R visitRuntimeVisibleAnnotations(RuntimeVisibleAnnotations_attribute var1, P var2);

        public R visitRuntimeInvisibleAnnotations(RuntimeInvisibleAnnotations_attribute var1, P var2);

        public R visitRuntimeVisibleParameterAnnotations(RuntimeVisibleParameterAnnotations_attribute var1, P var2);

        public R visitRuntimeInvisibleParameterAnnotations(RuntimeInvisibleParameterAnnotations_attribute var1, P var2);

        public R visitRuntimeVisibleTypeAnnotations(RuntimeVisibleTypeAnnotations_attribute var1, P var2);

        public R visitRuntimeInvisibleTypeAnnotations(RuntimeInvisibleTypeAnnotations_attribute var1, P var2);

        public R visitSignature(Signature_attribute var1, P var2);

        public R visitSourceDebugExtension(SourceDebugExtension_attribute var1, P var2);

        public R visitSourceFile(SourceFile_attribute var1, P var2);

        public R visitSourceID(SourceID_attribute var1, P var2);

        public R visitStackMap(StackMap_attribute var1, P var2);

        public R visitStackMapTable(StackMapTable_attribute var1, P var2);

        public R visitSynthetic(Synthetic_attribute var1, P var2);
    }
}

