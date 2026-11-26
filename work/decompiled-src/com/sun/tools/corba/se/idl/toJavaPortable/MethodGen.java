/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.AttributeEntry;
import com.sun.tools.corba.se.idl.ExceptionEntry;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.InterfaceState;
import com.sun.tools.corba.se.idl.MethodEntry;
import com.sun.tools.corba.se.idl.ParameterEntry;
import com.sun.tools.corba.se.idl.PrimitiveEntry;
import com.sun.tools.corba.se.idl.SequenceEntry;
import com.sun.tools.corba.se.idl.StringEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.TypedefEntry;
import com.sun.tools.corba.se.idl.ValueBoxEntry;
import com.sun.tools.corba.se.idl.ValueEntry;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import com.sun.tools.corba.se.idl.toJavaPortable.Arguments;
import com.sun.tools.corba.se.idl.toJavaPortable.Compile;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Hashtable;

public class MethodGen
implements com.sun.tools.corba.se.idl.MethodGen {
    private static final String ONE_INDENT = "    ";
    private static final String TWO_INDENT = "        ";
    private static final String THREE_INDENT = "            ";
    private static final String FOUR_INDENT = "                ";
    private static final String FIVE_INDENT = "                    ";
    private static final int ATTRIBUTE_METHOD_PREFIX_LENGTH = 5;
    protected int methodIndex = 0;
    protected String realName = "";
    protected Hashtable symbolTable = null;
    protected MethodEntry m = null;
    protected PrintWriter stream = null;
    protected boolean localOptimization = false;
    protected boolean isAbstract = false;

    @Override
    public void generate(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter) {
    }

    protected void interfaceMethod(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter) {
        this.symbolTable = hashtable;
        this.m = methodEntry;
        this.stream = printWriter;
        if (methodEntry.comment() != null) {
            methodEntry.comment().generate("", printWriter);
        }
        printWriter.print("  ");
        SymtabEntry symtabEntry = methodEntry.container();
        boolean bl = false;
        boolean bl2 = false;
        if (symtabEntry instanceof ValueEntry) {
            bl = ((ValueEntry)symtabEntry).isAbstract();
            bl2 = true;
        }
        if (bl2 && !bl) {
            printWriter.print("public ");
        }
        this.writeMethodSignature();
        if (bl2 && !bl) {
            printWriter.println();
            printWriter.println("  {");
            printWriter.println("  }");
            printWriter.println();
        } else {
            printWriter.println(";");
        }
    }

    protected void stub(String string, boolean bl, Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter, int n) {
        this.localOptimization = ((Arguments)Compile.compiler.arguments).LocalOptimization;
        this.isAbstract = bl;
        this.symbolTable = hashtable;
        this.m = methodEntry;
        this.stream = printWriter;
        this.methodIndex = n;
        if (methodEntry.comment() != null) {
            methodEntry.comment().generate("  ", printWriter);
        }
        printWriter.print("  public ");
        this.writeMethodSignature();
        printWriter.println();
        printWriter.println("  {");
        this.writeStubBody(string);
        printWriter.println("  } // " + methodEntry.name());
        printWriter.println();
    }

    protected void localstub(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter, int n, InterfaceEntry interfaceEntry) {
        this.symbolTable = hashtable;
        this.m = methodEntry;
        this.stream = printWriter;
        this.methodIndex = n;
        if (methodEntry.comment() != null) {
            methodEntry.comment().generate("  ", printWriter);
        }
        printWriter.print("  public ");
        this.writeMethodSignature();
        printWriter.println();
        printWriter.println("  {");
        this.writeLocalStubBody(interfaceEntry);
        printWriter.println("  } // " + methodEntry.name());
        printWriter.println();
    }

    protected void skeleton(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter, int n) {
        this.symbolTable = hashtable;
        this.m = methodEntry;
        this.stream = printWriter;
        this.methodIndex = n;
        if (methodEntry.comment() != null) {
            methodEntry.comment().generate("  ", printWriter);
        }
        printWriter.print("  public ");
        this.writeMethodSignature();
        printWriter.println();
        printWriter.println("  {");
        this.writeSkeletonBody();
        printWriter.println("  } // " + methodEntry.name());
    }

    protected void dispatchSkeleton(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter, int n) {
        this.symbolTable = hashtable;
        this.m = methodEntry;
        this.stream = printWriter;
        this.methodIndex = n;
        if (methodEntry.comment() != null) {
            methodEntry.comment().generate("  ", printWriter);
        }
        this.writeDispatchCall();
    }

    protected boolean isValueInitializer() {
        MethodEntry methodEntry = null;
        if (this.m.container() instanceof ValueEntry) {
            Enumeration enumeration = ((ValueEntry)this.m.container()).initializers().elements();
            while (methodEntry != this.m && enumeration.hasMoreElements()) {
                methodEntry = (MethodEntry)enumeration.nextElement();
            }
        }
        return methodEntry == this.m && null != this.m;
    }

    protected void writeMethodSignature() {
        boolean bl = this.isValueInitializer();
        if (this.m.type() == null) {
            if (!bl) {
                this.stream.print("void");
            }
        } else {
            this.stream.print(Util.javaName(this.m.type()));
        }
        if (bl) {
            this.stream.print(' ' + this.m.container().name() + " (");
        } else {
            this.stream.print(' ' + this.m.name() + " (");
        }
        boolean bl2 = true;
        Enumeration enumeration = this.m.parameters().elements();
        while (enumeration.hasMoreElements()) {
            if (bl2) {
                bl2 = false;
            } else {
                this.stream.print(", ");
            }
            ParameterEntry parameterEntry = (ParameterEntry)enumeration.nextElement();
            this.writeParmType(parameterEntry.type(), parameterEntry.passType());
            this.stream.print(' ' + parameterEntry.name());
        }
        if (this.m.contexts().size() > 0) {
            if (!bl2) {
                this.stream.print(", ");
            }
            this.stream.print("org.omg.CORBA.Context $context");
        }
        if (this.m.exceptions().size() > 0) {
            this.stream.print(") throws ");
            enumeration = this.m.exceptions().elements();
            bl2 = true;
            while (enumeration.hasMoreElements()) {
                if (bl2) {
                    bl2 = false;
                } else {
                    this.stream.print(", ");
                }
                this.stream.print(Util.javaName((SymtabEntry)enumeration.nextElement()));
            }
        } else {
            this.stream.print(')');
        }
    }

    protected void writeParmType(SymtabEntry symtabEntry, int n) {
        if (n != 0) {
            symtabEntry = Util.typeOf(symtabEntry);
            this.stream.print(Util.holderName(symtabEntry));
        } else {
            this.stream.print(Util.javaName(symtabEntry));
        }
    }

    protected void writeDispatchCall() {
        Object object;
        Object object2;
        String string = "       ";
        String string2 = this.m.fullName();
        if (this.m instanceof AttributeEntry) {
            int n = string2.lastIndexOf(47) + 1;
            string2 = this.m.type() == null ? string2.substring(0, n) + "_set_" + this.m.name() : string2.substring(0, n) + "_get_" + this.m.name();
        }
        this.stream.println(string + "case " + this.methodIndex + ":  // " + string2);
        this.stream.println(string + "{");
        string = string + "  ";
        if (this.m.exceptions().size() > 0) {
            this.stream.println(string + "try {");
            string = string + "  ";
        }
        SymtabEntry symtabEntry = Util.typeOf(this.m.type());
        Enumeration enumeration = this.m.parameters().elements();
        enumeration = this.m.parameters().elements();
        while (enumeration.hasMoreElements()) {
            ParameterEntry parameterEntry = (ParameterEntry)enumeration.nextElement();
            object2 = parameterEntry.name();
            String string3 = '_' + (String)object2;
            object = parameterEntry.type();
            int n = parameterEntry.passType();
            if (n == 0) {
                Util.writeInitializer(string, (String)object2, "", (SymtabEntry)object, this.writeInputStreamRead("in", (SymtabEntry)object), this.stream);
                continue;
            }
            String string4 = Util.holderName((SymtabEntry)object);
            this.stream.println(string + string4 + ' ' + (String)object2 + " = new " + string4 + " ();");
            if (n != 1) continue;
            if (object instanceof ValueBoxEntry) {
                ValueBoxEntry valueBoxEntry = (ValueBoxEntry)object;
                TypedefEntry typedefEntry = ((InterfaceState)valueBoxEntry.state().elementAt((int)0)).entry;
                SymtabEntry symtabEntry2 = typedefEntry.type();
                if (symtabEntry2 instanceof PrimitiveEntry) {
                    this.stream.println(string + object2 + ".value = (" + this.writeInputStreamRead("in", parameterEntry.type()) + ").value;");
                    continue;
                }
                this.stream.println(string + object2 + ".value = " + this.writeInputStreamRead("in", parameterEntry.type()) + ";");
                continue;
            }
            this.stream.println(string + object2 + ".value = " + this.writeInputStreamRead("in", parameterEntry.type()) + ";");
        }
        if (this.m.contexts().size() > 0) {
            this.stream.println(string + "org.omg.CORBA.Context $context = in.read_Context ();");
        }
        if (symtabEntry != null) {
            Util.writeInitializer(string, "$result", "", symtabEntry, this.stream);
        }
        this.writeMethodCall(string);
        enumeration = this.m.parameters().elements();
        boolean bl = true;
        while (enumeration.hasMoreElements()) {
            object2 = (ParameterEntry)enumeration.nextElement();
            if (bl) {
                bl = false;
            } else {
                this.stream.print(", ");
            }
            this.stream.print(((SymtabEntry)object2).name());
        }
        if (this.m.contexts().size() > 0) {
            if (!bl) {
                this.stream.print(", ");
            }
            this.stream.print("$context");
        }
        this.stream.println(");");
        this.writeCreateReply(string);
        if (symtabEntry != null) {
            this.writeOutputStreamWrite(string, "out", "$result", symtabEntry, this.stream);
        }
        enumeration = this.m.parameters().elements();
        while (enumeration.hasMoreElements()) {
            object2 = (ParameterEntry)enumeration.nextElement();
            int n = ((ParameterEntry)object2).passType();
            if (n == 0) continue;
            this.writeOutputStreamWrite(string, "out", ((SymtabEntry)object2).name() + ".value", ((SymtabEntry)object2).type(), this.stream);
        }
        if (this.m.exceptions().size() > 0) {
            object2 = this.m.exceptions().elements();
            while (object2.hasMoreElements()) {
                string = "         ";
                ExceptionEntry exceptionEntry = (ExceptionEntry)object2.nextElement();
                object = Util.javaQualifiedName(exceptionEntry);
                this.stream.println(string + "} catch (" + (String)object + " $ex) {");
                string = string + "  ";
                this.stream.println(string + "out = $rh.createExceptionReply ();");
                this.stream.println(string + Util.helperName(exceptionEntry, true) + ".write (out, $ex);");
            }
            string = "         ";
            this.stream.println(string + "}");
        }
        this.stream.println("         break;");
        this.stream.println("       }");
        this.stream.println();
    }

    protected void writeStubBody(String string) {
        SymtabEntry symtabEntry;
        SymtabEntry symtabEntry2;
        Object object;
        ParameterEntry parameterEntry;
        String string2 = Util.stripLeadingUnderscores(this.m.name());
        if (this.m instanceof AttributeEntry) {
            string2 = this.m.type() == null ? "_set_" + string2 : "_get_" + string2;
        }
        if (this.localOptimization && !this.isAbstract) {
            this.stream.println("    while(true) {");
            this.stream.println("        if(!this._is_local()) {");
        }
        this.stream.println("            org.omg.CORBA.portable.InputStream $in = null;");
        this.stream.println("            try {");
        this.stream.println("                org.omg.CORBA.portable.OutputStream $out = _request (\"" + string2 + "\", " + !this.m.oneway() + ");");
        Enumeration enumeration = this.m.parameters().elements();
        while (enumeration.hasMoreElements()) {
            parameterEntry = (ParameterEntry)enumeration.nextElement();
            object = Util.typeOf(parameterEntry.type());
            if (!(object instanceof StringEntry) || parameterEntry.passType() != 0 && parameterEntry.passType() != 1 || ((StringEntry)(symtabEntry2 = (StringEntry)object)).maxSize() == null) continue;
            this.stream.print("            if (" + parameterEntry.name());
            if (parameterEntry.passType() == 1) {
                this.stream.print(".value");
            }
            this.stream.print(" == null || " + parameterEntry.name());
            if (parameterEntry.passType() == 1) {
                this.stream.print(".value");
            }
            this.stream.println(".length () > (" + Util.parseExpression(((StringEntry)symtabEntry2).maxSize()) + "))");
            this.stream.println("            throw new org.omg.CORBA.BAD_PARAM (0, org.omg.CORBA.CompletionStatus.COMPLETED_NO);");
        }
        enumeration = this.m.parameters().elements();
        while (enumeration.hasMoreElements()) {
            parameterEntry = (ParameterEntry)enumeration.nextElement();
            if (parameterEntry.passType() == 0) {
                this.writeOutputStreamWrite(FOUR_INDENT, "$out", parameterEntry.name(), parameterEntry.type(), this.stream);
                continue;
            }
            if (parameterEntry.passType() != 1) continue;
            this.writeOutputStreamWrite(FOUR_INDENT, "$out", parameterEntry.name() + ".value", parameterEntry.type(), this.stream);
        }
        if (this.m.contexts().size() > 0) {
            this.stream.println("                org.omg.CORBA.ContextList $contextList =_orb ().create_context_list ();");
            for (int i = 0; i < this.m.contexts().size(); ++i) {
                this.stream.println("                $contextList.add (\"" + this.m.contexts().elementAt(i) + "\");");
            }
            this.stream.println("                $out.write_Context ($context, $contextList);");
        }
        this.stream.println("                $in = _invoke ($out);");
        SymtabEntry symtabEntry3 = this.m.type();
        if (symtabEntry3 != null) {
            Util.writeInitializer(FOUR_INDENT, "$result", "", symtabEntry3, this.writeInputStreamRead("$in", symtabEntry3), this.stream);
        }
        enumeration = this.m.parameters().elements();
        while (enumeration.hasMoreElements()) {
            object = (ParameterEntry)enumeration.nextElement();
            if (((ParameterEntry)object).passType() == 0) continue;
            if (((SymtabEntry)object).type() instanceof ValueBoxEntry) {
                symtabEntry2 = (ValueBoxEntry)((SymtabEntry)object).type();
                symtabEntry = ((InterfaceState)((InterfaceEntry)symtabEntry2).state().elementAt((int)0)).entry;
                SymtabEntry symtabEntry4 = symtabEntry.type();
                if (symtabEntry4 instanceof PrimitiveEntry) {
                    this.stream.println(FOUR_INDENT + ((SymtabEntry)object).name() + ".value = (" + this.writeInputStreamRead("$in", ((SymtabEntry)object).type()) + ").value;");
                    continue;
                }
                this.stream.println(FOUR_INDENT + ((SymtabEntry)object).name() + ".value = " + this.writeInputStreamRead("$in", ((SymtabEntry)object).type()) + ";");
                continue;
            }
            this.stream.println(FOUR_INDENT + ((SymtabEntry)object).name() + ".value = " + this.writeInputStreamRead("$in", ((SymtabEntry)object).type()) + ";");
        }
        enumeration = this.m.parameters().elements();
        while (enumeration.hasMoreElements()) {
            object = (ParameterEntry)enumeration.nextElement();
            symtabEntry2 = Util.typeOf(((SymtabEntry)object).type());
            if (!(symtabEntry2 instanceof StringEntry) || ((ParameterEntry)object).passType() != 2 && ((ParameterEntry)object).passType() != 1 || ((StringEntry)(symtabEntry = symtabEntry2)).maxSize() == null) continue;
            this.stream.print("                if (" + ((SymtabEntry)object).name() + ".value.length ()");
            this.stream.println("         > (" + Util.parseExpression(((StringEntry)symtabEntry).maxSize()) + "))");
            this.stream.println("                    throw new org.omg.CORBA.MARSHAL(0,org.omg.CORBA.CompletionStatus.COMPLETED_NO);");
        }
        if (symtabEntry3 instanceof StringEntry && ((StringEntry)(object = (StringEntry)symtabEntry3)).maxSize() != null) {
            this.stream.println("                if ($result.length () > (" + Util.parseExpression(((StringEntry)object).maxSize()) + "))");
            this.stream.println("                    throw new org.omg.CORBA.MARSHAL (0, org.omg.CORBA.CompletionStatus.COMPLETED_NO);");
        }
        if (symtabEntry3 != null) {
            this.stream.println("                return $result;");
        } else {
            this.stream.println("                return;");
        }
        this.stream.println("            } catch (org.omg.CORBA.portable.ApplicationException $ex) {");
        this.stream.println("                $in = $ex.getInputStream ();");
        this.stream.println("                String _id = $ex.getId ();");
        if (this.m.exceptions().size() > 0) {
            object = this.m.exceptions().elements();
            boolean bl = true;
            while (object.hasMoreElements()) {
                symtabEntry = (ExceptionEntry)object.nextElement();
                if (bl) {
                    this.stream.print("                if ");
                    bl = false;
                } else {
                    this.stream.print("                else if ");
                }
                this.stream.println("(_id.equals (\"" + symtabEntry.repositoryID().ID() + "\"))");
                this.stream.println("                    throw " + Util.helperName(symtabEntry, false) + ".read ($in);");
            }
            this.stream.println("                else");
            this.stream.println("                    throw new org.omg.CORBA.MARSHAL (_id);");
        } else {
            this.stream.println("                throw new org.omg.CORBA.MARSHAL (_id);");
        }
        this.stream.println("            } catch (org.omg.CORBA.portable.RemarshalException $rm) {");
        this.stream.print(FOUR_INDENT);
        if (this.m.type() != null) {
            this.stream.print("return ");
        }
        this.stream.print(this.m.name() + " (");
        boolean bl = true;
        Enumeration enumeration2 = this.m.parameters().elements();
        while (enumeration2.hasMoreElements()) {
            if (bl) {
                bl = false;
            } else {
                this.stream.print(", ");
            }
            symtabEntry = (ParameterEntry)enumeration2.nextElement();
            this.stream.print(symtabEntry.name());
        }
        if (this.m.contexts().size() > 0) {
            if (!bl) {
                this.stream.print(", ");
            }
            this.stream.print("$context");
        }
        this.stream.println("        );");
        this.stream.println("            } finally {");
        this.stream.println("                _releaseReply ($in);");
        this.stream.println("            }");
        if (this.localOptimization && !this.isAbstract) {
            this.stream.println("        }");
            this.writeStubBodyForLocalInvocation(string, string2);
        }
    }

    private void writeStubBodyForLocalInvocation(String string, String string2) {
        boolean bl;
        this.stream.println("        else {");
        this.stream.println("            org.omg.CORBA.portable.ServantObject _so =");
        this.stream.println("                _servant_preinvoke(\"" + string2 + "\", _opsClass);");
        this.stream.println("            if (_so == null ) {");
        this.stream.println("                continue;");
        this.stream.println("            }");
        this.stream.println(THREE_INDENT + string + "Operations _self =");
        this.stream.println("                (" + string + "Operations) _so.servant;");
        this.stream.println("            try {");
        Enumeration enumeration = this.m.parameters().elements();
        if (this.m instanceof AttributeEntry) {
            string2 = string2.substring(5);
        }
        boolean bl2 = bl = this.m.type() == null;
        if (!bl) {
            this.stream.println(FOUR_INDENT + Util.javaName(this.m.type()) + " $result;");
        }
        if (!this.isValueInitializer()) {
            if (bl) {
                this.stream.print("                _self." + string2 + "( ");
            } else {
                this.stream.print("                $result = _self." + string2 + "( ");
            }
            while (enumeration.hasMoreElements()) {
                ParameterEntry parameterEntry = (ParameterEntry)enumeration.nextElement();
                if (enumeration.hasMoreElements()) {
                    this.stream.print(" " + parameterEntry.name() + ",");
                    continue;
                }
                this.stream.print(" " + parameterEntry.name());
            }
            this.stream.print(");");
            this.stream.println(" ");
            if (bl) {
                this.stream.println("                return;");
            } else {
                this.stream.println("                return $result;");
            }
        }
        this.stream.println(" ");
        this.stream.println("            }");
        this.stream.println("            finally {");
        this.stream.println("                _servant_postinvoke(_so);");
        this.stream.println("            }");
        this.stream.println("        }");
        this.stream.println("    }");
    }

    protected void writeLocalStubBody(InterfaceEntry interfaceEntry) {
        String string = Util.stripLeadingUnderscores(this.m.name());
        if (this.m instanceof AttributeEntry) {
            string = this.m.type() == null ? "_set_" + string : "_get_" + string;
        }
        this.stream.println("      org.omg.CORBA.portable.ServantObject $so = _servant_preinvoke (\"" + string + "\", _opsClass);");
        String string2 = interfaceEntry.name() + "Operations";
        this.stream.println("      " + string2 + "  $self = (" + string2 + ") $so.servant;");
        this.stream.println();
        this.stream.println("      try {");
        this.stream.print("         ");
        if (this.m.type() != null) {
            this.stream.print("return ");
        }
        this.stream.print("$self." + this.m.name() + " (");
        boolean bl = true;
        Enumeration enumeration = this.m.parameters().elements();
        while (enumeration.hasMoreElements()) {
            if (bl) {
                bl = false;
            } else {
                this.stream.print(", ");
            }
            ParameterEntry parameterEntry = (ParameterEntry)enumeration.nextElement();
            this.stream.print(parameterEntry.name());
        }
        if (this.m.contexts().size() > 0) {
            if (!bl) {
                this.stream.print(", ");
            }
            this.stream.print("$context");
        }
        this.stream.println(");");
        this.stream.println("      } finally {");
        this.stream.println("          _servant_postinvoke ($so);");
        this.stream.println("      }");
    }

    private void writeInsert(String string, String string2, String string3, SymtabEntry symtabEntry, PrintWriter printWriter) {
        String string4 = symtabEntry.name();
        if (symtabEntry instanceof PrimitiveEntry) {
            if (string4.equals("long long")) {
                printWriter.println(string + string3 + ".insert_longlong (" + string2 + ");");
            } else if (string4.equals("unsigned short")) {
                printWriter.println(string + string3 + ".insert_ushort (" + string2 + ");");
            } else if (string4.equals("unsigned long")) {
                printWriter.println(string + string3 + ".insert_ulong (" + string2 + ");");
            } else if (string4.equals("unsigned long long")) {
                printWriter.println(string + string3 + ".insert_ulonglong (" + string2 + ");");
            } else {
                printWriter.println(string + string3 + ".insert_" + string4 + " (" + string2 + ");");
            }
        } else if (symtabEntry instanceof StringEntry) {
            printWriter.println(string + string3 + ".insert_" + string4 + " (" + string2 + ");");
        } else {
            printWriter.println(string + Util.helperName(symtabEntry, true) + ".insert (" + string3 + ", " + string2 + ");");
        }
    }

    private void writeType(String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        if (symtabEntry instanceof PrimitiveEntry) {
            if (symtabEntry.name().equals("long long")) {
                printWriter.println(string + string2 + " (org.omg.CORBA.ORB.init ().get_primitive_tc (org.omg.CORBA.TCKind.tk_longlong));");
            } else if (symtabEntry.name().equals("unsigned short")) {
                printWriter.println(string + string2 + " (org.omg.CORBA.ORB.init ().get_primitive_tc (org.omg.CORBA.TCKind.tk_ushort));");
            } else if (symtabEntry.name().equals("unsigned long")) {
                printWriter.println(string + string2 + " (org.omg.CORBA.ORB.init ().get_primitive_tc (org.omg.CORBA.TCKind.tk_ulong));");
            } else if (symtabEntry.name().equals("unsigned long long")) {
                printWriter.println(string + string2 + " (org.omg.CORBA.ORB.init ().get_primitive_tc (org.omg.CORBA.TCKind.tk_ulonglong));");
            } else {
                printWriter.println(string + string2 + " (org.omg.CORBA.ORB.init ().get_primitive_tc (org.omg.CORBA.TCKind.tk_" + symtabEntry.name() + "));");
            }
        } else if (symtabEntry instanceof StringEntry) {
            StringEntry stringEntry = (StringEntry)symtabEntry;
            Expression expression = stringEntry.maxSize();
            if (expression == null) {
                printWriter.println(string + string2 + " (org.omg.CORBA.ORB.init ().create_" + symtabEntry.name() + "_tc (" + Util.parseExpression(expression) + "));");
            } else {
                printWriter.println(string + string2 + " (org.omg.CORBA.ORB.init ().create_" + symtabEntry.name() + "_tc (0));");
            }
        } else {
            printWriter.println(string + string2 + '(' + Util.helperName(symtabEntry, true) + ".type ());");
        }
    }

    private void writeExtract(String string, String string2, String string3, SymtabEntry symtabEntry, PrintWriter printWriter) {
        if (symtabEntry instanceof PrimitiveEntry) {
            if (symtabEntry.name().equals("long long")) {
                printWriter.println(string + string2 + " = " + string3 + ".extract_longlong ();");
            } else if (symtabEntry.name().equals("unsigned short")) {
                printWriter.println(string + string2 + " = " + string3 + ".extract_ushort ();");
            } else if (symtabEntry.name().equals("unsigned long")) {
                printWriter.println(string + string2 + " = " + string3 + ".extract_ulong ();");
            } else if (symtabEntry.name().equals("unsigned long long")) {
                printWriter.println(string + string2 + " = " + string3 + ".extract_ulonglong ();");
            } else {
                printWriter.println(string + string2 + " = " + string3 + ".extract_" + symtabEntry.name() + " ();");
            }
        } else if (symtabEntry instanceof StringEntry) {
            printWriter.println(string + string2 + " = " + string3 + ".extract_" + symtabEntry.name() + " ();");
        } else {
            printWriter.println(string + string2 + " = " + Util.helperName(symtabEntry, true) + ".extract (" + string3 + ");");
        }
    }

    private String writeExtract(String string, SymtabEntry symtabEntry) {
        String string2 = symtabEntry instanceof PrimitiveEntry ? (symtabEntry.name().equals("long long") ? string + ".extract_longlong ()" : (symtabEntry.name().equals("unsigned short") ? string + ".extract_ushort ()" : (symtabEntry.name().equals("unsigned long") ? string + ".extract_ulong ()" : (symtabEntry.name().equals("unsigned long long") ? string + ".extract_ulonglong ()" : string + ".extract_" + symtabEntry.name() + " ()")))) : (symtabEntry instanceof StringEntry ? string + ".extract_" + symtabEntry.name() + " ()" : Util.helperName(symtabEntry, true) + ".extract (" + string + ')');
        return string2;
    }

    private void writeSkeletonBody() {
        SymtabEntry symtabEntry = Util.typeOf(this.m.type());
        this.stream.print(ONE_INDENT);
        if (symtabEntry != null) {
            this.stream.print("return ");
        }
        this.stream.print("_impl." + this.m.name() + '(');
        Enumeration enumeration = this.m.parameters().elements();
        boolean bl = true;
        while (enumeration.hasMoreElements()) {
            ParameterEntry parameterEntry = (ParameterEntry)enumeration.nextElement();
            if (bl) {
                bl = false;
            } else {
                this.stream.print(", ");
            }
            this.stream.print(parameterEntry.name());
        }
        if (this.m.contexts().size() != 0) {
            if (!bl) {
                this.stream.print(", ");
            }
            this.stream.print("$context");
        }
        this.stream.println(");");
    }

    protected String passType(int n) {
        String string;
        switch (n) {
            case 1: {
                string = "org.omg.CORBA.ARG_INOUT.value";
                break;
            }
            case 2: {
                string = "org.omg.CORBA.ARG_OUT.value";
                break;
            }
            default: {
                string = "org.omg.CORBA.ARG_IN.value";
            }
        }
        return string;
    }

    protected void serverMethodName(String string) {
        this.realName = string == null ? "" : string;
    }

    private void writeOutputStreamWrite(String string, String string2, String string3, SymtabEntry symtabEntry, PrintWriter printWriter) {
        String string4 = symtabEntry.name();
        printWriter.print(string);
        if (symtabEntry instanceof PrimitiveEntry) {
            if (string4.equals("long long")) {
                printWriter.println(string2 + ".write_longlong (" + string3 + ");");
            } else if (string4.equals("unsigned short")) {
                printWriter.println(string2 + ".write_ushort (" + string3 + ");");
            } else if (string4.equals("unsigned long")) {
                printWriter.println(string2 + ".write_ulong (" + string3 + ");");
            } else if (string4.equals("unsigned long long")) {
                printWriter.println(string2 + ".write_ulonglong (" + string3 + ");");
            } else {
                printWriter.println(string2 + ".write_" + string4 + " (" + string3 + ");");
            }
        } else if (symtabEntry instanceof StringEntry) {
            printWriter.println(string2 + ".write_" + string4 + " (" + string3 + ");");
        } else if (symtabEntry instanceof SequenceEntry) {
            printWriter.println(string2 + ".write_" + symtabEntry.type().name() + " (" + string3 + ");");
        } else if (symtabEntry instanceof ValueBoxEntry) {
            ValueBoxEntry valueBoxEntry = (ValueBoxEntry)symtabEntry;
            TypedefEntry typedefEntry = ((InterfaceState)valueBoxEntry.state().elementAt((int)0)).entry;
            SymtabEntry symtabEntry2 = typedefEntry.type();
            if (symtabEntry2 instanceof PrimitiveEntry && string3.endsWith(".value")) {
                printWriter.println(Util.helperName(symtabEntry, true) + ".write (" + string2 + ",  new " + Util.javaQualifiedName(symtabEntry) + " (" + string3 + "));");
            } else {
                printWriter.println(Util.helperName(symtabEntry, true) + ".write (" + string2 + ", " + string3 + ");");
            }
        } else if (symtabEntry instanceof ValueEntry) {
            printWriter.println(Util.helperName(symtabEntry, true) + ".write (" + string2 + ", " + string3 + ");");
        } else {
            printWriter.println(Util.helperName(symtabEntry, true) + ".write (" + string2 + ", " + string3 + ");");
        }
    }

    private String writeInputStreamRead(String string, SymtabEntry symtabEntry) {
        String string2 = "";
        string2 = symtabEntry instanceof PrimitiveEntry ? (symtabEntry.name().equals("long long") ? string + ".read_longlong ()" : (symtabEntry.name().equals("unsigned short") ? string + ".read_ushort ()" : (symtabEntry.name().equals("unsigned long") ? string + ".read_ulong ()" : (symtabEntry.name().equals("unsigned long long") ? string + ".read_ulonglong ()" : string + ".read_" + symtabEntry.name() + " ()")))) : (symtabEntry instanceof StringEntry ? string + ".read_" + symtabEntry.name() + " ()" : Util.helperName(symtabEntry, true) + ".read (" + string + ')');
        return string2;
    }

    protected void writeMethodCall(String string) {
        SymtabEntry symtabEntry = Util.typeOf(this.m.type());
        if (symtabEntry == null) {
            this.stream.print(string + "this." + this.m.name() + " (");
        } else {
            this.stream.print(string + "$result = this." + this.m.name() + " (");
        }
    }

    protected void writeCreateReply(String string) {
        this.stream.println(string + "out = $rh.createReply();");
    }
}

