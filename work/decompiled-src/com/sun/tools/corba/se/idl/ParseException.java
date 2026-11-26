/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Scanner;
import com.sun.tools.corba.se.idl.Token;
import com.sun.tools.corba.se.idl.Util;

class ParseException
extends Exception {
    private static String filename = "";
    private static String line = "";
    private static int lineNumber = 0;
    private static String pointer = "^";
    static boolean detected = false;

    ParseException(String string) {
        super(string);
        System.err.println(string);
        detected = true;
    }

    ParseException(String string, boolean bl) {
        super(string);
        System.err.println(string);
        if (!bl) {
            detected = true;
        }
    }

    static ParseException abstractValueBox(Scanner scanner) {
        return ParseException.arg0("abstractValueBox", scanner);
    }

    static ParseException alreadyDeclared(Scanner scanner, String string) {
        return ParseException.arg1("alreadyDeclared", scanner, string);
    }

    static ParseException declNotInSameFile(Scanner scanner, String string, String string2) {
        return ParseException.arg2("declNotInSameFile", scanner, string, string2);
    }

    static ParseException alreadyDefaulted(Scanner scanner) {
        return ParseException.arg0("alreadydefaulted", scanner);
    }

    static ParseException alreadyDerived(Scanner scanner, String string, String string2) {
        return ParseException.arg2("alreadyDerived", scanner, string, string2);
    }

    static ParseException alreadyRaised(Scanner scanner, String string) {
        return ParseException.arg1("alreadyRaised", scanner, string);
    }

    static ParseException attributeNotType(Scanner scanner, String string) {
        return ParseException.arg1("attributeNotType", scanner, string);
    }

    static ParseException badAbstract(Scanner scanner, String string) {
        return ParseException.arg1("badAbstract", scanner, string);
    }

    static ParseException badCustom(Scanner scanner) {
        return ParseException.arg0("badCustom", scanner);
    }

    static ParseException badRepIDAlreadyAssigned(Scanner scanner, String string) {
        return ParseException.arg1("badRepIDAlreadyAssigned", scanner, string);
    }

    static ParseException badRepIDForm(Scanner scanner, String string) {
        return ParseException.arg1("badRepIDForm", scanner, string);
    }

    static ParseException badRepIDPrefix(Scanner scanner, String string, String string2, String string3) {
        return ParseException.arg3("badRepIDPrefix", scanner, string, string2, string3);
    }

    static ParseException badState(Scanner scanner, String string) {
        return ParseException.arg1("badState", scanner, string);
    }

    static ParseException branchLabel(Scanner scanner, String string) {
        return ParseException.arg1("branchLabel", scanner, string);
    }

    static ParseException branchName(Scanner scanner, String string) {
        return ParseException.arg1("branchName", scanner, string);
    }

    static ParseException duplicateInit(Scanner scanner) {
        return ParseException.arg0("duplicateInit", scanner);
    }

    static ParseException duplicateState(Scanner scanner, String string) {
        return ParseException.arg1("duplicateState", scanner, string);
    }

    static ParseException elseNoIf(Scanner scanner) {
        return ParseException.arg0("elseNoIf", scanner);
    }

    static ParseException endNoIf(Scanner scanner) {
        return ParseException.arg0("endNoIf", scanner);
    }

    static ParseException evaluationError(Scanner scanner, String string) {
        return ParseException.arg1("evaluation", scanner, string);
    }

    static ParseException forwardEntry(Scanner scanner, String string) {
        return ParseException.arg1("forwardEntry", scanner, string);
    }

    static ParseException forwardedValueBox(Scanner scanner, String string) {
        return ParseException.arg1("forwardedValueBox", scanner, string);
    }

    static ParseException generic(Scanner scanner, String string) {
        return ParseException.arg1("generic", scanner, string);
    }

    static ParseException illegalArray(Scanner scanner, String string) {
        return ParseException.arg1("illegalArray", scanner, string);
    }

    static ParseException illegalException(Scanner scanner, String string) {
        return ParseException.arg1("illegalException", scanner, string);
    }

    static ParseException invalidConst(Scanner scanner, String string, String string2) {
        return ParseException.arg2("invalidConst1", scanner, string, string2);
    }

    static ParseException invalidConst(Scanner scanner, String string) {
        return ParseException.arg1("invalidConst2", scanner, string);
    }

    static ParseException keywordCollision(Scanner scanner, String string) {
        return ParseException.arg1("keywordCollision", scanner, string);
    }

    static ParseException deprecatedKeywordWarning(Scanner scanner, String string) {
        return ParseException.arg1Warning("deprecatedKeywordWarning", scanner, string);
    }

    static ParseException keywordCollisionWarning(Scanner scanner, String string) {
        return ParseException.arg1Warning("keywordCollisionWarning", scanner, string);
    }

    static ParseException methodClash(Scanner scanner, String string, String string2) {
        return ParseException.arg2("methodClash", scanner, string, string2);
    }

    static ParseException moduleNotType(Scanner scanner, String string) {
        return ParseException.arg1("moduleNotType", scanner, string);
    }

    static ParseException nestedValueBox(Scanner scanner) {
        return ParseException.arg0("nestedValueBox", scanner);
    }

    static ParseException noDefault(Scanner scanner) {
        return ParseException.arg0("noDefault", scanner);
    }

    static ParseException nonAbstractParent(Scanner scanner, String string, String string2) {
        return ParseException.arg2("nonAbstractParent", scanner, string, string2);
    }

    static ParseException nonAbstractParent2(Scanner scanner, String string, String string2) {
        return ParseException.arg2("nonAbstractParent2", scanner, string, string2);
    }

    static ParseException nonAbstractParent3(Scanner scanner, String string, String string2) {
        return ParseException.arg2("nonAbstractParent3", scanner, string, string2);
    }

    static ParseException notANumber(Scanner scanner, String string) {
        return ParseException.arg1("notANumber", scanner, string);
    }

    static ParseException nothing(String string) {
        return new ParseException(Util.getMessage("ParseException.nothing", string));
    }

    static ParseException notPositiveInt(Scanner scanner, String string) {
        return ParseException.arg1("notPosInt", scanner, string);
    }

    static ParseException oneway(Scanner scanner, String string) {
        return ParseException.arg1("oneway", scanner, string);
    }

    static ParseException operationNotType(Scanner scanner, String string) {
        return ParseException.arg1("operationNotType", scanner, string);
    }

    static ParseException outOfRange(Scanner scanner, String string, String string2) {
        return ParseException.arg2("outOfRange", scanner, string, string2);
    }

    static ParseException recursive(Scanner scanner, String string, String string2) {
        return ParseException.arg2("recursive", scanner, string, string2);
    }

    static ParseException selfInherit(Scanner scanner, String string) {
        return ParseException.arg1("selfInherit", scanner, string);
    }

    static ParseException stringTooLong(Scanner scanner, String string, String string2) {
        return ParseException.arg2("stringTooLong", scanner, string, string2);
    }

    static ParseException syntaxError(Scanner scanner, int n, int n2) {
        return ParseException.arg2("syntax1", scanner, Token.toString(n), Token.toString(n2));
    }

    static ParseException syntaxError(Scanner scanner, String string, String string2) {
        return ParseException.arg2("syntax1", scanner, string, string2);
    }

    static ParseException syntaxError(Scanner scanner, int[] nArray, int n) {
        return ParseException.syntaxError(scanner, nArray, Token.toString(n));
    }

    static ParseException syntaxError(Scanner scanner, int[] nArray, String string) {
        String string2 = "";
        for (int i = 0; i < nArray.length; ++i) {
            string2 = string2 + " `" + Token.toString(nArray[i]) + "'";
        }
        return ParseException.arg2("syntax2", scanner, string2, string);
    }

    static ParseException unclosedComment(String string) {
        return new ParseException(Util.getMessage("ParseException.unclosed", string));
    }

    static ParseException undeclaredType(Scanner scanner, String string) {
        return ParseException.arg1("undeclaredType", scanner, string);
    }

    static ParseException warning(Scanner scanner, String string) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), string, line, pointer};
        return new ParseException(Util.getMessage("ParseException.warning", stringArray), true);
    }

    static ParseException wrongType(Scanner scanner, String string, String string2, String string3) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), string, string3, string2, line, pointer};
        return new ParseException(Util.getMessage("ParseException.wrongType", stringArray));
    }

    static ParseException wrongExprType(Scanner scanner, String string, String string2) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), string2, string, line, pointer};
        return new ParseException(Util.getMessage("ParseException.constExprType", stringArray));
    }

    static ParseException illegalForwardInheritance(Scanner scanner, String string, String string2) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), string, string2, line, pointer};
        return new ParseException(Util.getMessage("ParseException.forwardInheritance", stringArray));
    }

    static ParseException illegalIncompleteTypeReference(Scanner scanner, String string) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), string, line, pointer};
        return new ParseException(Util.getMessage("ParseException.illegalIncompleteTypeReference", stringArray));
    }

    private static void scannerInfo(Scanner scanner) {
        filename = scanner.filename();
        line = scanner.lastTokenLine();
        lineNumber = scanner.lastTokenLineNumber();
        int n = scanner.lastTokenLinePosition();
        pointer = "^";
        if (n > 1) {
            byte[] byArray = new byte[n - 1];
            for (int i = 0; i < n - 1; ++i) {
                byArray[i] = 32;
            }
            pointer = new String(byArray) + pointer;
        }
    }

    private static ParseException arg0(String string, Scanner scanner) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), line, pointer};
        return new ParseException(Util.getMessage("ParseException." + string, stringArray));
    }

    private static ParseException arg1(String string, Scanner scanner, String string2) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), string2, line, pointer};
        return new ParseException(Util.getMessage("ParseException." + string, stringArray));
    }

    private static ParseException arg1Warning(String string, Scanner scanner, String string2) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), string2, line, pointer};
        return new ParseException(Util.getMessage("ParseException." + string, stringArray), true);
    }

    private static ParseException arg2(String string, Scanner scanner, String string2, String string3) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), string2, string3, line, pointer};
        return new ParseException(Util.getMessage("ParseException." + string, stringArray));
    }

    private static ParseException arg3(String string, Scanner scanner, String string2, String string3, String string4) {
        ParseException.scannerInfo(scanner);
        String[] stringArray = new String[]{filename, Integer.toString(lineNumber), string2, string3, string4, line, pointer};
        return new ParseException(Util.getMessage("ParseException." + string, stringArray));
    }
}

