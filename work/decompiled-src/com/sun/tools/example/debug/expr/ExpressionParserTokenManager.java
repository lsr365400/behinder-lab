/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.example.debug.expr;

import com.sun.tools.example.debug.expr.ASCII_UCodeESC_CharStream;
import com.sun.tools.example.debug.expr.ExpressionParserConstants;
import com.sun.tools.example.debug.expr.Token;
import com.sun.tools.example.debug.expr.TokenMgrError;
import java.io.IOException;

public class ExpressionParserTokenManager
implements ExpressionParserConstants {
    static final long[] jjbitVec0 = new long[]{-2L, -1L, -1L, -1L};
    static final long[] jjbitVec2 = new long[]{0L, 0L, -1L, -1L};
    static final long[] jjbitVec3 = new long[]{2301339413881290750L, -16384L, 0xFFFFFFFFL, 0x600000000000000L};
    static final long[] jjbitVec4 = new long[]{0L, 0L, 0L, -36028797027352577L};
    static final long[] jjbitVec5 = new long[]{0L, -1L, -1L, -1L};
    static final long[] jjbitVec6 = new long[]{-1L, -1L, 65535L, 0L};
    static final long[] jjbitVec7 = new long[]{-1L, -1L, 0L, 0L};
    static final long[] jjbitVec8 = new long[]{0x3FFFFFFFFFFFL, 0L, 0L, 0L};
    static final int[] jjnextStates = new int[]{30, 31, 36, 37, 40, 41, 8, 49, 60, 61, 19, 20, 22, 10, 12, 45, 47, 2, 50, 51, 53, 4, 5, 8, 19, 20, 24, 22, 32, 33, 8, 40, 41, 8, 56, 57, 59, 63, 64, 66, 6, 7, 13, 14, 16, 21, 23, 25, 34, 35, 38, 39, 42, 43};
    public static final String[] jjstrLiteralImages = new String[]{"", null, null, null, null, null, null, null, null, "abstract", "boolean", "break", "byte", "case", "catch", "char", "class", "const", "continue", "default", "do", "double", "else", "extends", "false", "final", "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native", "new", "null", "package", "private", "protected", "public", "return", "short", "static", "super", "switch", "synchronized", "this", "throw", "throws", "transient", "true", "try", "void", "volatile", "while", null, null, null, null, null, null, null, null, null, null, null, "(", ")", "{", "}", "[", "]", ";", ",", ".", "=", ">", "<", "!", "~", "?", ":", "==", "<=", ">=", "!=", "||", "&&", "++", "--", "+", "-", "*", "/", "&", "|", "^", "%", "<<", ">>", ">>>", "+=", "-=", "*=", "/=", "&=", "|=", "^=", "%=", "<<=", ">>=", ">>>="};
    public static final String[] lexStateNames = new String[]{"DEFAULT"};
    static final long[] jjtoToken = new long[]{-8070450532247929343L, 0xFFFFFFFFFFFCEL};
    static final long[] jjtoSkip = new long[]{510L, 0L};
    static final long[] jjtoSpecial = new long[]{448L, 0L};
    private ASCII_UCodeESC_CharStream input_stream;
    private final int[] jjrounds = new int[67];
    private final int[] jjstateSet = new int[134];
    protected char curChar;
    int curLexState = 0;
    int defaultLexState = 0;
    int jjnewStateCnt;
    int jjround;
    int jjmatchedPos;
    int jjmatchedKind;

    private final int jjStopStringLiteralDfa_0(int n, long l, long l2) {
        switch (n) {
            case 0: {
                if ((l2 & 0x4000L) != 0L) {
                    return 4;
                }
                if ((l & 0x7FFFFFFFFFFFE00L) != 0L) {
                    this.jjmatchedKind = 67;
                    return 28;
                }
                if ((l2 & 0x100200000000L) != 0L) {
                    return 49;
                }
                return -1;
            }
            case 1: {
                if ((l & 0x7FFFFFFBFCFFE00L) != 0L) {
                    if (this.jjmatchedPos != 1) {
                        this.jjmatchedKind = 67;
                        this.jjmatchedPos = 1;
                    }
                    return 28;
                }
                if ((l & 0x40300000L) != 0L) {
                    return 28;
                }
                return -1;
            }
            case 2: {
                if ((l & 0x77FFFB3AFEFFE00L) != 0L) {
                    if (this.jjmatchedPos != 2) {
                        this.jjmatchedKind = 67;
                        this.jjmatchedPos = 2;
                    }
                    return 28;
                }
                if ((l & 0x80004C10000000L) != 0L) {
                    return 28;
                }
                return -1;
            }
            case 3: {
                if ((l & 0x63BFF2B8FAF4E00L) != 0L) {
                    this.jjmatchedKind = 67;
                    this.jjmatchedPos = 3;
                    return 28;
                }
                if ((l & 0x14400902040B000L) != 0L) {
                    return 28;
                }
                return -1;
            }
            case 4: {
                if ((l & 0x2235F2B80AC0600L) != 0L) {
                    if (this.jjmatchedPos != 4) {
                        this.jjmatchedKind = 67;
                        this.jjmatchedPos = 4;
                    }
                    return 28;
                }
                if ((l & 0x418A0000F034800L) != 0L) {
                    return 28;
                }
                return -1;
            }
            case 5: {
                if ((l & 0x222070A848C0600L) != 0L) {
                    this.jjmatchedKind = 67;
                    this.jjmatchedPos = 5;
                    return 28;
                }
                if ((l & 0x11582100200000L) != 0L) {
                    return 28;
                }
                return -1;
            }
            case 6: {
                if ((l & 0x222040A80040200L) != 0L) {
                    this.jjmatchedKind = 67;
                    this.jjmatchedPos = 6;
                    return 28;
                }
                if ((l & 0x30004880400L) != 0L) {
                    return 28;
                }
                return -1;
            }
            case 7: {
                if ((l & 0x22040A80000000L) != 0L) {
                    this.jjmatchedKind = 67;
                    this.jjmatchedPos = 7;
                    return 28;
                }
                if ((l & 0x200000000040200L) != 0L) {
                    return 28;
                }
                return -1;
            }
            case 8: {
                if ((l & 0x2000280000000L) != 0L) {
                    this.jjmatchedKind = 67;
                    this.jjmatchedPos = 8;
                    return 28;
                }
                if ((l & 0x20040800000000L) != 0L) {
                    return 28;
                }
                return -1;
            }
            case 9: {
                if ((l & 0x2000000000000L) != 0L) {
                    this.jjmatchedKind = 67;
                    this.jjmatchedPos = 9;
                    return 28;
                }
                if ((l & 0x280000000L) != 0L) {
                    return 28;
                }
                return -1;
            }
            case 10: {
                if ((l & 0x2000000000000L) != 0L) {
                    this.jjmatchedKind = 67;
                    this.jjmatchedPos = 10;
                    return 28;
                }
                return -1;
            }
        }
        return -1;
    }

    private final int jjStartNfa_0(int n, long l, long l2) {
        return this.jjMoveNfa_0(this.jjStopStringLiteralDfa_0(n, l, l2), n + 1);
    }

    private final int jjStopAtPos(int n, int n2) {
        this.jjmatchedKind = n2;
        this.jjmatchedPos = n;
        return n + 1;
    }

    private final int jjStartNfaWithStates_0(int n, int n2, int n3) {
        this.jjmatchedKind = n2;
        this.jjmatchedPos = n;
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            return n + 1;
        }
        return this.jjMoveNfa_0(n3, n + 1);
    }

    private final int jjMoveStringLiteralDfa0_0() {
        switch (this.curChar) {
            case '!': {
                this.jjmatchedKind = 82;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x2000000L);
            }
            case '%': {
                this.jjmatchedKind = 101;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x1000000000000L);
            }
            case '&': {
                this.jjmatchedKind = 98;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x200008000000L);
            }
            case '(': {
                return this.jjStopAtPos(0, 70);
            }
            case ')': {
                return this.jjStopAtPos(0, 71);
            }
            case '*': {
                this.jjmatchedKind = 96;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x80000000000L);
            }
            case '+': {
                this.jjmatchedKind = 94;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x20010000000L);
            }
            case ',': {
                return this.jjStopAtPos(0, 77);
            }
            case '-': {
                this.jjmatchedKind = 95;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x40020000000L);
            }
            case '.': {
                return this.jjStartNfaWithStates_0(0, 78, 4);
            }
            case '/': {
                this.jjmatchedKind = 97;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x100000000000L);
            }
            case ':': {
                return this.jjStopAtPos(0, 85);
            }
            case ';': {
                return this.jjStopAtPos(0, 76);
            }
            case '<': {
                this.jjmatchedKind = 81;
                return this.jjMoveStringLiteralDfa1_0(0L, 563224839716864L);
            }
            case '=': {
                this.jjmatchedKind = 79;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x400000L);
            }
            case '>': {
                this.jjmatchedKind = 80;
                return this.jjMoveStringLiteralDfa1_0(0L, 3379349004746752L);
            }
            case '?': {
                return this.jjStopAtPos(0, 84);
            }
            case '[': {
                return this.jjStopAtPos(0, 74);
            }
            case ']': {
                return this.jjStopAtPos(0, 75);
            }
            case '^': {
                this.jjmatchedKind = 100;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x800000000000L);
            }
            case 'a': {
                return this.jjMoveStringLiteralDfa1_0(512L, 0L);
            }
            case 'b': {
                return this.jjMoveStringLiteralDfa1_0(7168L, 0L);
            }
            case 'c': {
                return this.jjMoveStringLiteralDfa1_0(516096L, 0L);
            }
            case 'd': {
                return this.jjMoveStringLiteralDfa1_0(0x380000L, 0L);
            }
            case 'e': {
                return this.jjMoveStringLiteralDfa1_0(0xC00000L, 0L);
            }
            case 'f': {
                return this.jjMoveStringLiteralDfa1_0(0x1F000000L, 0L);
            }
            case 'g': {
                return this.jjMoveStringLiteralDfa1_0(0x20000000L, 0L);
            }
            case 'i': {
                return this.jjMoveStringLiteralDfa1_0(0xFC0000000L, 0L);
            }
            case 'l': {
                return this.jjMoveStringLiteralDfa1_0(0x1000000000L, 0L);
            }
            case 'n': {
                return this.jjMoveStringLiteralDfa1_0(0xE000000000L, 0L);
            }
            case 'p': {
                return this.jjMoveStringLiteralDfa1_0(0xF0000000000L, 0L);
            }
            case 'r': {
                return this.jjMoveStringLiteralDfa1_0(0x100000000000L, 0L);
            }
            case 's': {
                return this.jjMoveStringLiteralDfa1_0(0x3E00000000000L, 0L);
            }
            case 't': {
                return this.jjMoveStringLiteralDfa1_0(0xFC000000000000L, 0L);
            }
            case 'v': {
                return this.jjMoveStringLiteralDfa1_0(0x300000000000000L, 0L);
            }
            case 'w': {
                return this.jjMoveStringLiteralDfa1_0(0x400000000000000L, 0L);
            }
            case '{': {
                return this.jjStopAtPos(0, 72);
            }
            case '|': {
                this.jjmatchedKind = 99;
                return this.jjMoveStringLiteralDfa1_0(0L, 0x400004000000L);
            }
            case '}': {
                return this.jjStopAtPos(0, 73);
            }
            case '~': {
                return this.jjStopAtPos(0, 83);
            }
        }
        return this.jjMoveNfa_0(0, 0);
    }

    private final int jjMoveStringLiteralDfa1_0(long l, long l2) {
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(0, l, l2);
            return 1;
        }
        switch (this.curChar) {
            case '&': {
                if ((l2 & 0x8000000L) == 0L) break;
                return this.jjStopAtPos(1, 91);
            }
            case '+': {
                if ((l2 & 0x10000000L) == 0L) break;
                return this.jjStopAtPos(1, 92);
            }
            case '-': {
                if ((l2 & 0x20000000L) == 0L) break;
                return this.jjStopAtPos(1, 93);
            }
            case '<': {
                if ((l2 & 0x4000000000L) != 0L) {
                    this.jjmatchedKind = 102;
                    this.jjmatchedPos = 1;
                }
                return this.jjMoveStringLiteralDfa2_0(l, 0L, l2, 0x2000000000000L);
            }
            case '=': {
                if ((l2 & 0x400000L) != 0L) {
                    return this.jjStopAtPos(1, 86);
                }
                if ((l2 & 0x800000L) != 0L) {
                    return this.jjStopAtPos(1, 87);
                }
                if ((l2 & 0x1000000L) != 0L) {
                    return this.jjStopAtPos(1, 88);
                }
                if ((l2 & 0x2000000L) != 0L) {
                    return this.jjStopAtPos(1, 89);
                }
                if ((l2 & 0x20000000000L) != 0L) {
                    return this.jjStopAtPos(1, 105);
                }
                if ((l2 & 0x40000000000L) != 0L) {
                    return this.jjStopAtPos(1, 106);
                }
                if ((l2 & 0x80000000000L) != 0L) {
                    return this.jjStopAtPos(1, 107);
                }
                if ((l2 & 0x100000000000L) != 0L) {
                    return this.jjStopAtPos(1, 108);
                }
                if ((l2 & 0x200000000000L) != 0L) {
                    return this.jjStopAtPos(1, 109);
                }
                if ((l2 & 0x400000000000L) != 0L) {
                    return this.jjStopAtPos(1, 110);
                }
                if ((l2 & 0x800000000000L) != 0L) {
                    return this.jjStopAtPos(1, 111);
                }
                if ((l2 & 0x1000000000000L) == 0L) break;
                return this.jjStopAtPos(1, 112);
            }
            case '>': {
                if ((l2 & 0x8000000000L) != 0L) {
                    this.jjmatchedKind = 103;
                    this.jjmatchedPos = 1;
                }
                return this.jjMoveStringLiteralDfa2_0(l, 0L, l2, 0xC010000000000L);
            }
            case 'a': {
                return this.jjMoveStringLiteralDfa2_0(l, 1236967383040L, l2, 0L);
            }
            case 'b': {
                return this.jjMoveStringLiteralDfa2_0(l, 512L, l2, 0L);
            }
            case 'e': {
                return this.jjMoveStringLiteralDfa2_0(l, 17867064475648L, l2, 0L);
            }
            case 'f': {
                if ((l & 0x40000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(1, 30, 28);
            }
            case 'h': {
                return this.jjMoveStringLiteralDfa2_0(l, 296146859871731712L, l2, 0L);
            }
            case 'i': {
                return this.jjMoveStringLiteralDfa2_0(l, 0x6000000L, l2, 0L);
            }
            case 'l': {
                return this.jjMoveStringLiteralDfa2_0(l, 138477568L, l2, 0L);
            }
            case 'm': {
                return this.jjMoveStringLiteralDfa2_0(l, 0x180000000L, l2, 0L);
            }
            case 'n': {
                return this.jjMoveStringLiteralDfa2_0(l, 0xE00000000L, l2, 0L);
            }
            case 'o': {
                if ((l & 0x100000L) != 0L) {
                    this.jjmatchedKind = 20;
                    this.jjmatchedPos = 1;
                }
                return this.jjMoveStringLiteralDfa2_0(l, 216172851641058304L, l2, 0L);
            }
            case 'r': {
                return this.jjMoveStringLiteralDfa2_0(l, 63056991852955648L, l2, 0L);
            }
            case 't': {
                return this.jjMoveStringLiteralDfa2_0(l, 0x400000000000L, l2, 0L);
            }
            case 'u': {
                return this.jjMoveStringLiteralDfa2_0(l, 0x888000000000L, l2, 0L);
            }
            case 'w': {
                return this.jjMoveStringLiteralDfa2_0(l, 0x1000000000000L, l2, 0L);
            }
            case 'x': {
                return this.jjMoveStringLiteralDfa2_0(l, 0x800000L, l2, 0L);
            }
            case 'y': {
                return this.jjMoveStringLiteralDfa2_0(l, 0x2000000001000L, l2, 0L);
            }
            case '|': {
                if ((l2 & 0x4000000L) == 0L) break;
                return this.jjStopAtPos(1, 90);
            }
        }
        return this.jjStartNfa_0(0, l, l2);
    }

    private final int jjMoveStringLiteralDfa2_0(long l, long l2, long l3, long l4) {
        if (((l2 &= l) | (l4 &= l3)) == 0L) {
            return this.jjStartNfa_0(0, l, l3);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(1, l2, l4);
            return 2;
        }
        switch (this.curChar) {
            case '=': {
                if ((l4 & 0x2000000000000L) != 0L) {
                    return this.jjStopAtPos(2, 113);
                }
                if ((l4 & 0x4000000000000L) == 0L) break;
                return this.jjStopAtPos(2, 114);
            }
            case '>': {
                if ((l4 & 0x10000000000L) != 0L) {
                    this.jjmatchedKind = 104;
                    this.jjmatchedPos = 2;
                }
                return this.jjMoveStringLiteralDfa3_0(l2, 0L, l4, 0x8000000000000L);
            }
            case 'a': {
                return this.jjMoveStringLiteralDfa3_0(l2, 9077567999016960L, l4, 0L);
            }
            case 'b': {
                return this.jjMoveStringLiteralDfa3_0(l2, 0x80000000000L, l4, 0L);
            }
            case 'c': {
                return this.jjMoveStringLiteralDfa3_0(l2, 0x10000000000L, l4, 0L);
            }
            case 'e': {
                return this.jjMoveStringLiteralDfa3_0(l2, 2048L, l4, 0L);
            }
            case 'f': {
                return this.jjMoveStringLiteralDfa3_0(l2, 524288L, l4, 0L);
            }
            case 'i': {
                return this.jjMoveStringLiteralDfa3_0(l2, 0x505020000000000L, l4, 0L);
            }
            case 'l': {
                return this.jjMoveStringLiteralDfa3_0(l2, 144115737848446976L, l4, 0L);
            }
            case 'n': {
                return this.jjMoveStringLiteralDfa3_0(l2, 563018773954560L, l4, 0L);
            }
            case 'o': {
                return this.jjMoveStringLiteralDfa3_0(l2, 39582552818688L, l4, 0L);
            }
            case 'p': {
                return this.jjMoveStringLiteralDfa3_0(l2, 0x800180000000L, l4, 0L);
            }
            case 'r': {
                if ((l2 & 0x10000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(2, 28, 28);
                }
                return this.jjMoveStringLiteralDfa3_0(l2, 0x18000000000000L, l4, 0L);
            }
            case 's': {
                return this.jjMoveStringLiteralDfa3_0(l2, 0x200402200L, l4, 0L);
            }
            case 't': {
                if ((l2 & 0x400000000L) != 0L) {
                    this.jjmatchedKind = 34;
                    this.jjmatchedPos = 2;
                }
                return this.jjMoveStringLiteralDfa3_0(l2, 17764530016256L, l4, 0L);
            }
            case 'u': {
                return this.jjMoveStringLiteralDfa3_0(l2, 0x40000000200000L, l4, 0L);
            }
            case 'w': {
                if ((l2 & 0x4000000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(2, 38, 28);
            }
            case 'y': {
                if ((l2 & 0x80000000000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(2, 55, 28);
            }
        }
        return this.jjStartNfa_0(1, l2, l4);
    }

    private final int jjMoveStringLiteralDfa3_0(long l, long l2, long l3, long l4) {
        if (((l2 &= l) | (l4 &= l3)) == 0L) {
            return this.jjStartNfa_0(1, l, l3);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(2, l2, l4);
            return 3;
        }
        switch (this.curChar) {
            case '=': {
                if ((l4 & 0x8000000000000L) == 0L) break;
                return this.jjStopAtPos(3, 115);
            }
            case 'a': {
                return this.jjMoveStringLiteralDfa4_0(l2, 144115188311263232L, l4, 0L);
            }
            case 'b': {
                return this.jjMoveStringLiteralDfa4_0(l2, 0x200000L, l4, 0L);
            }
            case 'c': {
                return this.jjMoveStringLiteralDfa4_0(l2, 0x2000000004000L, l4, 0L);
            }
            case 'd': {
                if ((l2 & 0x100000000000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(3, 56, 28);
            }
            case 'e': {
                if ((l2 & 0x1000L) != 0L) {
                    return this.jjStartNfaWithStates_0(3, 12, 28);
                }
                if ((l2 & 0x2000L) != 0L) {
                    return this.jjStartNfaWithStates_0(3, 13, 28);
                }
                if ((l2 & 0x400000L) != 0L) {
                    return this.jjStartNfaWithStates_0(3, 22, 28);
                }
                if ((l2 & 0x40000000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(3, 54, 28);
                }
                return this.jjMoveStringLiteralDfa4_0(l2, 0x800800800000L, l4, 0L);
            }
            case 'g': {
                if ((l2 & 0x1000000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(3, 36, 28);
            }
            case 'i': {
                return this.jjMoveStringLiteralDfa4_0(l2, 0x2000000000L, l4, 0L);
            }
            case 'k': {
                return this.jjMoveStringLiteralDfa4_0(l2, 0x10000000000L, l4, 0L);
            }
            case 'l': {
                if ((l2 & 0x8000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(3, 39, 28);
                }
                return this.jjMoveStringLiteralDfa4_0(l2, 0x400080080000400L, l4, 0L);
            }
            case 'n': {
                return this.jjMoveStringLiteralDfa4_0(l2, 0x20000000000000L, l4, 0L);
            }
            case 'o': {
                if ((l2 & 0x20000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(3, 29, 28);
                }
                return this.jjMoveStringLiteralDfa4_0(l2, 0x18000100000000L, l4, 0L);
            }
            case 'r': {
                if ((l2 & 0x8000L) != 0L) {
                    return this.jjStartNfaWithStates_0(3, 15, 28);
                }
                return this.jjMoveStringLiteralDfa4_0(l2, 0x200000000000L, l4, 0L);
            }
            case 's': {
                if ((l2 & 0x4000000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(3, 50, 28);
                }
                return this.jjMoveStringLiteralDfa4_0(l2, 0x1030000L, l4, 0L);
            }
            case 't': {
                return this.jjMoveStringLiteralDfa4_0(l2, 356250357596672L, l4, 0L);
            }
            case 'u': {
                return this.jjMoveStringLiteralDfa4_0(l2, 0x100000000000L, l4, 0L);
            }
            case 'v': {
                return this.jjMoveStringLiteralDfa4_0(l2, 0x20000000000L, l4, 0L);
            }
        }
        return this.jjStartNfa_0(2, l2, l4);
    }

    private final int jjMoveStringLiteralDfa4_0(long l, long l2, long l3, long l4) {
        if (((l2 &= l) | (l4 &= l3)) == 0L) {
            return this.jjStartNfa_0(2, l, l3);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(3, l2, 0L);
            return 4;
        }
        switch (this.curChar) {
            case 'a': {
                return this.jjMoveStringLiteralDfa5_0(l2, 0x30200000000L);
            }
            case 'c': {
                return this.jjMoveStringLiteralDfa5_0(l2, 0x1000000000000L);
            }
            case 'e': {
                if ((l2 & 0x1000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(4, 24, 28);
                }
                if ((l2 & 0x400000000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(4, 58, 28);
                }
                return this.jjMoveStringLiteralDfa5_0(l2, 0x40080000400L);
            }
            case 'h': {
                if ((l2 & 0x4000L) != 0L) {
                    return this.jjStartNfaWithStates_0(4, 14, 28);
                }
                return this.jjMoveStringLiteralDfa5_0(l2, 0x2000000000000L);
            }
            case 'i': {
                return this.jjMoveStringLiteralDfa5_0(l2, 0x480000040000L);
            }
            case 'k': {
                if ((l2 & 0x800L) == 0L) break;
                return this.jjStartNfaWithStates_0(4, 11, 28);
            }
            case 'l': {
                if ((l2 & 0x2000000L) != 0L) {
                    this.jjmatchedKind = 25;
                    this.jjmatchedPos = 4;
                }
                return this.jjMoveStringLiteralDfa5_0(l2, 0x4200000L);
            }
            case 'n': {
                return this.jjMoveStringLiteralDfa5_0(l2, 0x800000L);
            }
            case 'r': {
                if ((l2 & 0x800000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(4, 47, 28);
                }
                return this.jjMoveStringLiteralDfa5_0(l2, 17630840750592L);
            }
            case 's': {
                if ((l2 & 0x10000L) != 0L) {
                    return this.jjStartNfaWithStates_0(4, 16, 28);
                }
                return this.jjMoveStringLiteralDfa5_0(l2, 0x20000000000000L);
            }
            case 't': {
                if ((l2 & 0x20000L) != 0L) {
                    return this.jjStartNfaWithStates_0(4, 17, 28);
                }
                if ((l2 & 0x8000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(4, 27, 28);
                }
                if ((l2 & 0x200000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(4, 45, 28);
                }
                return this.jjMoveStringLiteralDfa5_0(l2, 0x200000000000000L);
            }
            case 'u': {
                return this.jjMoveStringLiteralDfa5_0(l2, 524288L);
            }
            case 'v': {
                return this.jjMoveStringLiteralDfa5_0(l2, 0x2000000000L);
            }
            case 'w': {
                if ((l2 & 0x8000000000000L) != 0L) {
                    this.jjmatchedKind = 51;
                    this.jjmatchedPos = 4;
                }
                return this.jjMoveStringLiteralDfa5_0(l2, 0x10000000000000L);
            }
        }
        return this.jjStartNfa_0(3, l2, 0L);
    }

    private final int jjMoveStringLiteralDfa5_0(long l, long l2) {
        if ((l2 &= l) == 0L) {
            return this.jjStartNfa_0(3, l, 0L);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(4, l2, 0L);
            return 5;
        }
        switch (this.curChar) {
            case 'a': {
                return this.jjMoveStringLiteralDfa6_0(l2, 1536L);
            }
            case 'c': {
                if ((l2 & 0x80000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(5, 43, 28);
                }
                if ((l2 & 0x400000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(5, 46, 28);
                }
                return this.jjMoveStringLiteralDfa6_0(l2, 0x40000000000L);
            }
            case 'd': {
                return this.jjMoveStringLiteralDfa6_0(l2, 0x800000L);
            }
            case 'e': {
                if ((l2 & 0x200000L) != 0L) {
                    return this.jjStartNfaWithStates_0(5, 21, 28);
                }
                if ((l2 & 0x2000000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(5, 37, 28);
            }
            case 'f': {
                return this.jjMoveStringLiteralDfa6_0(l2, 0x800000000L);
            }
            case 'g': {
                return this.jjMoveStringLiteralDfa6_0(l2, 0x10000000000L);
            }
            case 'h': {
                if ((l2 & 0x1000000000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(5, 48, 28);
            }
            case 'i': {
                return this.jjMoveStringLiteralDfa6_0(l2, 0x220000000000000L);
            }
            case 'l': {
                return this.jjMoveStringLiteralDfa6_0(l2, 0x4080000L);
            }
            case 'm': {
                return this.jjMoveStringLiteralDfa6_0(l2, 0x80000000L);
            }
            case 'n': {
                if ((l2 & 0x100000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(5, 44, 28);
                }
                return this.jjMoveStringLiteralDfa6_0(l2, 0x200040000L);
            }
            case 'r': {
                return this.jjMoveStringLiteralDfa6_0(l2, 0x2000000000000L);
            }
            case 's': {
                if ((l2 & 0x10000000000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(5, 52, 28);
            }
            case 't': {
                if ((l2 & 0x100000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(5, 32, 28);
                }
                return this.jjMoveStringLiteralDfa6_0(l2, 0x20000000000L);
            }
        }
        return this.jjStartNfa_0(4, l2, 0L);
    }

    private final int jjMoveStringLiteralDfa6_0(long l, long l2) {
        if ((l2 &= l) == 0L) {
            return this.jjStartNfa_0(4, l, 0L);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(5, l2, 0L);
            return 6;
        }
        switch (this.curChar) {
            case 'a': {
                return this.jjMoveStringLiteralDfa7_0(l2, 0x800000000L);
            }
            case 'c': {
                return this.jjMoveStringLiteralDfa7_0(l2, 0x200000200L);
            }
            case 'e': {
                if ((l2 & 0x10000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(6, 40, 28);
                }
                if ((l2 & 0x20000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(6, 41, 28);
                }
                return this.jjMoveStringLiteralDfa7_0(l2, 0x20000080000000L);
            }
            case 'l': {
                return this.jjMoveStringLiteralDfa7_0(l2, 0x200000000000000L);
            }
            case 'n': {
                if ((l2 & 0x400L) == 0L) break;
                return this.jjStartNfaWithStates_0(6, 10, 28);
            }
            case 'o': {
                return this.jjMoveStringLiteralDfa7_0(l2, 0x2000000000000L);
            }
            case 's': {
                if ((l2 & 0x800000L) == 0L) break;
                return this.jjStartNfaWithStates_0(6, 23, 28);
            }
            case 't': {
                if ((l2 & 0x80000L) != 0L) {
                    return this.jjStartNfaWithStates_0(6, 19, 28);
                }
                return this.jjMoveStringLiteralDfa7_0(l2, 0x40000000000L);
            }
            case 'u': {
                return this.jjMoveStringLiteralDfa7_0(l2, 262144L);
            }
            case 'y': {
                if ((l2 & 0x4000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(6, 26, 28);
            }
        }
        return this.jjStartNfa_0(5, l2, 0L);
    }

    private final int jjMoveStringLiteralDfa7_0(long l, long l2) {
        if ((l2 &= l) == 0L) {
            return this.jjStartNfa_0(5, l, 0L);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(6, l2, 0L);
            return 7;
        }
        switch (this.curChar) {
            case 'c': {
                return this.jjMoveStringLiteralDfa8_0(l2, 0x800000000L);
            }
            case 'e': {
                if ((l2 & 0x40000L) != 0L) {
                    return this.jjStartNfaWithStates_0(7, 18, 28);
                }
                if ((l2 & 0x200000000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(7, 57, 28);
                }
                return this.jjMoveStringLiteralDfa8_0(l2, 0x40200000000L);
            }
            case 'n': {
                return this.jjMoveStringLiteralDfa8_0(l2, 0x22000080000000L);
            }
            case 't': {
                if ((l2 & 0x200L) == 0L) break;
                return this.jjStartNfaWithStates_0(7, 9, 28);
            }
        }
        return this.jjStartNfa_0(6, l2, 0L);
    }

    private final int jjMoveStringLiteralDfa8_0(long l, long l2) {
        if ((l2 &= l) == 0L) {
            return this.jjStartNfa_0(6, l, 0L);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(7, l2, 0L);
            return 8;
        }
        switch (this.curChar) {
            case 'd': {
                if ((l2 & 0x40000000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(8, 42, 28);
            }
            case 'e': {
                if ((l2 & 0x800000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(8, 35, 28);
            }
            case 'i': {
                return this.jjMoveStringLiteralDfa9_0(l2, 0x2000000000000L);
            }
            case 'o': {
                return this.jjMoveStringLiteralDfa9_0(l2, 0x200000000L);
            }
            case 't': {
                if ((l2 & 0x20000000000000L) != 0L) {
                    return this.jjStartNfaWithStates_0(8, 53, 28);
                }
                return this.jjMoveStringLiteralDfa9_0(l2, 0x80000000L);
            }
        }
        return this.jjStartNfa_0(7, l2, 0L);
    }

    private final int jjMoveStringLiteralDfa9_0(long l, long l2) {
        if ((l2 &= l) == 0L) {
            return this.jjStartNfa_0(7, l, 0L);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(8, l2, 0L);
            return 9;
        }
        switch (this.curChar) {
            case 'f': {
                if ((l2 & 0x200000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(9, 33, 28);
            }
            case 's': {
                if ((l2 & 0x80000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(9, 31, 28);
            }
            case 'z': {
                return this.jjMoveStringLiteralDfa10_0(l2, 0x2000000000000L);
            }
        }
        return this.jjStartNfa_0(8, l2, 0L);
    }

    private final int jjMoveStringLiteralDfa10_0(long l, long l2) {
        if ((l2 &= l) == 0L) {
            return this.jjStartNfa_0(8, l, 0L);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(9, l2, 0L);
            return 10;
        }
        switch (this.curChar) {
            case 'e': {
                return this.jjMoveStringLiteralDfa11_0(l2, 0x2000000000000L);
            }
        }
        return this.jjStartNfa_0(9, l2, 0L);
    }

    private final int jjMoveStringLiteralDfa11_0(long l, long l2) {
        if ((l2 &= l) == 0L) {
            return this.jjStartNfa_0(9, l, 0L);
        }
        try {
            this.curChar = this.input_stream.readChar();
        } catch (IOException iOException) {
            this.jjStopStringLiteralDfa_0(10, l2, 0L);
            return 11;
        }
        switch (this.curChar) {
            case 'd': {
                if ((l2 & 0x2000000000000L) == 0L) break;
                return this.jjStartNfaWithStates_0(11, 49, 28);
            }
        }
        return this.jjStartNfa_0(10, l2, 0L);
    }

    private final void jjCheckNAdd(int n) {
        if (this.jjrounds[n] != this.jjround) {
            this.jjstateSet[this.jjnewStateCnt++] = n;
            this.jjrounds[n] = this.jjround;
        }
    }

    private final void jjAddStates(int n, int n2) {
        do {
            this.jjstateSet[this.jjnewStateCnt++] = jjnextStates[n];
        } while (n++ != n2);
    }

    private final void jjCheckNAddTwoStates(int n, int n2) {
        this.jjCheckNAdd(n);
        this.jjCheckNAdd(n2);
    }

    private final void jjCheckNAddStates(int n, int n2) {
        do {
            this.jjCheckNAdd(jjnextStates[n]);
        } while (n++ != n2);
    }

    private final void jjCheckNAddStates(int n) {
        this.jjCheckNAdd(jjnextStates[n]);
        this.jjCheckNAdd(jjnextStates[n + 1]);
    }

    private final int jjMoveNfa_0(int n, int n2) {
        int n3 = 0;
        this.jjnewStateCnt = 67;
        int n4 = 1;
        this.jjstateSet[0] = n;
        int n5 = Integer.MAX_VALUE;
        while (true) {
            if (++this.jjround == Integer.MAX_VALUE) {
                this.ReInitRounds();
            }
            if (this.curChar < '@') {
                long l = 1L << this.curChar;
                block95: do {
                    switch (this.jjstateSet[--n4]) {
                        case 0: {
                            if ((0x3FF000000000000L & l) != 0L) {
                                this.jjCheckNAddStates(0, 6);
                            } else if (this.curChar == '/') {
                                this.jjAddStates(7, 9);
                            } else if (this.curChar == '$') {
                                if (n5 > 67) {
                                    n5 = 67;
                                }
                                this.jjCheckNAdd(28);
                            } else if (this.curChar == '\"') {
                                this.jjCheckNAddStates(10, 12);
                            } else if (this.curChar == '\'') {
                                this.jjAddStates(13, 14);
                            } else if (this.curChar == '.') {
                                this.jjCheckNAdd(4);
                            }
                            if ((0x3FE000000000000L & l) != 0L) {
                                if (n5 > 59) {
                                    n5 = 59;
                                }
                                this.jjCheckNAddTwoStates(1, 2);
                                break;
                            }
                            if (this.curChar != '0') break;
                            if (n5 > 59) {
                                n5 = 59;
                            }
                            this.jjCheckNAddStates(15, 17);
                            break;
                        }
                        case 49: {
                            if (this.curChar == '*') {
                                this.jjCheckNAddTwoStates(62, 63);
                            } else if (this.curChar == '/') {
                                this.jjCheckNAddStates(18, 20);
                            }
                            if (this.curChar != '*') break;
                            this.jjstateSet[this.jjnewStateCnt++] = 54;
                            break;
                        }
                        case 1: {
                            if ((0x3FF000000000000L & l) == 0L) continue block95;
                            if (n5 > 59) {
                                n5 = 59;
                            }
                            this.jjCheckNAddTwoStates(1, 2);
                            break;
                        }
                        case 3: {
                            if (this.curChar != '.') break;
                            this.jjCheckNAdd(4);
                            break;
                        }
                        case 4: {
                            if ((0x3FF000000000000L & l) == 0L) continue block95;
                            if (n5 > 63) {
                                n5 = 63;
                            }
                            this.jjCheckNAddStates(21, 23);
                            break;
                        }
                        case 6: {
                            if ((0x280000000000L & l) == 0L) break;
                            this.jjCheckNAdd(7);
                            break;
                        }
                        case 7: {
                            if ((0x3FF000000000000L & l) == 0L) continue block95;
                            if (n5 > 63) {
                                n5 = 63;
                            }
                            this.jjCheckNAddTwoStates(7, 8);
                            break;
                        }
                        case 9: {
                            if (this.curChar != '\'') break;
                            this.jjAddStates(13, 14);
                            break;
                        }
                        case 10: {
                            if ((0xFFFFFF7FFFFFDBFFL & l) == 0L) break;
                            this.jjCheckNAdd(11);
                            break;
                        }
                        case 11: {
                            if (this.curChar != '\'' || n5 <= 65) continue block95;
                            n5 = 65;
                            break;
                        }
                        case 13: {
                            if ((0x8400000000L & l) == 0L) break;
                            this.jjCheckNAdd(11);
                            break;
                        }
                        case 14: {
                            if ((0xFF000000000000L & l) == 0L) break;
                            this.jjCheckNAddTwoStates(15, 11);
                            break;
                        }
                        case 15: {
                            if ((0xFF000000000000L & l) == 0L) break;
                            this.jjCheckNAdd(11);
                            break;
                        }
                        case 16: {
                            if ((0xF000000000000L & l) == 0L) break;
                            this.jjstateSet[this.jjnewStateCnt++] = 17;
                            break;
                        }
                        case 17: {
                            if ((0xFF000000000000L & l) == 0L) break;
                            this.jjCheckNAdd(15);
                            break;
                        }
                        case 18: {
                            if (this.curChar != '\"') break;
                            this.jjCheckNAddStates(10, 12);
                            break;
                        }
                        case 19: {
                            if ((0xFFFFFFFBFFFFDBFFL & l) == 0L) break;
                            this.jjCheckNAddStates(10, 12);
                            break;
                        }
                        case 21: {
                            if ((0x8400000000L & l) == 0L) break;
                            this.jjCheckNAddStates(10, 12);
                            break;
                        }
                        case 22: {
                            if (this.curChar != '\"' || n5 <= 66) continue block95;
                            n5 = 66;
                            break;
                        }
                        case 23: {
                            if ((0xFF000000000000L & l) == 0L) break;
                            this.jjCheckNAddStates(24, 27);
                            break;
                        }
                        case 24: {
                            if ((0xFF000000000000L & l) == 0L) break;
                            this.jjCheckNAddStates(10, 12);
                            break;
                        }
                        case 25: {
                            if ((0xF000000000000L & l) == 0L) break;
                            this.jjstateSet[this.jjnewStateCnt++] = 26;
                            break;
                        }
                        case 26: {
                            if ((0xFF000000000000L & l) == 0L) break;
                            this.jjCheckNAdd(24);
                            break;
                        }
                        case 27: {
                            if (this.curChar != '$') continue block95;
                            if (n5 > 67) {
                                n5 = 67;
                            }
                            this.jjCheckNAdd(28);
                            break;
                        }
                        case 28: {
                            if ((0x3FF001000000000L & l) == 0L) continue block95;
                            if (n5 > 67) {
                                n5 = 67;
                            }
                            this.jjCheckNAdd(28);
                            break;
                        }
                        case 29: {
                            if ((0x3FF000000000000L & l) == 0L) break;
                            this.jjCheckNAddStates(0, 6);
                            break;
                        }
                        case 30: {
                            if ((0x3FF000000000000L & l) == 0L) break;
                            this.jjCheckNAddTwoStates(30, 31);
                            break;
                        }
                        case 31: {
                            if (this.curChar != '.') continue block95;
                            if (n5 > 63) {
                                n5 = 63;
                            }
                            this.jjCheckNAddStates(28, 30);
                            break;
                        }
                        case 32: {
                            if ((0x3FF000000000000L & l) == 0L) continue block95;
                            if (n5 > 63) {
                                n5 = 63;
                            }
                            this.jjCheckNAddStates(28, 30);
                            break;
                        }
                        case 34: {
                            if ((0x280000000000L & l) == 0L) break;
                            this.jjCheckNAdd(35);
                            break;
                        }
                        case 35: {
                            if ((0x3FF000000000000L & l) == 0L) continue block95;
                            if (n5 > 63) {
                                n5 = 63;
                            }
                            this.jjCheckNAddTwoStates(35, 8);
                            break;
                        }
                        case 36: {
                            if ((0x3FF000000000000L & l) == 0L) break;
                            this.jjCheckNAddTwoStates(36, 37);
                            break;
                        }
                        case 38: {
                            if ((0x280000000000L & l) == 0L) break;
                            this.jjCheckNAdd(39);
                            break;
                        }
                        case 39: {
                            if ((0x3FF000000000000L & l) == 0L) continue block95;
                            if (n5 > 63) {
                                n5 = 63;
                            }
                            this.jjCheckNAddTwoStates(39, 8);
                            break;
                        }
                        case 40: {
                            if ((0x3FF000000000000L & l) == 0L) break;
                            this.jjCheckNAddStates(31, 33);
                            break;
                        }
                        case 42: {
                            if ((0x280000000000L & l) == 0L) break;
                            this.jjCheckNAdd(43);
                            break;
                        }
                        case 43: {
                            if ((0x3FF000000000000L & l) == 0L) break;
                            this.jjCheckNAddTwoStates(43, 8);
                            break;
                        }
                        case 44: {
                            if (this.curChar != '0') continue block95;
                            if (n5 > 59) {
                                n5 = 59;
                            }
                            this.jjCheckNAddStates(15, 17);
                            break;
                        }
                        case 46: {
                            if ((0x3FF000000000000L & l) == 0L) continue block95;
                            if (n5 > 59) {
                                n5 = 59;
                            }
                            this.jjCheckNAddTwoStates(46, 2);
                            break;
                        }
                        case 47: {
                            if ((0xFF000000000000L & l) == 0L) continue block95;
                            if (n5 > 59) {
                                n5 = 59;
                            }
                            this.jjCheckNAddTwoStates(47, 2);
                            break;
                        }
                        case 48: {
                            if (this.curChar != '/') break;
                            this.jjAddStates(7, 9);
                            break;
                        }
                        case 50: {
                            if ((0xFFFFFFFFFFFFDBFFL & l) == 0L) break;
                            this.jjCheckNAddStates(18, 20);
                            break;
                        }
                        case 51: {
                            if ((0x2400L & l) == 0L || n5 <= 6) continue block95;
                            n5 = 6;
                            break;
                        }
                        case 52: {
                            if (this.curChar != '\n' || n5 <= 6) continue block95;
                            n5 = 6;
                            break;
                        }
                        case 53: {
                            if (this.curChar != '\r') break;
                            this.jjstateSet[this.jjnewStateCnt++] = 52;
                            break;
                        }
                        case 54: {
                            if (this.curChar != '*') break;
                            this.jjCheckNAddTwoStates(55, 56);
                            break;
                        }
                        case 55: {
                            if ((0xFFFFFBFFFFFFFFFFL & l) == 0L) break;
                            this.jjCheckNAddTwoStates(55, 56);
                            break;
                        }
                        case 56: {
                            if (this.curChar != '*') break;
                            this.jjCheckNAddStates(34, 36);
                            break;
                        }
                        case 57: {
                            if ((0xFFFF7BFFFFFFFFFFL & l) == 0L) break;
                            this.jjCheckNAddTwoStates(58, 56);
                            break;
                        }
                        case 58: {
                            if ((0xFFFFFBFFFFFFFFFFL & l) == 0L) break;
                            this.jjCheckNAddTwoStates(58, 56);
                            break;
                        }
                        case 59: {
                            if (this.curChar != '/' || n5 <= 7) continue block95;
                            n5 = 7;
                            break;
                        }
                        case 60: {
                            if (this.curChar != '*') break;
                            this.jjstateSet[this.jjnewStateCnt++] = 54;
                            break;
                        }
                        case 61: {
                            if (this.curChar != '*') break;
                            this.jjCheckNAddTwoStates(62, 63);
                            break;
                        }
                        case 62: {
                            if ((0xFFFFFBFFFFFFFFFFL & l) == 0L) break;
                            this.jjCheckNAddTwoStates(62, 63);
                            break;
                        }
                        case 63: {
                            if (this.curChar != '*') break;
                            this.jjCheckNAddStates(37, 39);
                            break;
                        }
                        case 64: {
                            if ((0xFFFF7BFFFFFFFFFFL & l) == 0L) break;
                            this.jjCheckNAddTwoStates(65, 63);
                            break;
                        }
                        case 65: {
                            if ((0xFFFFFBFFFFFFFFFFL & l) == 0L) break;
                            this.jjCheckNAddTwoStates(65, 63);
                            break;
                        }
                        case 66: {
                            if (this.curChar != '/' || n5 <= 8) continue block95;
                            n5 = 8;
                            break;
                        }
                    }
                } while (n4 != n3);
            } else if (this.curChar < '\u0080') {
                long l = 1L << (this.curChar & 0x3F);
                block96: do {
                    switch (this.jjstateSet[--n4]) {
                        case 0: 
                        case 28: {
                            if ((0x7FFFFFE87FFFFFEL & l) == 0L) continue block96;
                            if (n5 > 67) {
                                n5 = 67;
                            }
                            this.jjCheckNAdd(28);
                            break;
                        }
                        case 2: {
                            if ((0x100000001000L & l) == 0L || n5 <= 59) continue block96;
                            n5 = 59;
                            break;
                        }
                        case 5: {
                            if ((0x2000000020L & l) == 0L) break;
                            this.jjAddStates(40, 41);
                            break;
                        }
                        case 8: {
                            if ((0x5000000050L & l) == 0L || n5 <= 63) continue block96;
                            n5 = 63;
                            break;
                        }
                        case 10: {
                            if ((0xFFFFFFFFEFFFFFFFL & l) == 0L) break;
                            this.jjCheckNAdd(11);
                            break;
                        }
                        case 12: {
                            if (this.curChar != '\\') break;
                            this.jjAddStates(42, 44);
                            break;
                        }
                        case 13: {
                            if ((0x14404410000000L & l) == 0L) break;
                            this.jjCheckNAdd(11);
                            break;
                        }
                        case 19: {
                            if ((0xFFFFFFFFEFFFFFFFL & l) == 0L) break;
                            this.jjCheckNAddStates(10, 12);
                            break;
                        }
                        case 20: {
                            if (this.curChar != '\\') break;
                            this.jjAddStates(45, 47);
                            break;
                        }
                        case 21: {
                            if ((0x14404410000000L & l) == 0L) break;
                            this.jjCheckNAddStates(10, 12);
                            break;
                        }
                        case 33: {
                            if ((0x2000000020L & l) == 0L) break;
                            this.jjAddStates(48, 49);
                            break;
                        }
                        case 37: {
                            if ((0x2000000020L & l) == 0L) break;
                            this.jjAddStates(50, 51);
                            break;
                        }
                        case 41: {
                            if ((0x2000000020L & l) == 0L) break;
                            this.jjAddStates(52, 53);
                            break;
                        }
                        case 45: {
                            if ((0x100000001000000L & l) == 0L) break;
                            this.jjCheckNAdd(46);
                            break;
                        }
                        case 46: {
                            if ((0x7E0000007EL & l) == 0L) continue block96;
                            if (n5 > 59) {
                                n5 = 59;
                            }
                            this.jjCheckNAddTwoStates(46, 2);
                            break;
                        }
                        case 50: {
                            this.jjAddStates(18, 20);
                            break;
                        }
                        case 55: {
                            this.jjCheckNAddTwoStates(55, 56);
                            break;
                        }
                        case 57: 
                        case 58: {
                            this.jjCheckNAddTwoStates(58, 56);
                            break;
                        }
                        case 62: {
                            this.jjCheckNAddTwoStates(62, 63);
                            break;
                        }
                        case 64: 
                        case 65: {
                            this.jjCheckNAddTwoStates(65, 63);
                            break;
                        }
                    }
                } while (n4 != n3);
            } else {
                int n6 = this.curChar >> 8;
                int n7 = n6 >> 6;
                long l = 1L << (n6 & 0x3F);
                int n8 = (this.curChar & 0xFF) >> 6;
                long l2 = 1L << (this.curChar & 0x3F);
                block97: do {
                    switch (this.jjstateSet[--n4]) {
                        case 0: 
                        case 28: {
                            if (!ExpressionParserTokenManager.jjCanMove_1(n6, n7, n8, l, l2)) continue block97;
                            if (n5 > 67) {
                                n5 = 67;
                            }
                            this.jjCheckNAdd(28);
                            break;
                        }
                        case 10: {
                            if (!ExpressionParserTokenManager.jjCanMove_0(n6, n7, n8, l, l2)) break;
                            this.jjstateSet[this.jjnewStateCnt++] = 11;
                            break;
                        }
                        case 19: {
                            if (!ExpressionParserTokenManager.jjCanMove_0(n6, n7, n8, l, l2)) break;
                            this.jjAddStates(10, 12);
                            break;
                        }
                        case 50: {
                            if (!ExpressionParserTokenManager.jjCanMove_0(n6, n7, n8, l, l2)) break;
                            this.jjAddStates(18, 20);
                            break;
                        }
                        case 55: {
                            if (!ExpressionParserTokenManager.jjCanMove_0(n6, n7, n8, l, l2)) break;
                            this.jjCheckNAddTwoStates(55, 56);
                            break;
                        }
                        case 57: 
                        case 58: {
                            if (!ExpressionParserTokenManager.jjCanMove_0(n6, n7, n8, l, l2)) break;
                            this.jjCheckNAddTwoStates(58, 56);
                            break;
                        }
                        case 62: {
                            if (!ExpressionParserTokenManager.jjCanMove_0(n6, n7, n8, l, l2)) break;
                            this.jjCheckNAddTwoStates(62, 63);
                            break;
                        }
                        case 64: 
                        case 65: {
                            if (!ExpressionParserTokenManager.jjCanMove_0(n6, n7, n8, l, l2)) break;
                            this.jjCheckNAddTwoStates(65, 63);
                            break;
                        }
                    }
                } while (n4 != n3);
            }
            if (n5 != Integer.MAX_VALUE) {
                this.jjmatchedKind = n5;
                this.jjmatchedPos = n2;
                n5 = Integer.MAX_VALUE;
            }
            ++n2;
            n4 = this.jjnewStateCnt;
            this.jjnewStateCnt = n3;
            if (n4 == (n3 = 67 - this.jjnewStateCnt)) {
                return n2;
            }
            try {
                this.curChar = this.input_stream.readChar();
            } catch (IOException iOException) {
                return n2;
            }
        }
    }

    private static final boolean jjCanMove_0(int n, int n2, int n3, long l, long l2) {
        switch (n) {
            case 0: {
                return (jjbitVec2[n3] & l2) != 0L;
            }
        }
        return (jjbitVec0[n2] & l) != 0L;
    }

    private static final boolean jjCanMove_1(int n, int n2, int n3, long l, long l2) {
        switch (n) {
            case 0: {
                return (jjbitVec4[n3] & l2) != 0L;
            }
            case 48: {
                return (jjbitVec5[n3] & l2) != 0L;
            }
            case 49: {
                return (jjbitVec6[n3] & l2) != 0L;
            }
            case 51: {
                return (jjbitVec7[n3] & l2) != 0L;
            }
            case 61: {
                return (jjbitVec8[n3] & l2) != 0L;
            }
        }
        return (jjbitVec3[n2] & l) != 0L;
    }

    public ExpressionParserTokenManager(ASCII_UCodeESC_CharStream aSCII_UCodeESC_CharStream) {
        this.input_stream = aSCII_UCodeESC_CharStream;
    }

    public ExpressionParserTokenManager(ASCII_UCodeESC_CharStream aSCII_UCodeESC_CharStream, int n) {
        this(aSCII_UCodeESC_CharStream);
        this.SwitchTo(n);
    }

    public void ReInit(ASCII_UCodeESC_CharStream aSCII_UCodeESC_CharStream) {
        this.jjnewStateCnt = 0;
        this.jjmatchedPos = 0;
        this.curLexState = this.defaultLexState;
        this.input_stream = aSCII_UCodeESC_CharStream;
        this.ReInitRounds();
    }

    private final void ReInitRounds() {
        this.jjround = -2147483647;
        int n = 67;
        while (n-- > 0) {
            this.jjrounds[n] = Integer.MIN_VALUE;
        }
    }

    public void ReInit(ASCII_UCodeESC_CharStream aSCII_UCodeESC_CharStream, int n) {
        this.ReInit(aSCII_UCodeESC_CharStream);
        this.SwitchTo(n);
    }

    public void SwitchTo(int n) {
        if (n >= 1 || n < 0) {
            throw new TokenMgrError("Error: Ignoring invalid lexical state : " + n + ". State unchanged.", 2);
        }
        this.curLexState = n;
    }

    private final Token jjFillToken() {
        Token token = Token.newToken(this.jjmatchedKind);
        token.kind = this.jjmatchedKind;
        String string = jjstrLiteralImages[this.jjmatchedKind];
        token.image = string == null ? this.input_stream.GetImage() : string;
        token.beginLine = this.input_stream.getBeginLine();
        token.beginColumn = this.input_stream.getBeginColumn();
        token.endLine = this.input_stream.getEndLine();
        token.endColumn = this.input_stream.getEndColumn();
        return token;
    }

    public final Token getNextToken() {
        Token token = null;
        int n = 0;
        while (true) {
            Token token2;
            try {
                this.curChar = this.input_stream.BeginToken();
            } catch (IOException iOException) {
                this.jjmatchedKind = 0;
                token2 = this.jjFillToken();
                token2.specialToken = token;
                return token2;
            }
            try {
                while (this.curChar <= ' ' && (0x100003600L & 1L << this.curChar) != 0L) {
                    this.curChar = this.input_stream.BeginToken();
                }
            } catch (IOException iOException) {
                continue;
            }
            this.jjmatchedKind = Integer.MAX_VALUE;
            this.jjmatchedPos = 0;
            n = this.jjMoveStringLiteralDfa0_0();
            if (this.jjmatchedKind == Integer.MAX_VALUE) break;
            if (this.jjmatchedPos + 1 < n) {
                this.input_stream.backup(n - this.jjmatchedPos - 1);
            }
            if ((jjtoToken[this.jjmatchedKind >> 6] & 1L << (this.jjmatchedKind & 0x3F)) != 0L) {
                token2 = this.jjFillToken();
                token2.specialToken = token;
                return token2;
            }
            if ((jjtoSpecial[this.jjmatchedKind >> 6] & 1L << (this.jjmatchedKind & 0x3F)) == 0L) continue;
            token2 = this.jjFillToken();
            if (token == null) {
                token = token2;
                continue;
            }
            token2.specialToken = token;
            token = token.next = token2;
        }
        int n2 = this.input_stream.getEndLine();
        int n3 = this.input_stream.getEndColumn();
        String string = null;
        boolean bl = false;
        try {
            this.input_stream.readChar();
            this.input_stream.backup(1);
        } catch (IOException iOException) {
            bl = true;
            String string2 = string = n <= 1 ? "" : this.input_stream.GetImage();
            if (this.curChar == '\n' || this.curChar == '\r') {
                ++n2;
                n3 = 0;
            }
            ++n3;
        }
        if (!bl) {
            this.input_stream.backup(1);
            string = n <= 1 ? "" : this.input_stream.GetImage();
        }
        throw new TokenMgrError(bl, this.curLexState, n2, n3, string, this.curChar, 0);
    }
}

