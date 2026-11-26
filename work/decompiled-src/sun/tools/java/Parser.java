/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import java.io.IOException;
import java.io.InputStream;
import java.util.Vector;
import sun.tools.java.ClassDefinition;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.IdentifierToken;
import sun.tools.java.ParserActions;
import sun.tools.java.Scanner;
import sun.tools.java.SyntaxError;
import sun.tools.java.Type;
import sun.tools.tree.AddExpression;
import sun.tools.tree.AndExpression;
import sun.tools.tree.ArrayAccessExpression;
import sun.tools.tree.ArrayExpression;
import sun.tools.tree.AssignAddExpression;
import sun.tools.tree.AssignBitAndExpression;
import sun.tools.tree.AssignBitOrExpression;
import sun.tools.tree.AssignBitXorExpression;
import sun.tools.tree.AssignDivideExpression;
import sun.tools.tree.AssignExpression;
import sun.tools.tree.AssignMultiplyExpression;
import sun.tools.tree.AssignOpExpression;
import sun.tools.tree.AssignRemainderExpression;
import sun.tools.tree.AssignShiftLeftExpression;
import sun.tools.tree.AssignShiftRightExpression;
import sun.tools.tree.AssignSubtractExpression;
import sun.tools.tree.AssignUnsignedShiftRightExpression;
import sun.tools.tree.BitAndExpression;
import sun.tools.tree.BitNotExpression;
import sun.tools.tree.BitOrExpression;
import sun.tools.tree.BitXorExpression;
import sun.tools.tree.BooleanExpression;
import sun.tools.tree.BreakStatement;
import sun.tools.tree.CaseStatement;
import sun.tools.tree.CastExpression;
import sun.tools.tree.CatchStatement;
import sun.tools.tree.CharExpression;
import sun.tools.tree.CommaExpression;
import sun.tools.tree.CompoundStatement;
import sun.tools.tree.ConditionalExpression;
import sun.tools.tree.ContinueStatement;
import sun.tools.tree.DeclarationStatement;
import sun.tools.tree.DivideExpression;
import sun.tools.tree.DoStatement;
import sun.tools.tree.DoubleExpression;
import sun.tools.tree.EqualExpression;
import sun.tools.tree.ExprExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.ExpressionStatement;
import sun.tools.tree.FieldExpression;
import sun.tools.tree.FinallyStatement;
import sun.tools.tree.FloatExpression;
import sun.tools.tree.ForStatement;
import sun.tools.tree.GreaterExpression;
import sun.tools.tree.GreaterOrEqualExpression;
import sun.tools.tree.IdentifierExpression;
import sun.tools.tree.IfStatement;
import sun.tools.tree.InstanceOfExpression;
import sun.tools.tree.IntExpression;
import sun.tools.tree.LessExpression;
import sun.tools.tree.LessOrEqualExpression;
import sun.tools.tree.LocalMember;
import sun.tools.tree.LongExpression;
import sun.tools.tree.MethodExpression;
import sun.tools.tree.MultiplyExpression;
import sun.tools.tree.NegativeExpression;
import sun.tools.tree.NewArrayExpression;
import sun.tools.tree.NewInstanceExpression;
import sun.tools.tree.Node;
import sun.tools.tree.NotEqualExpression;
import sun.tools.tree.NotExpression;
import sun.tools.tree.NullExpression;
import sun.tools.tree.OrExpression;
import sun.tools.tree.PositiveExpression;
import sun.tools.tree.PostDecExpression;
import sun.tools.tree.PostIncExpression;
import sun.tools.tree.PreDecExpression;
import sun.tools.tree.PreIncExpression;
import sun.tools.tree.RemainderExpression;
import sun.tools.tree.ReturnStatement;
import sun.tools.tree.ShiftLeftExpression;
import sun.tools.tree.ShiftRightExpression;
import sun.tools.tree.Statement;
import sun.tools.tree.StringExpression;
import sun.tools.tree.SubtractExpression;
import sun.tools.tree.SuperExpression;
import sun.tools.tree.SwitchStatement;
import sun.tools.tree.SynchronizedStatement;
import sun.tools.tree.ThisExpression;
import sun.tools.tree.ThrowStatement;
import sun.tools.tree.TryStatement;
import sun.tools.tree.TypeExpression;
import sun.tools.tree.UnsignedShiftRightExpression;
import sun.tools.tree.VarDeclarationStatement;
import sun.tools.tree.WhileStatement;

