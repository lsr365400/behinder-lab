/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javap;

import com.sun.tools.classfile.Annotation;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import com.sun.tools.classfile.Descriptor;
import com.sun.tools.classfile.TypeAnnotation;
import com.sun.tools.javap.BasicWriter;
import com.sun.tools.javap.ClassWriter;
import com.sun.tools.javap.ConstantWriter;
import com.sun.tools.javap.Context;

public class AnnotationWriter
extends BasicWriter {
    element_value_Writer ev_writer = new element_value_Writer();
    private ClassWriter classWriter;
    private ConstantWriter constantWriter;

    static AnnotationWriter instance(Context context) {
        AnnotationWriter annotationWriter = context.get(AnnotationWriter.class);
        if (annotationWriter == null) {
            annotationWriter = new AnnotationWriter(context);
        }
        return annotationWriter;
    }

    protected AnnotationWriter(Context context) {
        super(context);
        this.classWriter = ClassWriter.instance(context);
        this.constantWriter = ConstantWriter.instance(context);
    }

    public void write(Annotation annotation2) {
        this.write(annotation2, false);
    }

    public void write(Annotation annotation2, boolean bl) {
        boolean bl2;
        this.writeDescriptor(annotation2.type_index, bl);
        boolean bl3 = bl2 = annotation2.num_element_value_pairs > 0 || !bl;
        if (bl2) {
            this.print("(");
        }
        for (int i = 0; i < annotation2.num_element_value_pairs; ++i) {
            if (i > 0) {
                this.print(",");
            }
            this.write(annotation2.element_value_pairs[i], bl);
        }
        if (bl2) {
            this.print(")");
        }
    }

    public void write(TypeAnnotation typeAnnotation) {
        this.write(typeAnnotation, true, false);
    }

    public void write(TypeAnnotation typeAnnotation, boolean bl, boolean bl2) {
        this.write(typeAnnotation.annotation, bl2);
        this.print(": ");
        this.write(typeAnnotation.position, bl);
    }

    public void write(TypeAnnotation.Position position, boolean bl) {
        this.print((Object)position.type);
        switch (position.type) {
            case INSTANCEOF: 
            case NEW: 
            case CONSTRUCTOR_REFERENCE: 
            case METHOD_REFERENCE: {
                if (!bl) break;
                this.print(", offset=");
                this.print(position.offset);
                break;
            }
            case LOCAL_VARIABLE: 
            case RESOURCE_VARIABLE: {
                if (position.lvarOffset == null) {
                    this.print(", lvarOffset is Null!");
                    break;
                }
                this.print(", {");
                for (int i = 0; i < position.lvarOffset.length; ++i) {
                    if (i != 0) {
                        this.print("; ");
                    }
                    if (bl) {
                        this.print("start_pc=");
                        this.print(position.lvarOffset[i]);
                    }
                    this.print(", length=");
                    this.print(position.lvarLength[i]);
                    this.print(", index=");
                    this.print(position.lvarIndex[i]);
                }
                this.print("}");
                break;
            }
            case EXCEPTION_PARAMETER: {
                this.print(", exception_index=");
                this.print(position.exception_index);
                break;
            }
            case METHOD_RECEIVER: {
                break;
            }
            case CLASS_TYPE_PARAMETER: 
            case METHOD_TYPE_PARAMETER: {
                this.print(", param_index=");
                this.print(position.parameter_index);
                break;
            }
            case CLASS_TYPE_PARAMETER_BOUND: 
            case METHOD_TYPE_PARAMETER_BOUND: {
                this.print(", param_index=");
                this.print(position.parameter_index);
                this.print(", bound_index=");
                this.print(position.bound_index);
                break;
            }
            case CLASS_EXTENDS: {
                this.print(", type_index=");
                this.print(position.type_index);
                break;
            }
            case THROWS: {
                this.print(", type_index=");
                this.print(position.type_index);
                break;
            }
            case METHOD_FORMAL_PARAMETER: {
                this.print(", param_index=");
                this.print(position.parameter_index);
                break;
            }
            case CAST: 
            case CONSTRUCTOR_INVOCATION_TYPE_ARGUMENT: 
            case METHOD_INVOCATION_TYPE_ARGUMENT: 
            case CONSTRUCTOR_REFERENCE_TYPE_ARGUMENT: 
            case METHOD_REFERENCE_TYPE_ARGUMENT: {
                if (bl) {
                    this.print(", offset=");
                    this.print(position.offset);
                }
                this.print(", type_index=");
                this.print(position.type_index);
                break;
            }
            case METHOD_RETURN: 
            case FIELD: {
                break;
            }
            case UNKNOWN: {
                throw new AssertionError((Object)"AnnotationWriter: UNKNOWN target type should never occur!");
            }
            default: {
                throw new AssertionError((Object)("AnnotationWriter: Unknown target type for position: " + position));
            }
        }
        if (!position.location.isEmpty()) {
            this.print(", location=");
            this.print(position.location);
        }
    }

    public void write(Annotation.element_value_pair element_value_pair2) {
        this.write(element_value_pair2, false);
    }

    public void write(Annotation.element_value_pair element_value_pair2, boolean bl) {
        this.writeIndex(element_value_pair2.element_name_index, bl);
        this.print("=");
        this.write(element_value_pair2.value, bl);
    }

    public void write(Annotation.element_value element_value2) {
        this.write(element_value2, false);
    }

    public void write(Annotation.element_value element_value2, boolean bl) {
        this.ev_writer.write(element_value2, bl);
    }

    private void writeDescriptor(int n, boolean bl) {
        if (bl) {
            try {
                ConstantPool constantPool = this.classWriter.getClassFile().constant_pool;
                Descriptor descriptor = new Descriptor(n);
                this.print(descriptor.getFieldType(constantPool));
                return;
            } catch (ConstantPoolException constantPoolException) {
            } catch (Descriptor.InvalidDescriptor invalidDescriptor) {
                // empty catch block
            }
        }
        this.print("#" + n);
    }

    private void writeIndex(int n, boolean bl) {
        if (bl) {
            this.print(this.constantWriter.stringValue(n));
        } else {
            this.print("#" + n);
        }
    }

    class element_value_Writer
    implements Annotation.element_value.Visitor<Void, Boolean> {
        element_value_Writer() {
        }

        public void write(Annotation.element_value element_value2, boolean bl) {
            element_value2.accept(this, bl);
        }

        @Override
        public Void visitPrimitive(Annotation.Primitive_element_value primitive_element_value, Boolean bl) {
            if (bl.booleanValue()) {
                AnnotationWriter.this.writeIndex(primitive_element_value.const_value_index, bl);
            } else {
                AnnotationWriter.this.print((char)primitive_element_value.tag + "#" + primitive_element_value.const_value_index);
            }
            return null;
        }

        @Override
        public Void visitEnum(Annotation.Enum_element_value enum_element_value, Boolean bl) {
            if (bl.booleanValue()) {
                AnnotationWriter.this.writeIndex(enum_element_value.type_name_index, bl);
                AnnotationWriter.this.print(".");
                AnnotationWriter.this.writeIndex(enum_element_value.const_name_index, bl);
            } else {
                AnnotationWriter.this.print((char)enum_element_value.tag + "#" + enum_element_value.type_name_index + ".#" + enum_element_value.const_name_index);
            }
            return null;
        }

        @Override
        public Void visitClass(Annotation.Class_element_value class_element_value, Boolean bl) {
            if (bl.booleanValue()) {
                AnnotationWriter.this.writeIndex(class_element_value.class_info_index, bl);
                AnnotationWriter.this.print(".class");
            } else {
                AnnotationWriter.this.print((char)class_element_value.tag + "#" + class_element_value.class_info_index);
            }
            return null;
        }

        @Override
        public Void visitAnnotation(Annotation.Annotation_element_value annotation_element_value, Boolean bl) {
            AnnotationWriter.this.print(Character.valueOf((char)annotation_element_value.tag));
            AnnotationWriter.this.write(annotation_element_value.annotation_value, (boolean)bl);
            return null;
        }

        @Override
        public Void visitArray(Annotation.Array_element_value array_element_value, Boolean bl) {
            AnnotationWriter.this.print("[");
            for (int i = 0; i < array_element_value.num_values; ++i) {
                if (i > 0) {
                    AnnotationWriter.this.print(",");
                }
                this.write(array_element_value.values[i], bl);
            }
            AnnotationWriter.this.print("]");
            return null;
        }
    }
}

