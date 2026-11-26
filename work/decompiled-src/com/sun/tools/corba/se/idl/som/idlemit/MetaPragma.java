/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.som.idlemit;

import com.sun.tools.corba.se.idl.ForwardEntry;
import com.sun.tools.corba.se.idl.PragmaHandler;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.som.cff.Messages;
import java.util.Vector;

public class MetaPragma
extends PragmaHandler {
    public static int metaKey = SymtabEntry.getVariableKey();
    private static int initialState = 0;
    private static int commentState = 1;
    private static int textState = 2;
    private static int finalState = 3;

    @Override
    public boolean process(String string, String string2) {
        if (!string.equals("meta")) {
            return false;
        }
        try {
            SymtabEntry symtabEntry = this.scopedName();
            if (symtabEntry == null) {
                this.parseException(Messages.msg("idlemit.MetaPragma.scopedNameNotFound"));
                this.skipToEOL();
            } else {
                String string3 = this.currentToken() + this.getStringToEOL();
                Vector vector = (Vector)symtabEntry.dynamicVariable(metaKey);
                if (vector == null) {
                    vector = new Vector();
                    symtabEntry.dynamicVariable(metaKey, vector);
                }
                this.parseMsg(vector, string3);
            }
        } catch (Exception exception) {
            // empty catch block
        }
        return true;
    }

    public static void processForward(ForwardEntry forwardEntry) {
        Vector vector;
        try {
            vector = (Vector)forwardEntry.dynamicVariable(metaKey);
        } catch (Exception exception) {
            vector = null;
        }
        SymtabEntry symtabEntry = forwardEntry.type();
        if (vector != null && symtabEntry != null) {
            Vector vector2;
            try {
                vector2 = (Vector)symtabEntry.dynamicVariable(metaKey);
            } catch (Exception exception) {
                vector2 = null;
            }
            if (vector2 == null) {
                try {
                    symtabEntry.dynamicVariable(metaKey, vector);
                } catch (Exception exception) {}
            } else if (vector2 != vector) {
                for (int i = 0; i < vector.size(); ++i) {
                    try {
                        Object e = vector.elementAt(i);
                        vector2.addElement(e);
                        continue;
                    } catch (Exception exception) {
                        // empty catch block
                    }
                }
            }
        }
    }

    private void parseMsg(Vector vector, String string) {
        int n = initialState;
        String string2 = "";
        int n2 = 0;
        while (n != finalState) {
            boolean bl = n2 >= string.length();
            char c = ' ';
            boolean bl2 = false;
            boolean bl3 = false;
            boolean bl4 = false;
            boolean bl5 = false;
            boolean bl6 = false;
            if (!bl) {
                c = string.charAt(n2);
                if (c == '/' && n2 + 1 < string.length()) {
                    if (string.charAt(n2 + 1) == '/') {
                        bl3 = true;
                        ++n2;
                    } else if (string.charAt(n2 + 1) == '*') {
                        bl2 = true;
                        ++n2;
                    } else {
                        bl6 = true;
                    }
                } else if (c == '*' && n2 + 1 < string.length()) {
                    if (string.charAt(n2 + 1) == '/') {
                        bl5 = true;
                        ++n2;
                    } else {
                        bl6 = true;
                    }
                } else if (Character.isSpace(c) || c == ',' || c == ';') {
                    bl4 = true;
                } else {
                    bl6 = true;
                }
            }
            if (n == initialState) {
                if (bl2) {
                    n = commentState;
                } else if (bl3 || bl) {
                    n = finalState;
                } else if (bl6) {
                    n = textState;
                    string2 = string2 + c;
                }
            } else if (n == commentState) {
                if (bl) {
                    n = finalState;
                } else if (bl5) {
                    n = initialState;
                }
            } else if (n == textState) {
                if (bl || bl5 || bl3 || bl2 || bl4) {
                    if (!string2.equals("")) {
                        vector.addElement(string2);
                        string2 = "";
                    }
                    n = bl ? finalState : (bl2 ? commentState : initialState);
                } else if (bl6) {
                    string2 = string2 + c;
                }
            }
            ++n2;
        }
    }
}

