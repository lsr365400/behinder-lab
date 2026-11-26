/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.main;

import com.sun.tools.javac.util.ListBuffer;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StreamTokenizer;

public class CommandLine {
    public static String[] parse(String[] stringArray) throws IOException {
        ListBuffer<String> listBuffer = new ListBuffer<String>();
        for (int i = 0; i < stringArray.length; ++i) {
            String string = stringArray[i];
            if (string.length() > 1 && string.charAt(0) == '@') {
                if ((string = string.substring(1)).charAt(0) == '@') {
                    listBuffer.append(string);
                    continue;
                }
                CommandLine.loadCmdFile(string, listBuffer);
                continue;
            }
            listBuffer.append(string);
        }
        return listBuffer.toList().toArray(new String[listBuffer.length()]);
    }

    private static void loadCmdFile(String string, ListBuffer<String> listBuffer) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new FileReader(string));
        StreamTokenizer streamTokenizer = new StreamTokenizer(bufferedReader);
        streamTokenizer.resetSyntax();
        streamTokenizer.wordChars(32, 255);
        streamTokenizer.whitespaceChars(0, 32);
        streamTokenizer.commentChar(35);
        streamTokenizer.quoteChar(34);
        streamTokenizer.quoteChar(39);
        while (streamTokenizer.nextToken() != -1) {
            listBuffer.append(streamTokenizer.sval);
        }
        ((Reader)bufferedReader).close();
    }
}

