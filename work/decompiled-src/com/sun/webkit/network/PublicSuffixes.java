/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.network;

import com.sun.javafx.logging.PlatformLogger;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.IDN;
import java.security.AccessController;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

final class PublicSuffixes {
    private static final PlatformLogger logger = PlatformLogger.getLogger(PublicSuffixes.class.getName());
    private static final Map<String, Rules> rulesCache = new ConcurrentHashMap<String, Rules>();
    private static final File pslFile = AccessController.doPrivileged(() -> new File(System.getProperty("java.home"), "lib/security/public_suffix_list.dat"));
    private static final boolean pslFileExists = AccessController.doPrivileged(() -> {
        if (!pslFile.exists()) {
            logger.warning("Resource not found: lib/security/public_suffix_list.dat");
            return false;
        }
        return true;
    });

    private PublicSuffixes() {
        throw new AssertionError();
    }

    static boolean pslFileExists() {
        return pslFileExists;
    }

    static boolean isPublicSuffix(String string) {
        if (string.length() == 0) {
            return false;
        }
        if (!PublicSuffixes.pslFileExists()) {
            return false;
        }
        Rules rules = Rules.getRules(string);
        return rules == null ? false : rules.match(string);
    }

    private static String toLogString(Map<String, Rule> map) {
        if (map.isEmpty()) {
            return "{}";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (Map.Entry<String, Rule> entry : map.entrySet()) {
            stringBuilder.append(String.format("%n    ", new Object[0]));
            stringBuilder.append(entry.getKey());
            stringBuilder.append(": ");
            stringBuilder.append((Object)entry.getValue());
        }
        return stringBuilder.toString();
    }

    private static class Rules {
        private final Map<String, Rule> rules = new HashMap<String, Rule>();

        private Rules(InputStream inputStream2) throws IOException {
            String string;
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream2, "UTF-8");
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
            int n = bufferedReader.read();
            while (n != -1 && (string = bufferedReader.readLine()) != null) {
                Rule rule;
                if (string.startsWith("!")) {
                    string = string.substring(1);
                    rule = Rule.EXCEPTION_RULE;
                } else if (string.startsWith("*.")) {
                    string = string.substring(2);
                    rule = Rule.WILDCARD_RULE;
                } else {
                    rule = Rule.SIMPLE_RULE;
                }
                try {
                    string = IDN.toASCII(string, 1);
                } catch (Exception exception) {
                    logger.warning(String.format("Error parsing rule: [%s]", string), exception);
                    continue;
                }
                this.rules.put(string, rule);
                n = bufferedReader.read();
            }
            if (logger.isLoggable(PlatformLogger.Level.FINEST)) {
                logger.finest("rules: {0}", PublicSuffixes.toLogString(this.rules));
            }
        }

        static Rules getRules(String string) {
            String string3 = Rules.getTopLevelDomain(string);
            if (string3.isEmpty()) {
                return null;
            }
            return rulesCache.computeIfAbsent(string3, string2 -> Rules.createRules(string3));
        }

        private static String getTopLevelDomain(String string) {
            int n = (string = IDN.toUnicode(string, 1)).lastIndexOf(46);
            if (n == -1) {
                return string;
            }
            return string.substring(n + 1);
        }

        /*
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        private static Rules createRules(String string) {
            try (InputStream inputStream2 = Rules.getPubSuffixStream();){
                if (inputStream2 == null) {
                    Rules rules = null;
                    return rules;
                }
                ZipInputStream zipInputStream = new ZipInputStream(inputStream2);
                ZipEntry zipEntry = zipInputStream.getNextEntry();
                while (zipEntry != null) {
                    if (zipEntry.getName().equals(string)) {
                        Rules rules = new Rules(zipInputStream);
                        return rules;
                    }
                    zipEntry = zipInputStream.getNextEntry();
                }
                return null;
            } catch (IOException iOException) {
                logger.warning("Unexpected error", iOException);
            }
            return null;
        }

        private static InputStream getPubSuffixStream() {
            InputStream inputStream2 = AccessController.doPrivileged(() -> {
                try {
                    return new FileInputStream(pslFile);
                } catch (FileNotFoundException fileNotFoundException) {
                    logger.warning("Resource not found: lib/security/public_suffix_list.dat");
                    return null;
                }
            });
            return inputStream2;
        }

        boolean match(String string) {
            String string2;
            Rule rule = this.rules.get(string);
            if (rule == Rule.EXCEPTION_RULE) {
                return false;
            }
            if (rule == Rule.SIMPLE_RULE || rule == Rule.WILDCARD_RULE) {
                return true;
            }
            int n = string.indexOf(46) + 1;
            if (n == 0) {
                n = string.length();
            }
            return this.rules.get(string2 = string.substring(n)) == Rule.WILDCARD_RULE;
        }
    }

    private static enum Rule {
        SIMPLE_RULE,
        WILDCARD_RULE,
        EXCEPTION_RULE;

    }
}

