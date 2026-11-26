/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds;

import com.unboundid.ldap.listener.InMemoryDirectoryServerTool;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.Version;
import com.unboundid.ldap.sdk.examples.AuthRate;
import com.unboundid.ldap.sdk.examples.Base64Tool;
import com.unboundid.ldap.sdk.examples.IdentifyReferencesToMissingEntries;
import com.unboundid.ldap.sdk.examples.IdentifyUniqueAttributeConflicts;
import com.unboundid.ldap.sdk.examples.IndentLDAPFilter;
import com.unboundid.ldap.sdk.examples.LDAPDebugger;
import com.unboundid.ldap.sdk.examples.ModRate;
import com.unboundid.ldap.sdk.examples.SearchAndModRate;
import com.unboundid.ldap.sdk.examples.SearchRate;
import com.unboundid.ldap.sdk.examples.TestLDAPSDKPerformance;
import com.unboundid.ldap.sdk.examples.ValidateLDIF;
import com.unboundid.ldap.sdk.persist.GenerateSchemaFromSource;
import com.unboundid.ldap.sdk.persist.GenerateSourceFromSchema;
import com.unboundid.ldap.sdk.schema.ValidateLDAPSchema;
import com.unboundid.ldap.sdk.transformations.TransformLDIF;
import com.unboundid.ldap.sdk.unboundidds.DeliverOneTimePassword;
import com.unboundid.ldap.sdk.unboundidds.DeliverPasswordResetToken;
import com.unboundid.ldap.sdk.unboundidds.MoveSubtree;
import com.unboundid.ldap.sdk.unboundidds.RegisterYubiKeyOTPDevice;
import com.unboundid.ldap.sdk.unboundidds.UnboundIDDSMessages;
import com.unboundid.ldap.sdk.unboundidds.examples.DumpDNs;
import com.unboundid.ldap.sdk.unboundidds.examples.SubtreeAccessibility;
import com.unboundid.ldap.sdk.unboundidds.examples.SummarizeAccessLog;
import com.unboundid.ldap.sdk.unboundidds.tools.CollectSupportData;
import com.unboundid.ldap.sdk.unboundidds.tools.GenerateTOTPSharedSecret;
import com.unboundid.ldap.sdk.unboundidds.tools.LDAPCompare;
import com.unboundid.ldap.sdk.unboundidds.tools.LDAPDelete;
import com.unboundid.ldap.sdk.unboundidds.tools.LDAPDiff;
import com.unboundid.ldap.sdk.unboundidds.tools.LDAPModify;
import com.unboundid.ldap.sdk.unboundidds.tools.LDAPPasswordModify;
import com.unboundid.ldap.sdk.unboundidds.tools.LDAPResultCode;
import com.unboundid.ldap.sdk.unboundidds.tools.LDAPSearch;
import com.unboundid.ldap.sdk.unboundidds.tools.ManageAccount;
import com.unboundid.ldap.sdk.unboundidds.tools.OIDLookup;
import com.unboundid.ldap.sdk.unboundidds.tools.ParallelUpdate;
import com.unboundid.ldap.sdk.unboundidds.tools.SplitLDIF;
import com.unboundid.ldif.LDIFDiff;
import com.unboundid.ldif.LDIFModify;
import com.unboundid.ldif.LDIFSearch;
import com.unboundid.util.CommandLineTool;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.ssl.TLSCipherSuiteSelector;
import com.unboundid.util.ssl.cert.ManageCertificates;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.List;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class Launcher {
    private Launcher() {
    }

    public static void main(@NotNull String ... args2) {
        Launcher.main(System.out, System.err, args2);
    }

    @NotNull
    public static ResultCode main(@Nullable OutputStream outStream, @Nullable OutputStream errStream, @NotNull String ... args2) {
        if (args2 == null || args2.length == 0 || args2[0].equalsIgnoreCase("version")) {
            if (outStream != null) {
                PrintStream out = new PrintStream(outStream);
                for (String line : Version.getVersionLines()) {
                    out.println(line);
                }
            }
            return ResultCode.SUCCESS;
        }
        String firstArg = StaticUtils.toLowerCase(args2[0]);
        String[] remainingArgs = new String[args2.length - 1];
        System.arraycopy(args2, 1, remainingArgs, 0, remainingArgs.length);
        if (firstArg.equals("authrate")) {
            return AuthRate.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("base64")) {
            return Base64Tool.main(System.in, outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("collect-support-data")) {
            return CollectSupportData.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("deliver-one-time-password")) {
            return DeliverOneTimePassword.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("deliver-password-reset-token")) {
            return DeliverPasswordResetToken.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("dump-dns")) {
            return DumpDNs.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("identify-references-to-missing-entries")) {
            return IdentifyReferencesToMissingEntries.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("identify-unique-attribute-conflicts")) {
            return IdentifyUniqueAttributeConflicts.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("in-memory-directory-server")) {
            return InMemoryDirectoryServerTool.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("indent-ldap-filter")) {
            return IndentLDAPFilter.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("generate-schema-from-source")) {
            return GenerateSchemaFromSource.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("generate-source-from-schema")) {
            return GenerateSourceFromSchema.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("generate-totp-shared-secret")) {
            return GenerateTOTPSharedSecret.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldapcompare")) {
            return LDAPCompare.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldapdelete")) {
            return LDAPDelete.main(System.in, outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldapmodify")) {
            return LDAPModify.main(System.in, outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldappasswordmodify")) {
            return LDAPPasswordModify.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldapsearch")) {
            return LDAPSearch.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldap-debugger")) {
            return LDAPDebugger.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("ldap-diff")) {
            return LDAPDiff.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldap-result-code")) {
            return LDAPResultCode.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldifmodify")) {
            return LDIFModify.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldifsearch")) {
            return LDIFSearch.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("ldif-diff")) {
            return LDIFDiff.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("manage-account")) {
            return ManageAccount.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("manage-certificates")) {
            return ManageCertificates.main(System.in, outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("modrate")) {
            return ModRate.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("move-subtree")) {
            return MoveSubtree.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("oid-lookup")) {
            return OIDLookup.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("parallel-update")) {
            return ParallelUpdate.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("register-yubikey-otp-device")) {
            return RegisterYubiKeyOTPDevice.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("searchrate")) {
            return SearchRate.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("search-and-mod-rate")) {
            return SearchAndModRate.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("split-ldif")) {
            return SplitLDIF.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("subtree-accessibility")) {
            return SubtreeAccessibility.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("summarize-access-log")) {
            return SummarizeAccessLog.main(remainingArgs, outStream, errStream);
        }
        if (firstArg.equals("test-ldap-sdk-performance")) {
            return TestLDAPSDKPerformance.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("tls-cipher-suite-selector")) {
            return TLSCipherSuiteSelector.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("transform-ldif")) {
            return TransformLDIF.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("validate-ldap-schema")) {
            return ValidateLDAPSchema.main(outStream, errStream, remainingArgs);
        }
        if (firstArg.equals("validate-ldif")) {
            return ValidateLDIF.main(remainingArgs, outStream, errStream);
        }
        if (errStream != null) {
            PrintStream err = new PrintStream(errStream);
            err.println("Unrecognized tool name '" + args2[0] + '\'');
            err.println("Supported tool names include:");
            err.println("     authrate");
            err.println("     base64");
            err.println("     collect-support-data");
            err.println("     deliver-one-time-password");
            err.println("     deliver-password-reset-token");
            err.println("     dump-dns");
            err.println("     generate-schema-from-source");
            err.println("     generate-source-from-schema");
            err.println("     generate-totp-shared-secret");
            err.println("     identify-references-to-missing-entries");
            err.println("     identify-unique-attribute-conflicts");
            err.println("     indent-ldap-filter");
            err.println("     in-memory-directory-server");
            err.println("     ldapcompare");
            err.println("     ldapdelete");
            err.println("     ldapmodify");
            err.println("     ldappasswordmodify");
            err.println("     ldapsearch");
            err.println("     ldap-debugger");
            err.println("     ldap-diff");
            err.println("     ldap-result-code");
            err.println("     ldifmodify");
            err.println("     ldifsearch");
            err.println("     ldif-diff");
            err.println("     manage-account");
            err.println("     manage-certificates");
            err.println("     modrate");
            err.println("     move-subtree");
            err.println("     oid-lookup");
            err.println("     parallel-update");
            err.println("     register-yubikey-otp-device");
            err.println("     searchrate");
            err.println("     search-and-mod-rate");
            err.println("     split-ldif");
            err.println("     subtree-accessibility");
            err.println("     summarize-access-log");
            err.println("     test-ldap-sdk-performance");
            err.println("     tls-cipher-suite-selector");
            err.println("     transform-ldif");
            err.println("     validate-ldap-schema");
            err.println("     validate-ldif");
            err.println("     version");
        }
        return ResultCode.PARAM_ERROR;
    }

    @NotNull
    public static List<Class<? extends CommandLineTool>> getToolClasses() {
        return Arrays.asList(AuthRate.class, Base64Tool.class, CollectSupportData.class, DeliverOneTimePassword.class, DeliverPasswordResetToken.class, DumpDNs.class, GenerateSchemaFromSource.class, GenerateSourceFromSchema.class, GenerateTOTPSharedSecret.class, IdentifyReferencesToMissingEntries.class, IdentifyUniqueAttributeConflicts.class, IndentLDAPFilter.class, InMemoryDirectoryServerTool.class, LDAPCompare.class, LDAPDebugger.class, LDAPDelete.class, LDAPDiff.class, LDAPModify.class, LDAPPasswordModify.class, LDAPResultCode.class, LDAPSearch.class, LDIFDiff.class, LDIFModify.class, LDIFSearch.class, ManageAccount.class, ManageCertificates.class, ModRate.class, MoveSubtree.class, OIDLookup.class, ParallelUpdate.class, RegisterYubiKeyOTPDevice.class, SearchAndModRate.class, SearchRate.class, SplitLDIF.class, SubtreeAccessibility.class, SummarizeAccessLog.class, TestLDAPSDKPerformance.class, TLSCipherSuiteSelector.class, TransformLDIF.class, ValidateLDAPSchema.class, ValidateLDIF.class);
    }

    @NotNull
    public static CommandLineTool getToolInstance(@NotNull Class<?> toolClass, @Nullable OutputStream outStream, @Nullable OutputStream errStream) throws LDAPException {
        Constructor<?> constructor;
        if (!CommandLineTool.class.isAssignableFrom(toolClass)) {
            throw new LDAPException(ResultCode.PARAM_ERROR, UnboundIDDSMessages.ERR_LAUNCHER_CLASS_NOT_COMMAND_LINE_TOOL.get(toolClass.getName(), CommandLineTool.class.getName()));
        }
        try {
            constructor = toolClass.getConstructor(OutputStream.class, OutputStream.class);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.PARAM_ERROR, UnboundIDDSMessages.ERR_LAUNCHER_TOOL_CLASS_MISSING_EXPECTED_CONSTRUCTOR.get(toolClass.getName()), e);
        }
        try {
            return (CommandLineTool)constructor.newInstance(outStream, errStream);
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.LOCAL_ERROR, UnboundIDDSMessages.ERR_LAUNCHER_ERROR_INVOKING_CONSTRUCTOR.get(toolClass.getName(), StaticUtils.getExceptionMessage(e)), e);
        }
    }
}