public class Parser
extends Scanner
implements ParserActions,
Constants {
    ParserActions actions;
    private Node[] args = new Node[32];
    protected int argIndex = 0;
    private int aCount = 0;
    private Type[] aTypes = new Type[8];
    private IdentifierToken[] aNames = new IdentifierToken[this.aTypes.length];
    private ClassDefinition curClass;
    private int FPstate = 0;
    protected Scanner scanner;

    protected Parser(Environment environment, InputStream inputStream2) throws IOException {
        super(environment, inputStream2);
        this.scanner = this;
        this.actions = this;
    }

    protected Parser(Scanner scanner) throws IOException {
        super(scanner.env);
        this.scanner = scanner;
        this.env = scanner.env;
        this.token = scanner.token;
        this.pos = scanner.pos;
        this.actions = this;
    }

    public Parser(Scanner scanner, ParserActions parserActions) throws IOException {
        this(scanner);
        this.actions = parserActions;
    }

    @Override
    @Deprecated
    public void packageDeclaration(long l, IdentifierToken identifierToken) {
        this.packageDeclaration(l, identifierToken.id);
    }

    @Deprecated
    protected void packageDeclaration(long l, Identifier identifier) {
        throw new RuntimeException("beginClass method is abstract");
    }

    @Override
    @Deprecated
    public void importClass(long l, IdentifierToken identifierToken) {
        this.importClass(l, identifierToken.id);
    }

    @Deprecated
    protected void importClass(long l, Identifier identifier) {
        throw new RuntimeException("importClass method is abstract");
    }

    @Override
    @Deprecated
    public void importPackage(long l, IdentifierToken identifierToken) {
        this.importPackage(l, identifierToken.id);
    }

    @Deprecated
    protected void importPackage(long l, Identifier identifier) {
        throw new RuntimeException("importPackage method is abstract");
    }

    @Override
    @Deprecated
    public ClassDefinition beginClass(long l, String string, int n, IdentifierToken identifierToken, IdentifierToken identifierToken2, IdentifierToken[] identifierTokenArray) {
        Identifier identifier = identifierToken2 == null ? null : identifierToken2.id;
        Identifier[] identifierArray = null;
        if (identifierTokenArray != null) {
            identifierArray = new Identifier[identifierTokenArray.length];
            for (int i = 0; i < identifierTokenArray.length; ++i) {
                identifierArray[i] = identifierTokenArray[i].id;
            }
        }
        this.beginClass(l, string, n, identifierToken.id, identifier, identifierArray);
        return this.getCurrentClass();
    }

    @Deprecated
    protected void beginClass(long l, String string, int n, Identifier identifier, Identifier identifier2, Identifier[] identifierArray) {
        throw new RuntimeException("beginClass method is abstract");
    }

    protected ClassDefinition getCurrentClass() {
        return null;
    }

    @Override
    @Deprecated
    public void endClass(long l, ClassDefinition classDefinition) {
        this.endClass(l, classDefinition.getName().getFlatName().getName());
    }

    @Deprecated
    protected void endClass(long l, Identifier identifier) {
        throw new RuntimeException("endClass method is abstract");
    }

    @Override
    @Deprecated
    public void defineField(long l, ClassDefinition classDefinition, String string, int n, Type type, IdentifierToken identifierToken, IdentifierToken[] identifierTokenArray, IdentifierToken[] identifierTokenArray2, Node node) {
        int n2;
        Identifier[] identifierArray = null;
        Identifier[] identifierArray2 = null;
        if (identifierTokenArray != null) {
            identifierArray = new Identifier[identifierTokenArray.length];
            for (n2 = 0; n2 < identifierTokenArray.length; ++n2) {
                identifierArray[n2] = identifierTokenArray[n2].id;
            }
        }
        if (identifierTokenArray2 != null) {
            identifierArray2 = new Identifier[identifierTokenArray2.length];
            for (n2 = 0; n2 < identifierTokenArray2.length; ++n2) {
                identifierArray2[n2] = identifierTokenArray2[n2].id;
            }
        }
        this.defineField(l, string, n, type, identifierToken.id, identifierArray, identifierArray2, node);
    }

    @Deprecated
    protected void defineField(long l, String string, int n, Type type, Identifier identifier, Identifier[] identifierArray, Identifier[] identifierArray2, Node node) {
        throw new RuntimeException("defineField method is abstract");
    }

    protected final void addArgument(Node node) {
        if (this.argIndex == this.args.length) {
            Node[] nodeArray = new Node[this.args.length * 2];
            System.arraycopy(this.args, 0, nodeArray, 0, this.args.length);
            this.args = nodeArray;
        }
        this.args[this.argIndex++] = node;
    }

    protected final Expression[] exprArgs(int n) {
        Expression[] expressionArray = new Expression[this.argIndex - n];
        System.arraycopy(this.args, n, expressionArray, 0, this.argIndex - n);
        this.argIndex = n;
        return expressionArray;
    }

    protected final Statement[] statArgs(int n) {
        Statement[] statementArray = new Statement[this.argIndex - n];
        System.arraycopy(this.args, n, statementArray, 0, this.argIndex - n);
        this.argIndex = n;
        return statementArray;
    }

    protected void expect(int n) throws SyntaxError, IOException {
        if (this.token != n) {
            switch (n) {
                case 60: {
                    this.env.error(this.scanner.prevPos, "identifier.expected");
                    break;
                }
                default: {
                    this.env.error(this.scanner.prevPos, "token.expected", opNames[n]);
                }
            }
            throw new SyntaxError();
        }
        this.scan();
    }

    protected Expression parseTypeExpression() throws SyntaxError, IOException {
        switch (this.token) {
            case 77: {
                return new TypeExpression(this.scan(), Type.tVoid);
            }
            case 78: {
                return new TypeExpression(this.scan(), Type.tBoolean);
            }
            case 70: {
                return new TypeExpression(this.scan(), Type.tByte);
            }
            case 71: {
                return new TypeExpression(this.scan(), Type.tChar);
            }
            case 72: {
                return new TypeExpression(this.scan(), Type.tShort);
            }
            case 73: {
                return new TypeExpression(this.scan(), Type.tInt);
            }
            case 74: {
                return new TypeExpression(this.scan(), Type.tLong);
            }
            case 75: {
                return new TypeExpression(this.scan(), Type.tFloat);
            }
            case 76: {
                return new TypeExpression(this.scan(), Type.tDouble);
            }
            case 60: {
                Expression expression = new IdentifierExpression(this.pos, this.scanner.idValue);
                this.scan();
                while (this.token == 46) {
                    expression = new FieldExpression(this.scan(), expression, this.scanner.idValue);
                    this.expect(60);
                }
                return expression;
            }
        }
        this.env.error(this.pos, "type.expected");
        throw new SyntaxError();
    }

    protected Expression parseMethodExpression(Expression expression, Identifier identifier) throws SyntaxError, IOException {
        long l = this.scan();
        int n = this.argIndex;
        if (this.token != 141) {
            this.addArgument(this.parseExpression());
            while (this.token == 0) {
                this.scan();
                this.addArgument(this.parseExpression());
            }
        }
        this.expect(141);
        return new MethodExpression(l, expression, identifier, this.exprArgs(n));
    }

    protected Expression parseNewInstanceExpression(long l, Expression expression, Expression expression2) throws SyntaxError, IOException {
        int n = this.argIndex;
        this.expect(140);
        if (this.token != 141) {
            this.addArgument(this.parseExpression());
            while (this.token == 0) {
                this.scan();
                this.addArgument(this.parseExpression());
            }
        }
        this.expect(141);
        ClassDefinition classDefinition = null;
        if (this.token == 138 && !(expression2 instanceof TypeExpression)) {
            long l2 = this.pos;
            Identifier identifier = FieldExpression.toIdentifier(expression2);
            if (identifier == null) {
                this.env.error(expression2.getWhere(), "type.expected");
            }
            Vector<IdentifierToken> vector = new Vector<IdentifierToken>(1);
            Vector vector2 = new Vector(0);
            vector.addElement(new IdentifierToken(idNull));
            if (this.token == 113 || this.token == 112) {
                this.env.error(this.pos, "anonymous.extends");
                this.parseInheritance(vector, vector2);
            }
            classDefinition = this.parseClassBody(new IdentifierToken(l2, idNull), 196608, 56, null, vector, vector2, expression2.getWhere());
        }
        if (expression == null && classDefinition == null) {
            return new NewInstanceExpression(l, expression2, this.exprArgs(n));
        }
        return new NewInstanceExpression(l, expression2, this.exprArgs(n), expression, classDefinition);
    }

    protected Expression parseTerm() throws SyntaxError, IOException {
        switch (this.token) {
            case 63: {
                char c = this.scanner.charValue;
                return new CharExpression(this.scan(), c);
            }
            case 65: {
                int n = this.scanner.intValue;
                long l = this.scan();
                if (n < 0 && this.radix == 10) {
                    this.env.error(l, "overflow.int.dec");
                }
                return new IntExpression(l, n);
            }
            case 66: {
                long l = this.scanner.longValue;
                long l2 = this.scan();
                if (l < 0L && this.radix == 10) {
                    this.env.error(l2, "overflow.long.dec");
                }
                return new LongExpression(l2, l);
            }
            case 67: {
                float f = this.scanner.floatValue;
                return new FloatExpression(this.scan(), f);
            }
            case 68: {
                double d = this.scanner.doubleValue;
                return new DoubleExpression(this.scan(), d);
            }
            case 69: {
                String string = this.scanner.stringValue;
                return new StringExpression(this.scan(), string);
            }
            case 60: {
                Identifier identifier = this.scanner.idValue;
                long l = this.scan();
                return this.token == 140 ? this.parseMethodExpression(null, identifier) : new IdentifierExpression(l, identifier);
            }
            case 80: {
                return new BooleanExpression(this.scan(), true);
            }
            case 81: {
                return new BooleanExpression(this.scan(), false);
            }
            case 84: {
                return new NullExpression(this.scan());
            }
            case 82: {
                ThisExpression thisExpression = new ThisExpression(this.scan());
                return this.token == 140 ? this.parseMethodExpression(thisExpression, idInit) : thisExpression;
            }
            case 83: {
                SuperExpression superExpression = new SuperExpression(this.scan());
                return this.token == 140 ? this.parseMethodExpression(superExpression, idInit) : superExpression;
            }
            case 70: 
            case 71: 
            case 72: 
            case 73: 
            case 74: 
            case 75: 
            case 76: 
            case 77: 
            case 78: {
                return this.parseTypeExpression();
            }
            case 29: {
                long l = this.scan();
                switch (this.token) {
                    case 65: {
                        int n = this.scanner.intValue;
                        long l3 = this.scan();
                        if (n < 0 && this.radix == 10) {
                            this.env.error(l3, "overflow.int.dec");
                        }
                        return new IntExpression(l3, n);
                    }
                    case 66: {
                        long l4 = this.scanner.longValue;
                        long l5 = this.scan();
                        if (l4 < 0L && this.radix == 10) {
                            this.env.error(l5, "overflow.long.dec");
                        }
                        return new LongExpression(l5, l4);
                    }
                    case 67: {
                        float f = this.scanner.floatValue;
                        return new FloatExpression(this.scan(), f);
                    }
                    case 68: {
                        double d = this.scanner.doubleValue;
                        return new DoubleExpression(this.scan(), d);
                    }
                }
                return new PositiveExpression(l, this.parseTerm());
            }
            case 30: {
                long l = this.scan();
                switch (this.token) {
                    case 65: {
                        int n = -this.scanner.intValue;
                        return new IntExpression(this.scan(), n);
                    }
                    case 66: {
                        long l6 = -this.scanner.longValue;
                        return new LongExpression(this.scan(), l6);
                    }
                    case 67: {
                        float f = -this.scanner.floatValue;
                        return new FloatExpression(this.scan(), f);
                    }
                    case 68: {
                        double d = -this.scanner.doubleValue;
                        return new DoubleExpression(this.scan(), d);
                    }
                }
                return new NegativeExpression(l, this.parseTerm());
            }
            case 37: {
                return new NotExpression(this.scan(), this.parseTerm());
            }
            case 38: {
                return new BitNotExpression(this.scan(), this.parseTerm());
            }
            case 50: {
                return new PreIncExpression(this.scan(), this.parseTerm());
            }
            case 51: {
                return new PreDecExpression(this.scan(), this.parseTerm());
            }
            case 140: {
                long l = this.scan();
                Expression expression = this.parseExpression();
                this.expect(141);
                if (expression.getOp() == 147) {
                    return new CastExpression(l, expression, this.parseTerm());
                }
                switch (this.token) {
                    case 50: {
                        return new PostIncExpression(this.scan(), expression);
                    }
                    case 51: {
                        return new PostDecExpression(this.scan(), expression);
                    }
                    case 37: 
                    case 38: 
                    case 49: 
                    case 60: 
                    case 63: 
                    case 65: 
                    case 66: 
                    case 67: 
                    case 68: 
                    case 69: 
                    case 80: 
                    case 81: 
                    case 82: 
                    case 83: 
                    case 84: 
                    case 140: {
                        return new CastExpression(l, expression, this.parseTerm());
                    }
                }
                return new ExprExpression(l, expression);
            }
            case 138: {
                long l = this.scan();
                int n = this.argIndex;
                if (this.token != 139) {
                    this.addArgument(this.parseExpression());
                    while (this.token == 0) {
                        this.scan();
                        if (this.token == 139) break;
                        this.addArgument(this.parseExpression());
                    }
                }
                this.expect(139);
                return new ArrayExpression(l, this.exprArgs(n));
            }
            case 49: {
                long l = this.scan();
                int n = this.argIndex;
                if (this.token == 140) {
                    this.scan();
                    Expression expression = this.parseExpression();
                    this.expect(141);
                    this.env.error(l, "not.supported", "new(...)");
                    return new NullExpression(l);
                }
                Expression expression = this.parseTypeExpression();
                if (this.token == 142) {
                    while (this.token == 142) {
                        this.scan();
                        this.addArgument(this.token != 143 ? this.parseExpression() : null);
                        this.expect(143);
                    }
                    Expression[] expressionArray = this.exprArgs(n);
                    if (this.token == 138) {
                        return new NewArrayExpression(l, expression, expressionArray, this.parseTerm());
                    }
                    return new NewArrayExpression(l, expression, expressionArray);
                }
                return this.parseNewInstanceExpression(l, null, expression);
            }
        }
        this.env.error(this.scanner.prevPos, "missing.term");
        return new IntExpression(this.pos, 0);
    }

    protected Expression parseExpression() throws SyntaxError, IOException {
        for (Expression expression = this.parseTerm(); expression != null; expression = expression.order()) {
            Expression expression2 = this.parseBinaryExpression(expression);
            if (expression2 == null) {
                return expression;
            }
            expression = expression2;
        }
        return null;
    }

    protected Expression parseBinaryExpression(Expression expression) throws SyntaxError, IOException {
        if (expression != null) {
            switch (this.token) {
                case 142: {
                    long l = this.scan();
                    Expression expression2 = this.token != 143 ? this.parseExpression() : null;
                    this.expect(143);
                    expression = new ArrayAccessExpression(l, expression, expression2);
                    break;
                }
                case 50: {
                    expression = new PostIncExpression(this.scan(), expression);
                    break;
                }
                case 51: {
                    expression = new PostDecExpression(this.scan(), expression);
                    break;
                }
                case 46: {
                    long l = this.scan();
                    if (this.token == 82) {
                        long l2 = this.scan();
                        if (this.token == 140) {
                            expression = new ThisExpression(l2, expression);
                            expression = this.parseMethodExpression(expression, idInit);
                            break;
                        }
                        expression = new FieldExpression(l, expression, idThis);
                        break;
                    }
                    if (this.token == 83) {
                        long l3 = this.scan();
                        if (this.token == 140) {
                            expression = new SuperExpression(l3, expression);
                            expression = this.parseMethodExpression(expression, idInit);
                            break;
                        }
                        expression = new FieldExpression(l, expression, idSuper);
                        break;
                    }
                    if (this.token == 49) {
                        this.scan();
                        if (this.token != 60) {
                            this.expect(60);
                        }
                        expression = this.parseNewInstanceExpression(l, expression, this.parseTypeExpression());
                        break;
                    }
                    if (this.token == 111) {
                        this.scan();
                        expression = new FieldExpression(l, expression, idClass);
                        break;
                    }
                    Identifier identifier = this.scanner.idValue;
                    this.expect(60);
                    if (this.token == 140) {
                        expression = this.parseMethodExpression(expression, identifier);
                        break;
                    }
                    expression = new FieldExpression(l, expression, identifier);
                    break;
                }
                case 25: {
                    expression = new InstanceOfExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 29: {
                    expression = new AddExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 30: {
                    expression = new SubtractExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 33: {
                    expression = new MultiplyExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 31: {
                    expression = new DivideExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 32: {
                    expression = new RemainderExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 26: {
                    expression = new ShiftLeftExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 27: {
                    expression = new ShiftRightExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 28: {
                    expression = new UnsignedShiftRightExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 24: {
                    expression = new LessExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 23: {
                    expression = new LessOrEqualExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 22: {
                    expression = new GreaterExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 21: {
                    expression = new GreaterOrEqualExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 20: {
                    expression = new EqualExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 19: {
                    expression = new NotEqualExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 18: {
                    expression = new BitAndExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 17: {
                    expression = new BitXorExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 16: {
                    expression = new BitOrExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 15: {
                    expression = new AndExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 14: {
                    expression = new OrExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 1: {
                    expression = new AssignExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 2: {
                    expression = new AssignMultiplyExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 3: {
                    expression = new AssignDivideExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 4: {
                    expression = new AssignRemainderExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 5: {
                    expression = new AssignAddExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 6: {
                    expression = new AssignSubtractExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 7: {
                    expression = new AssignShiftLeftExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 8: {
                    expression = new AssignShiftRightExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 9: {
                    expression = new AssignUnsignedShiftRightExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 10: {
                    expression = new AssignBitAndExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 11: {
                    expression = new AssignBitOrExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 12: {
                    expression = new AssignBitXorExpression(this.scan(), expression, this.parseTerm());
                    break;
                }
                case 137: {
                    long l = this.scan();
                    Expression expression3 = this.parseExpression();
                    this.expect(136);
                    Expression expression4 = this.parseExpression();
                    if (expression4 instanceof AssignExpression || expression4 instanceof AssignOpExpression) {
                        this.env.error(expression4.getWhere(), "assign.in.conditionalexpr");
                    }
                    expression = new ConditionalExpression(l, expression, expression3, expression4);
                    break;
                }
                default: {
                    return null;
                }
            }
        }
        return expression;
    }

    protected boolean recoverStatement() throws SyntaxError, IOException {
        block6: while (true) {
            switch (this.token) {
                case -1: 
                case 90: 
                case 92: 
                case 93: 
                case 94: 
                case 98: 
                case 99: 
                case 100: 
                case 101: 
                case 102: 
                case 103: 
                case 138: 
                case 139: {
                    return true;
                }
                case 77: 
                case 111: 
                case 114: 
                case 120: 
                case 121: 
                case 124: 
                case 125: 
                case 126: {
                    this.expect(139);
                    return false;
                }
                case 140: {
                    this.match(140, 141);
                    this.scan();
                    continue block6;
                }
                case 142: {
                    this.match(142, 143);
                    this.scan();
                    continue block6;
                }
            }
            this.scan();
        }
    }

    protected Statement parseDeclaration(long l, int n, Expression expression) throws SyntaxError, IOException {
        int n2 = this.argIndex;
        if (this.token == 60) {
            this.addArgument(new VarDeclarationStatement(this.pos, this.parseExpression()));
            while (this.token == 0) {
                this.scan();
                this.addArgument(new VarDeclarationStatement(this.pos, this.parseExpression()));
            }
        }
        return new DeclarationStatement(l, n, expression, this.statArgs(n2));
    }

    protected void topLevelExpression(Expression expression) {
        switch (expression.getOp()) {
            case 1: 
            case 2: 
            case 3: 
            case 4: 
            case 5: 
            case 6: 
            case 7: 
            case 8: 
            case 9: 
            case 10: 
            case 11: 
            case 12: 
            case 39: 
            case 40: 
            case 42: 
            case 44: 
            case 45: 
            case 47: {
                return;
            }
        }
        this.env.error(expression.getWhere(), "invalid.expr");
    }

    protected Statement parseStatement() throws SyntaxError, IOException {
        switch (this.token) {
            case 135: {
                return new CompoundStatement(this.scan(), new Statement[0]);
            }
            case 138: {
                return this.parseBlockStatement();
            }
            case 90: {
                long l = this.scan();
                this.expect(140);
                Expression expression = this.parseExpression();
                this.expect(141);
                Statement statement = this.parseStatement();
                if (this.token == 91) {
                    this.scan();
                    return new IfStatement(l, expression, statement, this.parseStatement());
                }
                return new IfStatement(l, expression, statement, null);
            }
            case 91: {
                this.env.error(this.scan(), "else.without.if");
                return this.parseStatement();
            }
            case 92: {
                long l;
                long l2 = this.scan();
                Statement statement = null;
                Expression expression = null;
                Expression expression2 = null;
                this.expect(140);
                if (this.token != 135) {
                    l = this.pos;
                    int n = this.parseModifiers(16);
                    Expression expression3 = this.parseExpression();
                    if (this.token == 60) {
                        statement = this.parseDeclaration(l, n, expression3);
                    } else {
                        if (n != 0) {
                            this.expect(60);
                        }
                        this.topLevelExpression(expression3);
                        while (this.token == 0) {
                            long l3 = this.scan();
                            Expression expression4 = this.parseExpression();
                            this.topLevelExpression(expression4);
                            expression3 = new CommaExpression(l3, expression3, expression4);
                        }
                        statement = new ExpressionStatement(l, expression3);
                    }
                }
                this.expect(135);
                if (this.token != 135) {
                    expression = this.parseExpression();
                }
                this.expect(135);
                if (this.token != 141) {
                    expression2 = this.parseExpression();
                    this.topLevelExpression(expression2);
                    while (this.token == 0) {
                        l = this.scan();
                        Expression expression5 = this.parseExpression();
                        this.topLevelExpression(expression5);
                        expression2 = new CommaExpression(l, expression2, expression5);
                    }
                }
                this.expect(141);
                return new ForStatement(l2, statement, expression, expression2, this.parseStatement());
            }
            case 93: {
                long l = this.scan();
                this.expect(140);
                Expression expression = this.parseExpression();
                this.expect(141);
                return new WhileStatement(l, expression, this.parseStatement());
            }
            case 94: {
                long l = this.scan();
                Statement statement = this.parseStatement();
                this.expect(93);
                this.expect(140);
                Expression expression = this.parseExpression();
                this.expect(141);
                this.expect(135);
                return new DoStatement(l, statement, expression);
            }
            case 98: {
                long l = this.scan();
                Identifier identifier = null;
                if (this.token == 60) {
                    identifier = this.scanner.idValue;
                    this.scan();
                }
                this.expect(135);
                return new BreakStatement(l, identifier);
            }
            case 99: {
                long l = this.scan();
                Identifier identifier = null;
                if (this.token == 60) {
                    identifier = this.scanner.idValue;
                    this.scan();
                }
                this.expect(135);
                return new ContinueStatement(l, identifier);
            }
            case 100: {
                long l = this.scan();
                Expression expression = null;
                if (this.token != 135) {
                    expression = this.parseExpression();
                }
                this.expect(135);
                return new ReturnStatement(l, expression);
            }
            case 95: {
                long l = this.scan();
                int n = this.argIndex;
                this.expect(140);
                Expression expression = this.parseExpression();
                this.expect(141);
                this.expect(138);
                while (this.token != -1 && this.token != 139) {
                    int n2 = this.argIndex;
                    try {
                        switch (this.token) {
                            case 96: {
                                this.addArgument(new CaseStatement(this.scan(), this.parseExpression()));
                                this.expect(136);
                                break;
                            }
                            case 97: {
                                this.addArgument(new CaseStatement(this.scan(), null));
                                this.expect(136);
                                break;
                            }
                            default: {
                                this.addArgument(this.parseStatement());
                                break;
                            }
                        }
                    } catch (SyntaxError syntaxError) {
                        this.argIndex = n2;
                        if (this.recoverStatement()) continue;
                        throw syntaxError;
                    }
                }
                this.expect(139);
                return new SwitchStatement(l, expression, this.statArgs(n));
            }
            case 96: {
                this.env.error(this.pos, "case.without.switch");
                while (this.token == 96) {
                    this.scan();
                    this.parseExpression();
                    this.expect(136);
                }
                return this.parseStatement();
            }
            case 97: {
                this.env.error(this.pos, "default.without.switch");
                this.scan();
                this.expect(136);
                return this.parseStatement();
            }
            case 101: {
                long l = this.scan();
                Object var3_24 = null;
                int n = this.argIndex;
                boolean bl = false;
                Statement statement = this.parseBlockStatement();
                if (var3_24 != null) {
                    // empty if block
                }
                while (this.token == 102) {
                    long l4 = this.pos;
                    this.expect(102);
                    this.expect(140);
                    int n3 = this.parseModifiers(16);
                    Expression expression = this.parseExpression();
                    IdentifierToken identifierToken = this.scanner.getIdToken();
                    this.expect(60);
                    identifierToken.modifiers = n3;
                    this.expect(141);
                    this.addArgument(new CatchStatement(l4, expression, identifierToken, this.parseBlockStatement()));
                    bl = true;
                }
                if (bl) {
                    statement = new TryStatement(l, statement, this.statArgs(n));
                }
                if (this.token == 103) {
                    this.scan();
                    return new FinallyStatement(l, statement, this.parseBlockStatement());
                }
                if (bl || var3_24 != null) {
                    return statement;
                }
                this.env.error(this.pos, "try.without.catch.finally");
                return new TryStatement(l, statement, null);
            }
            case 102: {
                Statement statement;
                this.env.error(this.pos, "catch.without.try");
                do {
                    this.scan();
                    this.expect(140);
                    this.parseModifiers(16);
                    this.parseExpression();
                    this.expect(60);
                    this.expect(141);
                    statement = this.parseBlockStatement();
                } while (this.token == 102);
                if (this.token == 103) {
                    this.scan();
                    statement = this.parseBlockStatement();
                }
                return statement;
            }
            case 103: {
                this.env.error(this.pos, "finally.without.try");
                this.scan();
                return this.parseBlockStatement();
            }
            case 104: {
                long l = this.scan();
                Expression expression = this.parseExpression();
                this.expect(135);
                return new ThrowStatement(l, expression);
            }
            case 58: {
                long l = this.scan();
                this.expect(60);
                this.expect(135);
                this.env.error(l, "not.supported", "goto");
                return new CompoundStatement(l, new Statement[0]);
            }
            case 126: {
                long l = this.scan();
                this.expect(140);
                Expression expression = this.parseExpression();
                this.expect(141);
                return new SynchronizedStatement(l, expression, this.parseBlockStatement());
            }
            case 111: 
            case 114: {
                return this.parseLocalClass(0);
            }
            case 123: 
            case 128: 
            case 130: 
            case 131: {
                long l = this.pos;
                int n = this.parseModifiers(2098192);
                switch (this.token) {
                    case 111: 
                    case 114: {
                        return this.parseLocalClass(n);
                    }
                    case 60: 
                    case 70: 
                    case 71: 
                    case 72: 
                    case 73: 
                    case 74: 
                    case 75: 
                    case 76: 
                    case 78: {
                        if ((n & 0x200400) != 0) {
                            n &= 0xFFDFFBFF;
                            this.expect(111);
                        }
                        Expression expression = this.parseExpression();
                        if (this.token != 60) {
                            this.expect(60);
                        }
                        Statement statement = this.parseDeclaration(l, n, expression);
                        this.expect(135);
                        return statement;
                    }
                }
                this.env.error(this.pos, "type.expected");
                throw new SyntaxError();
            }
            case 77: 
            case 120: 
            case 121: 
            case 124: 
            case 125: {
                this.env.error(this.pos, "statement.expected");
                throw new SyntaxError();
            }
        }
        long l = this.pos;
        Expression expression = this.parseExpression();
        if (this.token == 60) {
            Statement statement = this.parseDeclaration(l, 0, expression);
            this.expect(135);
            return statement;
        }
        if (this.token == 136) {
            this.scan();
            Statement statement = this.parseStatement();
            statement.setLabel(this.env, expression);
            return statement;
        }
        this.topLevelExpression(expression);
        this.expect(135);
        return new ExpressionStatement(l, expression);
    }

    protected Statement parseBlockStatement() throws SyntaxError, IOException {
        if (this.token != 138) {
            this.env.error(this.scanner.prevPos, "token.expected", opNames[138]);
            return this.parseStatement();
        }
        long l = this.scan();
        int n = this.argIndex;
        while (this.token != -1 && this.token != 139) {
            int n2 = this.argIndex;
            try {
                this.addArgument(this.parseStatement());
            } catch (SyntaxError syntaxError) {
                this.argIndex = n2;
                if (this.recoverStatement()) continue;
                throw syntaxError;
            }
        }
        this.expect(139);
        return new CompoundStatement(l, this.statArgs(n));
    }

    protected IdentifierToken parseName(boolean bl) throws SyntaxError, IOException {
        IdentifierToken identifierToken = this.scanner.getIdToken();
        this.expect(60);
        if (this.token != 46) {
            return identifierToken;
        }
        StringBuffer stringBuffer = new StringBuffer(identifierToken.id.toString());
        while (this.token == 46) {
            this.scan();
            if (this.token == 33 && bl) {
                this.scan();
                stringBuffer.append(".*");
                break;
            }
            stringBuffer.append('.');
            if (this.token == 60) {
                stringBuffer.append(this.scanner.idValue);
            }
            this.expect(60);
        }
        identifierToken.id = Identifier.lookup(stringBuffer.toString());
        return identifierToken;
    }

    @Deprecated
    protected Identifier parseIdentifier(boolean bl) throws SyntaxError, IOException {
        return this.parseName((boolean)bl).id;
    }

    protected Type parseType() throws SyntaxError, IOException {
        Type type;
        switch (this.token) {
            case 60: {
                type = Type.tClass(this.parseName((boolean)false).id);
                break;
            }
            case 77: {
                this.scan();
                type = Type.tVoid;
                break;
            }
            case 78: {
                this.scan();
                type = Type.tBoolean;
                break;
            }
            case 70: {
                this.scan();
                type = Type.tByte;
                break;
            }
            case 71: {
                this.scan();
                type = Type.tChar;
                break;
            }
            case 72: {
                this.scan();
                type = Type.tShort;
                break;
            }
            case 73: {
                this.scan();
                type = Type.tInt;
                break;
            }
            case 75: {
                this.scan();
                type = Type.tFloat;
                break;
            }
            case 74: {
                this.scan();
                type = Type.tLong;
                break;
            }
            case 76: {
                this.scan();
                type = Type.tDouble;
                break;
            }
            default: {
                this.env.error(this.pos, "type.expected");
                throw new SyntaxError();
            }
        }
        return this.parseArrayBrackets(type);
    }

    protected Type parseArrayBrackets(Type type) throws SyntaxError, IOException {
        while (this.token == 142) {
            this.scan();
            if (this.token != 143) {
                this.env.error(this.pos, "array.dim.in.decl");
                this.parseExpression();
            }
            this.expect(143);
            type = Type.tArray(type);
        }
        return type;
    }

    private void addArgument(int n, Type type, IdentifierToken identifierToken) {
        identifierToken.modifiers = n;
        if (this.aCount >= this.aTypes.length) {
            Type[] typeArray = new Type[this.aCount * 2];
            System.arraycopy(this.aTypes, 0, typeArray, 0, this.aCount);
            this.aTypes = typeArray;
            IdentifierToken[] identifierTokenArray = new IdentifierToken[this.aCount * 2];
            System.arraycopy(this.aNames, 0, identifierTokenArray, 0, this.aCount);
            this.aNames = identifierTokenArray;
        }
        this.aTypes[this.aCount] = type;
        this.aNames[this.aCount++] = identifierToken;
    }

    protected int parseModifiers(int n) throws IOException {
        int n2 = 0;
        while (true) {
            if (this.token == 123) {
                this.env.error(this.pos, "not.supported", "const");
                this.scan();
            }
            int n3 = 0;
            switch (this.token) {
                case 120: {
                    n3 = 2;
                    break;
                }
                case 121: {
                    n3 = 1;
                    break;
                }
                case 122: {
                    n3 = 4;
                    break;
                }
                case 124: {
                    n3 = 8;
                    break;
                }
                case 125: {
                    n3 = 128;
                    break;
                }
                case 128: {
                    n3 = 16;
                    break;
                }
                case 130: {
                    n3 = 1024;
                    break;
                }
                case 127: {
                    n3 = 256;
                    break;
                }
                case 129: {
                    n3 = 64;
                    break;
                }
                case 126: {
                    n3 = 32;
                    break;
                }
                case 131: {
                    n3 = 0x200000;
                }
            }
            if ((n3 & n) == 0) break;
            if ((n3 & n2) != 0) {
                this.env.error(this.pos, "repeated.modifier");
            }
            n2 |= n3;
            this.scan();
        }
        return n2;
    }

    protected void parseField() throws SyntaxError, IOException {
        if (this.token == 135) {
            this.scan();
            return;
        }
        String string = this.scanner.docComment;
        long l = this.pos;
        int n = this.parseModifiers(2098687);
        if (n == (n & 8) && this.token == 138) {
            this.actions.defineField(l, this.curClass, string, n, Type.tMethod(Type.tVoid), new IdentifierToken(idClassInit), null, null, this.parseStatement());
            return;
        }
        if (this.token == 111 || this.token == 114) {
            this.parseNamedClass(n, 111, string);
            return;
        }
        l = this.pos;
        Type type = this.parseType();
        IdentifierToken identifierToken = null;
        switch (this.token) {
            case 60: {
                identifierToken = this.scanner.getIdToken();
                l = this.scan();
                break;
            }
            case 140: {
                identifierToken = new IdentifierToken(idInit);
                if ((n & 0x200000) == 0) break;
                this.env.error(this.pos, "bad.constructor.modifier");
                break;
            }
            default: {
                this.expect(60);
            }
        }
        if (this.token == 140) {
            Object[] objectArray;
            IdentifierToken[] identifierTokenArray;
            this.scan();
            this.aCount = 0;
            if (this.token != 141) {
                int n2 = this.parseModifiers(16);
                identifierTokenArray = this.parseType();
                objectArray = this.scanner.getIdToken();
                this.expect(60);
                identifierTokenArray = this.parseArrayBrackets((Type)identifierTokenArray);
                this.addArgument(n2, (Type)identifierTokenArray, (IdentifierToken)objectArray);
                while (this.token == 0) {
                    this.scan();
                    n2 = this.parseModifiers(16);
                    identifierTokenArray = this.parseType();
                    objectArray = this.scanner.getIdToken();
                    this.expect(60);
                    identifierTokenArray = this.parseArrayBrackets((Type)identifierTokenArray);
                    this.addArgument(n2, (Type)identifierTokenArray, (IdentifierToken)objectArray);
                }
            }
            this.expect(141);
            type = this.parseArrayBrackets(type);
            Type[] typeArray = new Type[this.aCount];
            System.arraycopy(this.aTypes, 0, typeArray, 0, this.aCount);
            identifierTokenArray = new IdentifierToken[this.aCount];
            System.arraycopy(this.aNames, 0, identifierTokenArray, 0, this.aCount);
            type = Type.tMethod(type, typeArray);
            objectArray = null;
            if (this.token == 144) {
                Vector<IdentifierToken> vector = new Vector<IdentifierToken>();
                this.scan();
                vector.addElement(this.parseName(false));
                while (this.token == 0) {
                    this.scan();
                    vector.addElement(this.parseName(false));
                }
                objectArray = new IdentifierToken[vector.size()];
                vector.copyInto(objectArray);
            }
            switch (this.token) {
                case 138: {
                    int n3 = this.FPstate;
                    if ((n & 0x200000) != 0) {
                        this.FPstate = 0x200000;
                    } else {
                        n |= this.FPstate & 0x200000;
                    }
                    this.actions.defineField(l, this.curClass, string, n, type, identifierToken, identifierTokenArray, (IdentifierToken[])objectArray, this.parseStatement());
                    this.FPstate = n3;
                    break;
                }
                case 135: {
                    this.scan();
                    this.actions.defineField(l, this.curClass, string, n, type, identifierToken, identifierTokenArray, (IdentifierToken[])objectArray, null);
                    break;
                }
                default: {
                    if ((n & 0x500) == 0) {
                        this.expect(138);
                        break;
                    }
                    this.expect(135);
                }
            }
            return;
        }
        while (true) {
            l = this.pos;
            Type type2 = this.parseArrayBrackets(type);
            Expression expression = null;
            if (this.token == 1) {
                this.scan();
                expression = this.parseExpression();
            }
            this.actions.defineField(l, this.curClass, string, n, type2, identifierToken, null, null, expression);
            if (this.token != 0) {
                this.expect(135);
                return;
            }
            this.scan();
            identifierToken = this.scanner.getIdToken();
            this.expect(60);
        }
    }

    protected void recoverField(ClassDefinition classDefinition) throws SyntaxError, IOException {
        block7: while (true) {
            switch (this.token) {
                case -1: 
                case 70: 
                case 71: 
                case 72: 
                case 73: 
                case 74: 
                case 75: 
                case 76: 
                case 77: 
                case 78: 
                case 120: 
                case 121: 
                case 124: 
                case 125: 
                case 126: 
                case 128: {
                    return;
                }
                case 138: {
                    this.match(138, 139);
                    this.scan();
                    continue block7;
                }
                case 140: {
                    this.match(140, 141);
                    this.scan();
                    continue block7;
                }
                case 142: {
                    this.match(142, 143);
                    this.scan();
                    continue block7;
                }
                case 110: 
                case 111: 
                case 114: 
                case 115: 
                case 139: {
                    this.actions.endClass(this.pos, classDefinition);
                    throw new SyntaxError();
                }
            }
            this.scan();
        }
    }

    protected void parseClass() throws SyntaxError, IOException {
        String string = this.scanner.docComment;
        int n = this.parseModifiers(2098719);
        this.parseNamedClass(n, 115, string);
    }

    protected Statement parseLocalClass(int n) throws SyntaxError, IOException {
        long l = this.pos;
        ClassDefinition classDefinition = this.parseNamedClass(0x20000 | n, 105, null);
        Statement[] statementArray = new Statement[]{new VarDeclarationStatement(l, new LocalMember(classDefinition), null)};
        TypeExpression typeExpression = new TypeExpression(l, classDefinition.getType());
        return new DeclarationStatement(l, 0, typeExpression, statementArray);
    }

    protected ClassDefinition parseNamedClass(int n, int n2, String string) throws SyntaxError, IOException {
        switch (this.token) {
            case 114: {
                this.scan();
                n |= 0x200;
                break;
            }
            case 111: {
                this.scan();
                break;
            }
            default: {
                this.env.error(this.pos, "class.expected");
            }
        }
        int n3 = this.FPstate;
        if ((n & 0x200000) != 0) {
            this.FPstate = 0x200000;
        } else {
            n |= this.FPstate & 0x200000;
        }
        IdentifierToken identifierToken = this.scanner.getIdToken();
        long l = this.pos;
        this.expect(60);
        Vector vector = new Vector();
        Vector vector2 = new Vector();
        this.parseInheritance(vector, vector2);
        ClassDefinition classDefinition = this.parseClassBody(identifierToken, n, n2, string, vector, vector2, l);
        this.FPstate = n3;
        return classDefinition;
    }

    protected void parseInheritance(Vector vector, Vector vector2) throws SyntaxError, IOException {
        if (this.token == 112) {
            this.scan();
            vector.addElement(this.parseName(false));
            while (this.token == 0) {
                this.scan();
                vector.addElement(this.parseName(false));
            }
        }
        if (this.token == 113) {
            this.scan();
            vector2.addElement(this.parseName(false));
            while (this.token == 0) {
                this.scan();
                vector2.addElement(this.parseName(false));
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected ClassDefinition parseClassBody(IdentifierToken identifierToken, int n, int n2, String string, Vector vector, Vector vector2, long l) throws SyntaxError, IOException {
        IdentifierToken identifierToken2 = null;
        if ((n & 0x200) != 0) {
            if (vector2.size() > 0) {
                this.env.error(((IdentifierToken)vector2.elementAt(0)).getWhere(), "intf.impl.intf");
            }
            vector2 = vector;
        } else if (vector.size() > 0) {
            if (vector.size() > 1) {
                this.env.error(((IdentifierToken)vector.elementAt(1)).getWhere(), "multiple.inherit");
            }
            identifierToken2 = (IdentifierToken)vector.elementAt(0);
        }
        ClassDefinition classDefinition = this.curClass;
        Object[] objectArray = new IdentifierToken[vector2.size()];
        vector2.copyInto(objectArray);
        ClassDefinition classDefinition2 = this.actions.beginClass(l, string, n, identifierToken, identifierToken2, (IdentifierToken[])objectArray);
        this.expect(138);
        while (this.token != -1 && this.token != 139) {
            try {
                this.curClass = classDefinition2;
                this.parseField();
            } catch (SyntaxError syntaxError) {
                this.recoverField(classDefinition2);
            } finally {
                this.curClass = classDefinition;
            }
        }
        this.expect(139);
        this.actions.endClass(this.scanner.prevPos, classDefinition2);
        return classDefinition2;
    }

    protected void recoverFile() throws IOException {
        block7: while (true) {
            switch (this.token) {
                case 111: 
                case 114: {
                    return;
                }
                case 138: {
                    this.match(138, 139);
                    this.scan();
                    continue block7;
                }
                case 140: {
                    this.match(140, 141);
                    this.scan();
                    continue block7;
                }
                case 142: {
                    this.match(142, 143);
                    this.scan();
                    continue block7;
                }
                case -1: {
                    return;
                }
            }
            this.scan();
        }
    }

    public void parseFile() {
        try {
            IdentifierToken identifierToken;
            long l;
            try {
                if (this.token == 115) {
                    l = this.scan();
                    identifierToken = this.parseName(false);
                    this.expect(135);
                    this.actions.packageDeclaration(l, identifierToken);
                }
            } catch (SyntaxError syntaxError) {
                this.recoverFile();
            }
            while (this.token == 110) {
                try {
                    l = this.scan();
                    identifierToken = this.parseName(true);
                    this.expect(135);
                    if (identifierToken.id.getName().equals(idStar)) {
                        identifierToken.id = identifierToken.id.getQualifier();
                        this.actions.importPackage(l, identifierToken);
                        continue;
                    }
                    this.actions.importClass(l, identifierToken);
                } catch (SyntaxError syntaxError) {
                    this.recoverFile();
                }
            }
            block14: while (this.token != -1) {
                try {
                    switch (this.token) {
                        case 111: 
                        case 114: 
                        case 120: 
                        case 121: 
                        case 128: 
                        case 130: 
                        case 131: {
                            this.parseClass();
                            continue block14;
                        }
                        case 135: {
                            this.scan();
                            continue block14;
                        }
                        case -1: {
                            return;
                        }
                    }
                    this.env.error(this.pos, "toplevel.expected");
                    throw new SyntaxError();
                } catch (SyntaxError syntaxError) {
                    this.recoverFile();
                }
            }
        } catch (IOException iOException) {
            this.env.error(this.pos, "io.exception", this.env.getSource());
            return;
        }
    }

    @Override
    public long scan() throws IOException {
        if (this.scanner != this && this.scanner != null) {
            long l = this.scanner.scan();
            this.token = this.scanner.token;
            this.pos = this.scanner.pos;
            return l;
        }
        return super.scan();
    }

    @Override
    public void match(int n, int n2) throws IOException {
        if (this.scanner != this) {
            this.scanner.match(n, n2);
            this.token = this.scanner.token;
            this.pos = this.scanner.pos;
            return;
        }
        super.match(n, n2);
    }
}

