/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tools;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.unboundidds.tools.ToolMessages;
import com.unboundid.util.AggregateInputStream;
import com.unboundid.util.ByteStringBuffer;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.PassphraseEncryptedInputStream;
import com.unboundid.util.PassphraseEncryptedStreamHeader;
import com.unboundid.util.PasswordReader;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.security.GeneralSecurityException;
import java.security.InvalidKeyException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.zip.GZIPInputStream;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class ToolUtils {
    private static final int WRAP_COLUMN = StaticUtils.TERMINAL_WIDTH_COLUMNS - 1;
    @Nullable
    private static final Method GET_PASSPHRASE_FOR_ENCRYPTION_SETTINGS_ID_METHOD;

    private ToolUtils() {
    }

    /*
     * Exception decompiling
     */
    @NotNull
    public static String readEncryptionPassphraseFromFile(@NotNull File f) throws LDAPException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Started 3 blocks at once
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.getStartingBlocks(Op04StructuredStatement.java:412)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:487)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:538)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         *     at async.DecompilerRunnable.cfrDecompilation(DecompilerRunnable.java:348)
         *     at async.DecompilerRunnable.call(DecompilerRunnable.java:309)
         *     at async.DecompilerRunnable.call(DecompilerRunnable.java:31)
         *     at java.util.concurrent.FutureTask.run(FutureTask.java:266)
         *     at java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1149)
         *     at java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:624)
         *     at java.lang.Thread.run(Thread.java:750)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    @NotNull
    public static String promptForEncryptionPassphrase(boolean allowEmpty, boolean confirm, @NotNull PrintStream out, @NotNull PrintStream err) throws LDAPException {
        return ToolUtils.promptForEncryptionPassphrase(allowEmpty, confirm, ToolMessages.INFO_TOOL_UTILS_ENCRYPTION_PW_PROMPT.get(), ToolMessages.INFO_TOOL_UTILS_ENCRYPTION_PW_CONFIRM.get(), out, err);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @NotNull
    public static String promptForEncryptionPassphrase(boolean allowEmpty, boolean confirm, @NotNull CharSequence initialPrompt, @Nullable CharSequence confirmPrompt, @NotNull PrintStream out, @NotNull PrintStream err) throws LDAPException {
        String string;
        char[] confirmChars;
        block12: {
            char[] passphraseChars;
            Validator.ensureTrue(initialPrompt != null && initialPrompt.length() > 0, "TestUtils.promptForEncryptionPassphrase.initialPrompt must not be null or empty.");
            Validator.ensureTrue(!confirm || confirmPrompt != null && confirmPrompt.length() > 0, "TestUtils.promptForEncryptionPassphrase.confirmPrompt must not be null or empty when confirm is true.");
            Validator.ensureTrue(out != null, "ToolUtils.promptForEncryptionPassphrase.out must not be null");
            Validator.ensureTrue(err != null, "ToolUtils.promptForEncryptionPassphrase.err must not be null");
            while (true) {
                block11: {
                    block9: {
                        block10: {
                            passphraseChars = null;
                            confirmChars = null;
                            ToolUtils.wrapPrompt(initialPrompt, true, out);
                            passphraseChars = PasswordReader.readPasswordChars();
                            if (passphraseChars != null && passphraseChars.length != 0) break block9;
                            if (allowEmpty) {
                                passphraseChars = StaticUtils.NO_CHARS;
                                break block9;
                            }
                            ToolUtils.wrap(ToolMessages.ERR_TOOL_UTILS_ENCRYPTION_PW_EMPTY.get(), err);
                            err.println();
                            if (passphraseChars == null) break block10;
                            Arrays.fill(passphraseChars, '\u0000');
                        }
                        if (confirmChars == null) continue;
                        Arrays.fill(confirmChars, '\u0000');
                        continue;
                    }
                    if (!confirm) break;
                    ToolUtils.wrapPrompt(confirmPrompt, true, out);
                    confirmChars = PasswordReader.readPasswordChars();
                    if (confirmChars != null && Arrays.equals(passphraseChars, confirmChars)) break;
                    ToolUtils.wrap(ToolMessages.ERR_TOOL_UTILS_ENCRYPTION_PW_MISMATCH.get(), err);
                    err.println();
                    if (passphraseChars == null) break block11;
                    Arrays.fill(passphraseChars, '\u0000');
                }
                if (confirmChars == null) continue;
                Arrays.fill(confirmChars, '\u0000');
            }
            try {
                string = new String(passphraseChars);
                if (passphraseChars == null) break block12;
            } catch (Throwable throwable) {
                if (passphraseChars != null) {
                    Arrays.fill(passphraseChars, '\u0000');
                }
                if (confirmChars != null) {
                    Arrays.fill(confirmChars, '\u0000');
                }
                throw throwable;
            }
            Arrays.fill(passphraseChars, '\u0000');
        }
        if (confirmChars != null) {
            Arrays.fill(confirmChars, '\u0000');
        }
        return string;
    }

    public static void wrap(@NotNull CharSequence message, @NotNull PrintStream out) {
        Validator.ensureTrue(out != null, "ToolUtils.wrap.out must not be null.");
        if (message == null || message.length() == 0) {
            out.println();
            return;
        }
        for (String line : StaticUtils.wrapLine(message.toString(), WRAP_COLUMN)) {
            out.println(line);
        }
    }

    public static void wrapPrompt(@NotNull CharSequence prompt, boolean ensureTrailingSpace, @NotNull PrintStream out) {
        Validator.ensureTrue(prompt != null && prompt.length() > 0, "ToolUtils.wrapPrompt.prompt must not be null or empty.");
        Validator.ensureTrue(out != null, "ToolUtils.wrapPrompt.out must not be null.");
        String promptString = prompt.toString();
        if (ensureTrailingSpace && !promptString.endsWith(" ")) {
            promptString = promptString + ' ';
        }
        List<String> lines = StaticUtils.wrapLine(promptString, WRAP_COLUMN);
        Iterator<String> iterator2 = lines.iterator();
        while (iterator2.hasNext()) {
            String line = iterator2.next();
            if (iterator2.hasNext()) {
                out.println(line);
                continue;
            }
            out.print(line);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @NotNull
    public static ObjectPair<InputStream, String> getInputStreamForLDIFFiles(@NotNull List<File> ldifFiles, @Nullable String encryptionPassphrase, @NotNull PrintStream out, @NotNull PrintStream err) throws IOException {
        Validator.ensureTrue(ldifFiles != null && !ldifFiles.isEmpty(), "ToolUtils.getInputStreamForLDIFFiles.ldifFiles must not be null or empty.");
        Validator.ensureTrue(out != null, "ToolUtils.getInputStreamForLDIFFiles.out must not be null");
        Validator.ensureTrue(err != null, "ToolUtils.getInputStreamForLDIFFiles.err must not be null");
        boolean createdSuccessfully = false;
        ArrayList<InputStream> inputStreams = new ArrayList<InputStream>(ldifFiles.size() * 2);
        try {
            ObjectPair<InputStream, String> objectPair;
            byte[] twoEOLs = null;
            String passphrase = encryptionPassphrase;
            for (File f : ldifFiles) {
                if (!inputStreams.isEmpty()) {
                    if (twoEOLs == null) {
                        ByteStringBuffer buffer = new ByteStringBuffer(4);
                        buffer.append(StaticUtils.EOL_BYTES);
                        buffer.append(StaticUtils.EOL_BYTES);
                        twoEOLs = buffer.toByteArray();
                    }
                    inputStreams.add(new ByteArrayInputStream(twoEOLs));
                }
                InputStream inputStream2 = new FileInputStream(f);
                try {
                    ObjectPair<InputStream, String> p = ToolUtils.getPossiblyPassphraseEncryptedInputStream(inputStream2, passphrase, encryptionPassphrase == null, (CharSequence)ToolMessages.INFO_TOOL_UTILS_ENCRYPTED_LDIF_FILE_PW_PROMPT.get(f.getPath()), (CharSequence)ToolMessages.ERR_TOOL_UTILS_ENCRYPTED_LDIF_FILE_WRONG_PW.get(), out, err);
                    inputStream2 = p.getFirst();
                    if (p.getSecond() != null && passphrase == null) {
                        passphrase = p.getSecond();
                    }
                } catch (GeneralSecurityException e) {
                    Debug.debugException(e);
                    inputStream2.close();
                    throw new IOException(ToolMessages.ERR_TOOL_UTILS_ENCRYPTED_LDIF_FILE_CANNOT_DECRYPT.get(f.getPath(), StaticUtils.getExceptionMessage(e)), e);
                }
                inputStream2 = ToolUtils.getPossiblyGZIPCompressedInputStream(inputStream2);
                inputStreams.add(inputStream2);
            }
            createdSuccessfully = true;
            if (inputStreams.size() == 1) {
                objectPair = new ObjectPair(inputStreams.get(0), passphrase);
                return objectPair;
            }
            objectPair = new ObjectPair<AggregateInputStream, String>(new AggregateInputStream(inputStreams), passphrase);
            return objectPair;
        } finally {
            if (!createdSuccessfully) {
                for (InputStream inputStream2 : inputStreams) {
                    try {
                        inputStream2.close();
                    } catch (IOException e) {
                        Debug.debugException(e);
                    }
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @NotNull
    public static InputStream getPossiblyGZIPCompressedInputStream(@NotNull InputStream inputStream2) throws IOException {
        boolean isCompressed;
        Validator.ensureTrue(inputStream2 != null, "StaticUtils.getPossiblyGZIPCompressedInputStream.inputStream must not be null.");
        InputStream markableInputStream = inputStream2.markSupported() ? inputStream2 : new BufferedInputStream(inputStream2);
        markableInputStream.mark(2);
        try {
            isCompressed = markableInputStream.read() == 31 && markableInputStream.read() == 139;
        } finally {
            markableInputStream.reset();
        }
        if (isCompressed) {
            return new GZIPInputStream(markableInputStream);
        }
        return markableInputStream;
    }

    @NotNull
    public static InputStream getPossiblyPassphraseEncryptedInputStream(@NotNull InputStream inputStream2) throws IOException, GeneralSecurityException {
        ObjectPair<InputStream, char[]> pair = ToolUtils.getPossiblyPassphraseEncryptedInputStream(inputStream2, Collections.emptyList(), false, false, "", "", System.out, System.err);
        return pair.getFirst();
    }

    @NotNull
    public static ObjectPair<InputStream, String> getPossiblyPassphraseEncryptedInputStream(@NotNull InputStream inputStream2, @Nullable String potentialPassphrase, boolean promptOnIncorrectPassphrase, @NotNull CharSequence passphrasePrompt, @NotNull CharSequence incorrectPassphraseError, @NotNull PrintStream standardOutput, @NotNull PrintStream standardError) throws IOException, InvalidKeyException, GeneralSecurityException {
        Set<Object> potentialPassphrases = potentialPassphrase == null ? Collections.emptySet() : Collections.singleton(potentialPassphrase.toCharArray());
        ObjectPair<InputStream, char[]> p = ToolUtils.getPossiblyPassphraseEncryptedInputStream(inputStream2, potentialPassphrases, promptOnIncorrectPassphrase, passphrasePrompt, incorrectPassphraseError, standardOutput, standardError);
        if (p.getSecond() == null) {
            return new ObjectPair<InputStream, Object>(p.getFirst(), null);
        }
        return new ObjectPair<InputStream, String>(p.getFirst(), new String(p.getSecond()));
    }

    @NotNull
    public static ObjectPair<InputStream, char[]> getPossiblyPassphraseEncryptedInputStream(@NotNull InputStream inputStream2, @Nullable char[] potentialPassphrase, boolean promptOnIncorrectPassphrase, @NotNull CharSequence passphrasePrompt, @NotNull CharSequence incorrectPassphraseError, @NotNull PrintStream standardOutput, @NotNull PrintStream standardError) throws IOException, InvalidKeyException, GeneralSecurityException {
        Set<Object> potentialPassphrases = potentialPassphrase == null ? Collections.emptySet() : Collections.singleton(potentialPassphrase);
        ObjectPair<InputStream, char[]> p = ToolUtils.getPossiblyPassphraseEncryptedInputStream(inputStream2, potentialPassphrases, promptOnIncorrectPassphrase, passphrasePrompt, incorrectPassphraseError, standardOutput, standardError);
        if (p.getSecond() == null) {
            return new ObjectPair<InputStream, Object>(p.getFirst(), null);
        }
        return new ObjectPair<InputStream, char[]>(p.getFirst(), p.getSecond());
    }

    @NotNull
    public static ObjectPair<InputStream, char[]> getPossiblyPassphraseEncryptedInputStream(@NotNull InputStream inputStream2, @Nullable Collection<char[]> potentialPassphrases, boolean promptOnIncorrectPassphrase, @NotNull CharSequence passphrasePrompt, @NotNull CharSequence incorrectPassphraseError, @NotNull PrintStream standardOutput, @NotNull PrintStream standardError) throws IOException, InvalidKeyException, GeneralSecurityException {
        return ToolUtils.getPossiblyPassphraseEncryptedInputStream(inputStream2, potentialPassphrases, promptOnIncorrectPassphrase, true, passphrasePrompt, incorrectPassphraseError, standardOutput, standardError);
    }

    @NotNull
    private static ObjectPair<InputStream, char[]> getPossiblyPassphraseEncryptedInputStream(@NotNull InputStream inputStream2, @Nullable Collection<char[]> potentialPassphrases, boolean promptOnIncorrectPassphrase, boolean promptOnUnavailablePassphrase, @Nullable CharSequence passphrasePrompt, @Nullable CharSequence incorrectPassphraseError, @Nullable PrintStream standardOutput, @Nullable PrintStream standardError) throws IOException, InvalidKeyException, GeneralSecurityException {
        char[] passphraseChars;
        boolean potentialPassphrasesProvided;
        PassphraseEncryptedStreamHeader streamHeaderShell;
        Validator.ensureTrue(inputStream2 != null, "StaticUtils.getPossiblyPassphraseEncryptedInputStream.inputStream must not be null.");
        Validator.ensureTrue(passphrasePrompt != null && passphrasePrompt.length() > 0 || !promptOnUnavailablePassphrase, "StaticUtils.getPossiblyPassphraseEncryptedInputStream.passphrasePrompt must not be null or empty.");
        Validator.ensureTrue(incorrectPassphraseError != null && incorrectPassphraseError.length() > 0 || !promptOnUnavailablePassphrase, "StaticUtils.getPossiblyPassphraseEncryptedInputStream.incorrectPassphraseError must not be null or empty.");
        Validator.ensureTrue(standardOutput != null, "StaticUtils.getPossiblyPassphraseEncryptedInputStream.standardOutput must not be null.");
        Validator.ensureTrue(standardError != null, "StaticUtils.getPossiblyPassphraseEncryptedInputStream.standardError must not be null.");
        InputStream markableInputStream = inputStream2.markSupported() ? inputStream2 : new BufferedInputStream(inputStream2);
        markableInputStream.mark(1024);
        try {
            streamHeaderShell = PassphraseEncryptedStreamHeader.readFrom(markableInputStream, null);
        } catch (LDAPException e) {
            Debug.debugException(Level.FINEST, e);
            markableInputStream.reset();
            return new ObjectPair<InputStream, Object>(markableInputStream, null);
        }
        if (streamHeaderShell.getKeyIdentifier() != null && GET_PASSPHRASE_FOR_ENCRYPTION_SETTINGS_ID_METHOD != null) {
            try {
                Object passphraseObject = GET_PASSPHRASE_FOR_ENCRYPTION_SETTINGS_ID_METHOD.invoke(null, streamHeaderShell.getKeyIdentifier(), standardOutput, standardError);
                if (passphraseObject != null && passphraseObject instanceof String) {
                    char[] passphraseChars2 = ((String)passphraseObject).toCharArray();
                    PassphraseEncryptedStreamHeader validStreamHeader = PassphraseEncryptedStreamHeader.decode(streamHeaderShell.getEncodedHeader(), passphraseChars2);
                    return new ObjectPair<InputStream, char[]>(new PassphraseEncryptedInputStream(markableInputStream, validStreamHeader), passphraseChars2);
                }
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
        boolean bl = potentialPassphrasesProvided = potentialPassphrases != null && !potentialPassphrases.isEmpty();
        if (potentialPassphrasesProvided) {
            Iterator<char[]> passphraseIterator = potentialPassphrases.iterator();
            while (passphraseIterator.hasNext()) {
                try {
                    passphraseChars = passphraseIterator.next();
                    PassphraseEncryptedStreamHeader validStreamHeader = PassphraseEncryptedStreamHeader.decode(streamHeaderShell.getEncodedHeader(), passphraseChars);
                    return new ObjectPair<InputStream, char[]>(new PassphraseEncryptedInputStream(markableInputStream, validStreamHeader), passphraseChars);
                } catch (InvalidKeyException e) {
                    Debug.debugException(e);
                    if (promptOnIncorrectPassphrase || passphraseIterator.hasNext()) continue;
                    throw e;
                } catch (GeneralSecurityException e) {
                    Debug.debugException(e);
                    if (passphraseIterator.hasNext()) continue;
                    throw e;
                } catch (LDAPException e) {
                    Debug.debugException(e);
                    if (passphraseIterator.hasNext()) continue;
                    throw new GeneralSecurityException(e.getMessage(), e);
                }
            }
        }
        if (!potentialPassphrasesProvided && !promptOnUnavailablePassphrase) {
            throw new GeneralSecurityException(ToolMessages.ERR_TOOL_UTILS_UNAVAILABLE_PASSPHRASE.get());
        }
        while (true) {
            String promptedPassphrase;
            try {
                promptedPassphrase = ToolUtils.promptForEncryptionPassphrase(false, false, passphrasePrompt, null, standardOutput, standardError);
            } catch (LDAPException e) {
                Debug.debugException(e);
                throw new IOException(e.getMessage(), e);
            }
            try {
                passphraseChars = promptedPassphrase.toCharArray();
                PassphraseEncryptedStreamHeader validStreamHeader = PassphraseEncryptedStreamHeader.decode(streamHeaderShell.getEncodedHeader(), passphraseChars);
                return new ObjectPair<InputStream, char[]>(new PassphraseEncryptedInputStream(markableInputStream, validStreamHeader), passphraseChars);
            } catch (InvalidKeyException e) {
                Debug.debugException(e);
                ToolUtils.wrap(incorrectPassphraseError, standardError);
                standardError.println();
                continue;
            } catch (GeneralSecurityException e) {
                Debug.debugException(e);
                throw e;
            } catch (LDAPException e) {
                Debug.debugException(e);
                throw new GeneralSecurityException(e.getMessage(), e);
            }
            break;
        }
    }

    static {
        Method m = null;
        try {
            Class<?> serverStaticUtilsClass = Class.forName("com.unboundid.directory.server.util.StaticUtils");
            m = serverStaticUtilsClass.getMethod("getPassphraseForEncryptionSettingsID", String.class, PrintStream.class, PrintStream.class);
        } catch (Exception e) {
            Debug.debugException(Level.FINEST, e);
        }
        GET_PASSPHRASE_FOR_ENCRYPTION_SETTINGS_ID_METHOD = m;
    }
}

