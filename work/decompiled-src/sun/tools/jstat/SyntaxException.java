/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import java.util.Set;
import sun.tools.jstat.ParserException;
import sun.tools.jstat.Token;

public class SyntaxException
extends ParserException {
    private String message;

    public SyntaxException(String string) {
        this.message = string;
    }

    public SyntaxException(int n, String string, String string2) {
        this.message = "Syntax error at line " + n + ": Expected " + string + ", Found " + string2;
    }

    public SyntaxException(int n, String string, Token token) {
        this.message = "Syntax error at line " + n + ": Expected " + string + ", Found " + token.toMessage();
    }

    public SyntaxException(int n, Token token, Token token2) {
        this.message = "Syntax error at line " + n + ": Expected " + token.toMessage() + ", Found " + token2.toMessage();
    }

    public SyntaxException(int n, Set set, Token token) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Syntax error at line " + n + ": Expected one of '");
        boolean bl = true;
        for (String string : set) {
            if (bl) {
                stringBuilder.append(string);
                bl = false;
                continue;
            }
            stringBuilder.append("|" + string);
        }
        stringBuilder.append("', Found " + token.toMessage());
        this.message = stringBuilder.toString();
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}

