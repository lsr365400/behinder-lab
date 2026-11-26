/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.jstat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.URL;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import sun.tools.jstat.OptionFormat;
import sun.tools.jstat.Parser;
import sun.tools.jstat.ParserException;

public class OptionLister {
    private static final boolean debug = false;
    private List<URL> sources;

    public OptionLister(List<URL> list) {
        this.sources = list;
    }

    public void print(PrintStream printStream) {
        Comparator<OptionFormat> comparator = new Comparator<OptionFormat>(){

            @Override
            public int compare(OptionFormat optionFormat, OptionFormat optionFormat2) {
                OptionFormat optionFormat3 = optionFormat;
                OptionFormat optionFormat4 = optionFormat2;
                return optionFormat3.getName().compareTo(optionFormat4.getName());
            }
        };
        TreeSet<OptionFormat> treeSet = new TreeSet<OptionFormat>(comparator);
        for (URL object : this.sources) {
            try {
                BufferedReader parserException = new BufferedReader(new InputStreamReader(object.openStream()));
                Set<OptionFormat> set = new Parser(parserException).parseOptions();
                treeSet.addAll(set);
            } catch (IOException iOException) {
            } catch (ParserException parserException) {
                System.err.println(object + ": " + parserException.getMessage());
                System.err.println("Parsing of " + object + " aborted");
            }
        }
        for (OptionFormat optionFormat : treeSet) {
            if (optionFormat.getName().compareTo("timestamp") == 0) continue;
            printStream.println("-" + optionFormat.getName());
        }
    }
}

