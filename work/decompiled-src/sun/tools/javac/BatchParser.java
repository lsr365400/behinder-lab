/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.javac;

import java.io.IOException;
import java.io.InputStream;
import java.util.Vector;
import sun.tools.java.ClassDefinition;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.IdentifierToken;
import sun.tools.java.Imports;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Parser;
import sun.tools.java.Type;
import sun.tools.javac.SourceClass;
import sun.tools.tree.Node;

@Deprecated
public class BatchParser
extends Parser {
    protected Identifier pkg;
    protected Imports imports;
    protected Vector classes;
    protected SourceClass sourceClass;
    protected Environment toplevelEnv;

    public BatchParser(Environment environment, InputStream inputStream2) throws IOException {
        super(environment, inputStream2);
        this.imports = new Imports(environment);
        this.classes = new Vector();
        this.toplevelEnv = this.imports.newEnvironment(environment);
    }

    @Override
    public void packageDeclaration(long l, IdentifierToken identifierToken) {
        Identifier identifier = identifierToken.getName();
        if (this.pkg == null) {
            this.pkg = identifierToken.getName();
            this.imports.setCurrentPackage(identifierToken);
        } else {
            this.env.error(l, "package.repeated");
        }
    }

    @Override
    public void importClass(long l, IdentifierToken identifierToken) {
        this.imports.addClass(identifierToken);
    }

    @Override
    public void importPackage(long l, IdentifierToken identifierToken) {
        this.imports.addPackage(identifierToken);
    }

    @Override
    public ClassDefinition beginClass(long l, String string, int n, IdentifierToken identifierToken, IdentifierToken identifierToken2, IdentifierToken[] identifierTokenArray) {
        this.toplevelEnv.dtEnter("beginClass: " + this.sourceClass);
        SourceClass sourceClass = this.sourceClass;
        if (sourceClass == null && this.pkg != null) {
            identifierToken = new IdentifierToken(identifierToken.getWhere(), Identifier.lookup(this.pkg, identifierToken.getName()));
        }
        if ((n & 0x10000) != 0) {
            n |= 0x12;
        }
        if ((n & 0x20000) != 0) {
            n |= 2;
        }
        if ((n & 0x200) != 0) {
            n |= 0x400;
            if (sourceClass != null) {
                n |= 8;
            }
        }
        if (sourceClass != null && sourceClass.isInterface()) {
            if ((n & 6) == 0) {
                n |= 1;
            }
            n |= 8;
        }
        this.sourceClass = (SourceClass)this.toplevelEnv.makeClassDefinition(this.toplevelEnv, l, identifierToken, string, n, identifierToken2, identifierTokenArray, sourceClass);
        this.sourceClass.getClassDeclaration().setDefinition(this.sourceClass, 4);
        this.env = new Environment(this.toplevelEnv, this.sourceClass);
        this.toplevelEnv.dtEvent("beginClass: SETTING UP DEPENDENCIES");
        this.toplevelEnv.dtEvent("beginClass: ADDING TO CLASS LIST");
        this.classes.addElement(this.sourceClass);
        this.toplevelEnv.dtExit("beginClass: " + this.sourceClass);
        return this.sourceClass;
    }

    @Override
    public ClassDefinition getCurrentClass() {
        return this.sourceClass;
    }

    @Override
    public void endClass(long l, ClassDefinition classDefinition) {
        SourceClass sourceClass;
        this.toplevelEnv.dtEnter("endClass: " + this.sourceClass);
        this.sourceClass.setEndPosition(l);
        this.sourceClass = sourceClass = (SourceClass)this.sourceClass.getOuterClass();
        this.env = this.toplevelEnv;
        if (this.sourceClass != null) {
            this.env = new Environment(this.env, this.sourceClass);
        }
        this.toplevelEnv.dtExit("endClass: " + this.sourceClass);
    }

    @Override
    public void defineField(long l, ClassDefinition classDefinition, String string, int n, Type type, IdentifierToken identifierToken, IdentifierToken[] identifierTokenArray, IdentifierToken[] identifierTokenArray2, Node node) {
        Constants constants;
        Identifier identifier = identifierToken.getName();
        if (this.sourceClass.isInterface()) {
            if ((n & 6) == 0) {
                n |= 1;
            }
            n = type.isType(12) ? (n |= 0x400) : (n |= 0x18);
        }
        if (identifier.equals(idInit)) {
            constants = type.getReturnType();
            Identifier identifier2 = !((Type)constants).isType(10) ? idStar : ((Type)constants).getClassName();
            Identifier identifier3 = this.sourceClass.getLocalName();
            if (identifier3.equals(identifier2)) {
                type = Type.tMethod(Type.tVoid, type.getArgumentTypes());
            } else if (identifier3.equals(identifier2.getFlatName().getName())) {
                type = Type.tMethod(Type.tVoid, type.getArgumentTypes());
                this.env.error(l, "invalid.method.decl.qual");
            } else {
                if (identifier2.isQualified() || identifier2.equals(idStar)) {
                    this.env.error(l, "invalid.method.decl.name");
                    return;
                }
                this.env.error(l, "invalid.method.decl");
                return;
            }
        }
        if (identifierTokenArray == null && type.isType(12)) {
            identifierTokenArray = new IdentifierToken[]{};
        }
        if (identifierTokenArray2 == null && type.isType(12)) {
            identifierTokenArray2 = new IdentifierToken[]{};
        }
        constants = this.env.makeMemberDefinition(this.env, l, this.sourceClass, string, n, type, identifier, identifierTokenArray, identifierTokenArray2, node);
        if (this.env.dump()) {
            ((MemberDefinition)constants).print(System.out);
        }
    }
}

