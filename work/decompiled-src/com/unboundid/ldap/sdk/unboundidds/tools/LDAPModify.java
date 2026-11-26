/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tools;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.AddRequest;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.DeleteRequest;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.Filter;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionOptions;
import com.unboundid.ldap.sdk.LDAPConnectionPool;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPInterface;
import com.unboundid.ldap.sdk.LDAPRequest;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.LDAPSearchException;
import com.unboundid.ldap.sdk.Modification;
import com.unboundid.ldap.sdk.ModifyDNRequest;
import com.unboundid.ldap.sdk.ModifyRequest;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SearchRequest;
import com.unboundid.ldap.sdk.SearchResult;
import com.unboundid.ldap.sdk.SearchResultListener;
import com.unboundid.ldap.sdk.SearchScope;
import com.unboundid.ldap.sdk.UnsolicitedNotificationHandler;
import com.unboundid.ldap.sdk.controls.AssertionRequestControl;
import com.unboundid.ldap.sdk.controls.AuthorizationIdentityRequestControl;
import com.unboundid.ldap.sdk.controls.ManageDsaITRequestControl;
import com.unboundid.ldap.sdk.controls.PermissiveModifyRequestControl;
import com.unboundid.ldap.sdk.controls.PostReadRequestControl;
import com.unboundid.ldap.sdk.controls.PreReadRequestControl;
import com.unboundid.ldap.sdk.controls.ProxiedAuthorizationV1RequestControl;
import com.unboundid.ldap.sdk.controls.ProxiedAuthorizationV2RequestControl;
import com.unboundid.ldap.sdk.controls.SimplePagedResultsControl;
import com.unboundid.ldap.sdk.controls.SubtreeDeleteRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.AssuredReplicationLocalLevel;
import com.unboundid.ldap.sdk.unboundidds.controls.AssuredReplicationRemoteLevel;
import com.unboundid.ldap.sdk.unboundidds.controls.AssuredReplicationRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GeneratePasswordRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetAuthorizationEntryRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetBackendSetIDRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetRecentLoginHistoryRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetServerIDRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetUserResourceLimitsRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.HardDeleteRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.IgnoreNoUserModificationRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.NameWithEntryUUIDRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.NoOpRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.OperationPurposeRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.PasswordPolicyRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.PasswordUpdateBehaviorRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.PasswordUpdateBehaviorRequestControlProperties;
import com.unboundid.ldap.sdk.unboundidds.controls.PasswordValidationDetailsRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.PurgePasswordRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.ReplicationRepairRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.RetirePasswordRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.RouteToBackendSetRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.RouteToServerRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.SoftDeleteRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.SuppressOperationalAttributeUpdateRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.SuppressReferentialIntegrityUpdatesRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.SuppressType;
import com.unboundid.ldap.sdk.unboundidds.controls.UndeleteRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.UniquenessMultipleAttributeBehavior;
import com.unboundid.ldap.sdk.unboundidds.controls.UniquenessRequestControl;
import com.unboundid.ldap.sdk.unboundidds.controls.UniquenessRequestControlProperties;
import com.unboundid.ldap.sdk.unboundidds.controls.UniquenessValidationLevel;
import com.unboundid.ldap.sdk.unboundidds.tools.LDAPModifySearchListener;
import com.unboundid.ldap.sdk.unboundidds.tools.ResultUtils;
import com.unboundid.ldap.sdk.unboundidds.tools.ToolMessages;
import com.unboundid.ldif.LDIFAddChangeRecord;
import com.unboundid.ldif.LDIFChangeRecord;
import com.unboundid.ldif.LDIFDeleteChangeRecord;
import com.unboundid.ldif.LDIFModifyChangeRecord;
import com.unboundid.ldif.LDIFModifyDNChangeRecord;
import com.unboundid.ldif.LDIFWriter;
import com.unboundid.util.Debug;
import com.unboundid.util.FixedRateBarrier;
import com.unboundid.util.LDAPCommandLineTool;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.SubtreeDeleter;
import com.unboundid.util.SubtreeDeleterResult;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.args.Argument;
import com.unboundid.util.args.ArgumentException;
import com.unboundid.util.args.ArgumentParser;
import com.unboundid.util.args.BooleanArgument;
import com.unboundid.util.args.ControlArgument;
import com.unboundid.util.args.DNArgument;
import com.unboundid.util.args.DurationArgument;
import com.unboundid.util.args.FileArgument;
import com.unboundid.util.args.FilterArgument;
import com.unboundid.util.args.IntegerArgument;
import com.unboundid.util.args.StringArgument;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.StringTokenizer;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class LDAPModify
extends LDAPCommandLineTool
implements UnsolicitedNotificationHandler {
    private static final int WRAP_COLUMN = StaticUtils.TERMINAL_WIDTH_COLUMNS - 1;
    @NotNull
    private static final String ATTR_AUTH_PASSWORD = "authPassword";
    @NotNull
    private static final String ATTR_UNDELETE_FROM_DN = "ds-undelete-from-dn";
    @NotNull
    private static final String ATTR_USER_PASSWORD = "userPassword";
    @NotNull
    private static final String ARG_ASSURED_REPLICATION_LOCAL_LEVEL = "assuredReplicationLocalLevel";
    @NotNull
    private static final String ARG_ASSURED_REPLICATION_REMOTE_LEVEL = "assuredReplicationRemoteLevel";
    @NotNull
    private static final String ARG_ASSURED_REPLICATION_TIMEOUT = "assuredReplicationTimeout";
    @NotNull
    private static final String ARG_LDIF_FILE = "ldifFile";
    @NotNull
    private static final String ARG_SEARCH_PAGE_SIZE = "searchPageSize";
    @Nullable
    private BooleanArgument allowUndelete = null;
    @Nullable
    private BooleanArgument assuredReplication = null;
    @Nullable
    private BooleanArgument authorizationIdentity = null;
    @Nullable
    private BooleanArgument clientSideSubtreeDelete = null;
    @Nullable
    private BooleanArgument continueOnError = null;
    @Nullable
    private BooleanArgument defaultAdd = null;
    @Nullable
    private BooleanArgument dryRun = null;
    @Nullable
    private BooleanArgument followReferrals = null;
    @Nullable
    private BooleanArgument generatePassword = null;
    @Nullable
    private BooleanArgument getBackendSetID = null;
    @Nullable
    private BooleanArgument getRecentLoginHistory = null;
    @Nullable
    private BooleanArgument getServerID = null;
    @Nullable
    private BooleanArgument getUserResourceLimits = null;
    @Nullable
    private BooleanArgument hardDelete = null;
    @Nullable
    private BooleanArgument ignoreNoUserModification = null;
    @Nullable
    private BooleanArgument manageDsaIT = null;
    @Nullable
    private BooleanArgument nameWithEntryUUID = null;
    @Nullable
    private BooleanArgument neverRetry = null;
    @Nullable
    private BooleanArgument noOperation = null;
    @Nullable
    private BooleanArgument passwordValidationDetails = null;
    @Nullable
    private BooleanArgument permissiveModify = null;
    @Nullable
    private BooleanArgument purgeCurrentPassword = null;
    @Nullable
    private BooleanArgument replicationRepair = null;
    @Nullable
    private BooleanArgument retireCurrentPassword = null;
    @Nullable
    private BooleanArgument retryFailedOperations = null;
    @Nullable
    private BooleanArgument softDelete = null;
    @Nullable
    private BooleanArgument stripTrailingSpaces = null;
    @Nullable
    private BooleanArgument serverSideSubtreeDelete = null;
    @Nullable
    private BooleanArgument suppressReferentialIntegrityUpdates = null;
    @Nullable
    private BooleanArgument useAdministrativeSession = null;
    @Nullable
    private BooleanArgument usePasswordPolicyControl = null;
    @Nullable
    private BooleanArgument useTransaction = null;
    @Nullable
    private BooleanArgument verbose = null;
    @Nullable
    private ControlArgument addControl = null;
    @Nullable
    private ControlArgument bindControl = null;
    @Nullable
    private ControlArgument deleteControl = null;
    @Nullable
    private ControlArgument modifyControl = null;
    @Nullable
    private ControlArgument modifyDNControl = null;
    @Nullable
    private ControlArgument operationControl = null;
    @Nullable
    private DNArgument modifyEntryWithDN = null;
    @Nullable
    private DNArgument proxyV1As = null;
    @Nullable
    private DNArgument uniquenessBaseDN = null;
    @Nullable
    private DurationArgument assuredReplicationTimeout = null;
    @Nullable
    private FileArgument encryptionPassphraseFile = null;
    @Nullable
    private FileArgument ldifFile = null;
    @Nullable
    private FileArgument modifyEntriesMatchingFiltersFromFile = null;
    @Nullable
    private FileArgument modifyEntriesWithDNsFromFile = null;
    @Nullable
    private FileArgument rejectFile = null;
    @Nullable
    private FilterArgument assertionFilter = null;
    @Nullable
    private FilterArgument modifyEntriesMatchingFilter = null;
    @Nullable
    private FilterArgument uniquenessFilter = null;
    @Nullable
    private IntegerArgument ratePerSecond = null;
    @Nullable
    private IntegerArgument searchPageSize = null;
    @Nullable
    private StringArgument assuredReplicationLocalLevel = null;
    @Nullable
    private StringArgument assuredReplicationRemoteLevel = null;
    @Nullable
    private StringArgument characterSet = null;
    @Nullable
    private StringArgument getAuthorizationEntryAttribute = null;
    @Nullable
    private StringArgument multiUpdateErrorBehavior = null;
    @Nullable
    private StringArgument operationPurpose = null;
    @Nullable
    private StringArgument passwordUpdateBehavior = null;
    @Nullable
    private StringArgument postReadAttribute = null;
    @Nullable
    private StringArgument preReadAttribute = null;
    @Nullable
    private StringArgument proxyAs = null;
    @Nullable
    private StringArgument routeToBackendSet = null;
    @Nullable
    private StringArgument routeToServer = null;
    @Nullable
    private StringArgument suppressOperationalAttributeUpdates = null;
    @Nullable
    private StringArgument uniquenessAttribute = null;
    @Nullable
    private StringArgument uniquenessMultipleAttributeBehavior = null;
    @Nullable
    private StringArgument uniquenessPostCommitValidationLevel = null;
    @Nullable
    private StringArgument uniquenessPreCommitValidationLevel = null;
    @NotNull
    private final AtomicBoolean rejectWritten;
    @NotNull
    private final InputStream in;
    @NotNull
    private final List<RouteToBackendSetRequestControl> routeToBackendSetRequestControls = new ArrayList<RouteToBackendSetRequestControl>(10);

    public static void main(@NotNull String ... args2) {
        ResultCode resultCode = LDAPModify.main(System.in, System.out, System.err, args2);
        if (resultCode != ResultCode.SUCCESS) {
            System.exit(Math.min(resultCode.intValue(), 255));
        }
    }

    @NotNull
    public static ResultCode main(@Nullable InputStream in, @Nullable OutputStream out, @Nullable OutputStream err, @NotNull String ... args2) {
        LDAPModify tool = new LDAPModify(in, out, err);
        return tool.runTool(args2);
    }

    public LDAPModify(@Nullable OutputStream out, @Nullable OutputStream err) {
        this(null, out, err);
    }

    public LDAPModify(@Nullable InputStream in, @Nullable OutputStream out, @Nullable OutputStream err) {
        super(out, err);
        this.in = in == null ? new ByteArrayInputStream(StaticUtils.NO_BYTES) : in;
        this.rejectWritten = new AtomicBoolean(false);
    }

    @Override
    @NotNull
    public String getToolName() {
        return "ldapmodify";
    }

    @Override
    @NotNull
    public String getToolDescription() {
        return ToolMessages.INFO_LDAPMODIFY_TOOL_DESCRIPTION.get(ARG_LDIF_FILE);
    }

    @Override
    @NotNull
    public String getToolVersion() {
        return "6.0.3";
    }

    @Override
    public boolean supportsInteractiveMode() {
        return true;
    }

    @Override
    public boolean defaultsToInteractiveMode() {
        return true;
    }

    @Override
    public boolean supportsPropertiesFile() {
        return true;
    }

    @Override
    public boolean supportsOutputFile() {
        return true;
    }

    @Override
    protected boolean defaultToPromptForBindPassword() {
        return true;
    }

    @Override
    protected boolean includeAlternateLongIdentifiers() {
        return true;
    }

    @Override
    protected boolean supportsSSLDebugging() {
        return true;
    }

    @Override
    protected boolean logToolInvocationByDefault() {
        return true;
    }

    @Override
    public void addNonLDAPArguments(@NotNull ArgumentParser parser) throws ArgumentException {
        this.ldifFile = new FileArgument(Character.valueOf('f'), ARG_LDIF_FILE, false, -1, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_LDIF_FILE.get(), true, true, true, false);
        this.ldifFile.addLongIdentifier("filename", true);
        this.ldifFile.addLongIdentifier("ldif-file", true);
        this.ldifFile.addLongIdentifier("file-name", true);
        this.ldifFile.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.ldifFile);
        this.encryptionPassphraseFile = new FileArgument(null, "encryptionPassphraseFile", false, 1, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ENCRYPTION_PW_FILE.get(), true, true, true, false);
        this.encryptionPassphraseFile.addLongIdentifier("encryption-passphrase-file", true);
        this.encryptionPassphraseFile.addLongIdentifier("encryptionPasswordFile", true);
        this.encryptionPassphraseFile.addLongIdentifier("encryption-password-file", true);
        this.encryptionPassphraseFile.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.encryptionPassphraseFile);
        this.characterSet = new StringArgument(Character.valueOf('i'), "characterSet", false, 1, ToolMessages.INFO_LDAPMODIFY_PLACEHOLDER_CHARSET.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_CHARACTER_SET.get(), "UTF-8");
        this.characterSet.addLongIdentifier("encoding", true);
        this.characterSet.addLongIdentifier("character-set", true);
        this.characterSet.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.characterSet);
        this.rejectFile = new FileArgument(Character.valueOf('R'), "rejectFile", false, 1, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_REJECT_FILE.get(), false, true, true, false);
        this.rejectFile.addLongIdentifier("reject-file", true);
        this.rejectFile.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.rejectFile);
        this.verbose = new BooleanArgument(Character.valueOf('v'), "verbose", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_VERBOSE.get());
        this.verbose.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.verbose);
        this.modifyEntriesMatchingFilter = new FilterArgument(null, "modifyEntriesMatchingFilter", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_MODIFY_ENTRIES_MATCHING_FILTER.get(ARG_SEARCH_PAGE_SIZE));
        this.modifyEntriesMatchingFilter.addLongIdentifier("modify-entries-matching-filter", true);
        this.modifyEntriesMatchingFilter.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.modifyEntriesMatchingFilter);
        this.modifyEntriesMatchingFiltersFromFile = new FileArgument(null, "modifyEntriesMatchingFiltersFromFile", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_MODIFY_FILTER_FILE.get(ARG_SEARCH_PAGE_SIZE), true, false, true, false);
        this.modifyEntriesMatchingFiltersFromFile.addLongIdentifier("modify-entries-matching-filters-from-file", true);
        this.modifyEntriesMatchingFiltersFromFile.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.modifyEntriesMatchingFiltersFromFile);
        this.modifyEntryWithDN = new DNArgument(null, "modifyEntryWithDN", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_MODIFY_ENTRY_DN.get());
        this.modifyEntryWithDN.addLongIdentifier("modify-entry-with-dn", true);
        this.modifyEntryWithDN.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.modifyEntryWithDN);
        this.modifyEntriesWithDNsFromFile = new FileArgument(null, "modifyEntriesWithDNsFromFile", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_MODIFY_DN_FILE.get(), true, false, true, false);
        this.modifyEntriesWithDNsFromFile.addLongIdentifier("modify-entries-with-dns-from-file", true);
        this.modifyEntriesWithDNsFromFile.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.modifyEntriesWithDNsFromFile);
        this.searchPageSize = new IntegerArgument(null, ARG_SEARCH_PAGE_SIZE, false, 1, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_SEARCH_PAGE_SIZE.get(this.modifyEntriesMatchingFilter.getIdentifierString(), this.modifyEntriesMatchingFiltersFromFile.getIdentifierString()), 1, Integer.MAX_VALUE);
        this.searchPageSize.addLongIdentifier("search-page-size", true);
        this.searchPageSize.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.searchPageSize);
        this.retryFailedOperations = new BooleanArgument(null, "retryFailedOperations", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_RETRY_FAILED_OPERATIONS.get());
        this.retryFailedOperations.addLongIdentifier("retry-failed-operations", true);
        this.retryFailedOperations.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        this.retryFailedOperations.setHidden(true);
        parser.addArgument(this.retryFailedOperations);
        this.neverRetry = new BooleanArgument(null, "neverRetry", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESC_NEVER_RETRY.get());
        this.neverRetry.addLongIdentifier("never-retry", true);
        this.neverRetry.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        parser.addArgument(this.neverRetry);
        this.dryRun = new BooleanArgument(Character.valueOf('n'), "dryRun", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_DRY_RUN.get());
        this.dryRun.addLongIdentifier("dry-run", true);
        this.dryRun.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        parser.addArgument(this.dryRun);
        this.defaultAdd = new BooleanArgument(Character.valueOf('a'), "defaultAdd", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_DEFAULT_ADD.get());
        this.defaultAdd.addLongIdentifier("default-add", true);
        this.defaultAdd.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        parser.addArgument(this.defaultAdd);
        this.continueOnError = new BooleanArgument(Character.valueOf('c'), "continueOnError", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_CONTINUE_ON_ERROR.get());
        this.continueOnError.addLongIdentifier("continue-on-error", true);
        this.continueOnError.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        parser.addArgument(this.continueOnError);
        this.stripTrailingSpaces = new BooleanArgument(null, "stripTrailingSpaces", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_STRIP_TRAILING_SPACES.get());
        this.stripTrailingSpaces.addLongIdentifier("strip-trailing-spaces", true);
        this.stripTrailingSpaces.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        parser.addArgument(this.stripTrailingSpaces);
        this.followReferrals = new BooleanArgument(null, "followReferrals", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_FOLLOW_REFERRALS.get());
        this.followReferrals.addLongIdentifier("follow-referrals", true);
        this.followReferrals.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        parser.addArgument(this.followReferrals);
        this.proxyAs = new StringArgument(Character.valueOf('Y'), "proxyAs", false, 1, ToolMessages.INFO_PLACEHOLDER_AUTHZID.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_PROXY_AS.get());
        this.proxyAs.addLongIdentifier("proxyV2As", true);
        this.proxyAs.addLongIdentifier("proxy-as", true);
        this.proxyAs.addLongIdentifier("proxy-v2-as", true);
        this.proxyAs.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.proxyAs);
        this.proxyV1As = new DNArgument(null, "proxyV1As", false, 1, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_PROXY_V1_AS.get());
        this.proxyV1As.addLongIdentifier("proxy-v1-as", true);
        this.proxyV1As.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.proxyV1As);
        this.useAdministrativeSession = new BooleanArgument(null, "useAdministrativeSession", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_USE_ADMIN_SESSION.get());
        this.useAdministrativeSession.addLongIdentifier("use-administrative-session", true);
        this.useAdministrativeSession.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        parser.addArgument(this.useAdministrativeSession);
        this.operationPurpose = new StringArgument(null, "operationPurpose", false, 1, ToolMessages.INFO_PLACEHOLDER_PURPOSE.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_OPERATION_PURPOSE.get());
        this.operationPurpose.addLongIdentifier("operation-purpose", true);
        this.operationPurpose.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.operationPurpose);
        this.manageDsaIT = new BooleanArgument(null, "useManageDsaIT", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_MANAGE_DSA_IT.get());
        this.manageDsaIT.addLongIdentifier("manageDsaIT", true);
        this.manageDsaIT.addLongIdentifier("use-manage-dsa-it", true);
        this.manageDsaIT.addLongIdentifier("manage-dsa-it", true);
        this.manageDsaIT.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.manageDsaIT);
        this.useTransaction = new BooleanArgument(null, "useTransaction", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_USE_TRANSACTION.get());
        this.useTransaction.addLongIdentifier("use-transaction", true);
        this.useTransaction.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        parser.addArgument(this.useTransaction);
        Set<String> multiUpdateErrorBehaviorAllowedValues = StaticUtils.setOf("atomic", "abort-on-error", "continue-on-error");
        this.multiUpdateErrorBehavior = new StringArgument(null, "multiUpdateErrorBehavior", false, 1, "{atomic|abort-on-error|continue-on-error}", ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_MULTI_UPDATE_ERROR_BEHAVIOR.get(), multiUpdateErrorBehaviorAllowedValues);
        this.multiUpdateErrorBehavior.addLongIdentifier("multi-update-error-behavior", true);
        this.multiUpdateErrorBehavior.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        parser.addArgument(this.multiUpdateErrorBehavior);
        this.assertionFilter = new FilterArgument(null, "assertionFilter", false, 1, ToolMessages.INFO_PLACEHOLDER_FILTER.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ASSERTION_FILTER.get());
        this.assertionFilter.addLongIdentifier("assertion-filter", true);
        this.assertionFilter.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.assertionFilter);
        this.authorizationIdentity = new BooleanArgument(Character.valueOf('E'), "authorizationIdentity", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_AUTHZ_IDENTITY.get());
        this.authorizationIdentity.addLongIdentifier("reportAuthzID", true);
        this.authorizationIdentity.addLongIdentifier("authorization-identity", true);
        this.authorizationIdentity.addLongIdentifier("report-authzID", true);
        this.authorizationIdentity.addLongIdentifier("report-authz-id", true);
        this.authorizationIdentity.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.authorizationIdentity);
        this.generatePassword = new BooleanArgument(null, "generatePassword", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_GENERATE_PASSWORD.get());
        this.generatePassword.addLongIdentifier("generatePW", true);
        this.generatePassword.addLongIdentifier("generate-password", true);
        this.generatePassword.addLongIdentifier("generate-pw", true);
        this.generatePassword.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.generatePassword);
        this.getAuthorizationEntryAttribute = new StringArgument(null, "getAuthorizationEntryAttribute", false, 0, ToolMessages.INFO_PLACEHOLDER_ATTR.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_GET_AUTHZ_ENTRY_ATTR.get());
        this.getAuthorizationEntryAttribute.addLongIdentifier("get-authorization-entry-attribute", true);
        this.getAuthorizationEntryAttribute.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.getAuthorizationEntryAttribute);
        this.getBackendSetID = new BooleanArgument(null, "getBackendSetID", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_GET_BACKEND_SET_ID.get());
        this.getBackendSetID.addLongIdentifier("get-backend-set-id", true);
        this.getBackendSetID.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.getBackendSetID);
        this.getRecentLoginHistory = new BooleanArgument(null, "getRecentLoginHistory", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_GET_RECENT_LOGIN_HISTORY.get());
        this.getRecentLoginHistory.addLongIdentifier("get-recent-login-history", true);
        this.getRecentLoginHistory.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.getRecentLoginHistory);
        this.getServerID = new BooleanArgument(null, "getServerID", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_GET_SERVER_ID.get());
        this.getServerID.addLongIdentifier("get-server-id", true);
        this.getServerID.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.getServerID);
        this.getUserResourceLimits = new BooleanArgument(null, "getUserResourceLimits", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_GET_USER_RESOURCE_LIMITS.get());
        this.getUserResourceLimits.addLongIdentifier("get-user-resource-limits", true);
        this.getUserResourceLimits.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.getUserResourceLimits);
        this.ignoreNoUserModification = new BooleanArgument(null, "ignoreNoUserModification", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_IGNORE_NO_USER_MOD.get());
        this.ignoreNoUserModification.addLongIdentifier("ignore-no-user-modification", true);
        this.ignoreNoUserModification.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.ignoreNoUserModification);
        this.preReadAttribute = new StringArgument(null, "preReadAttribute", false, -1, ToolMessages.INFO_PLACEHOLDER_ATTR.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_PRE_READ_ATTRIBUTE.get());
        this.preReadAttribute.addLongIdentifier("preReadAttributes", true);
        this.preReadAttribute.addLongIdentifier("pre-read-attribute", true);
        this.preReadAttribute.addLongIdentifier("pre-read-attributes", true);
        this.preReadAttribute.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.preReadAttribute);
        this.postReadAttribute = new StringArgument(null, "postReadAttribute", false, -1, ToolMessages.INFO_PLACEHOLDER_ATTR.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_POST_READ_ATTRIBUTE.get());
        this.postReadAttribute.addLongIdentifier("postReadAttributes", true);
        this.postReadAttribute.addLongIdentifier("post-read-attribute", true);
        this.postReadAttribute.addLongIdentifier("post-read-attributes", true);
        this.postReadAttribute.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.postReadAttribute);
        this.routeToBackendSet = new StringArgument(null, "routeToBackendSet", false, 0, ToolMessages.INFO_LDAPMODIFY_ARG_PLACEHOLDER_ROUTE_TO_BACKEND_SET.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ROUTE_TO_BACKEND_SET.get());
        this.routeToBackendSet.addLongIdentifier("route-to-backend-set", true);
        this.routeToBackendSet.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.routeToBackendSet);
        this.routeToServer = new StringArgument(null, "routeToServer", false, 1, ToolMessages.INFO_LDAPMODIFY_ARG_PLACEHOLDER_ROUTE_TO_SERVER.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ROUTE_TO_SERVER.get());
        this.routeToServer.addLongIdentifier("route-to-server", true);
        this.routeToServer.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.routeToServer);
        this.assuredReplication = new BooleanArgument(null, "useAssuredReplication", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ASSURED_REPLICATION.get(ARG_ASSURED_REPLICATION_LOCAL_LEVEL, ARG_ASSURED_REPLICATION_REMOTE_LEVEL, ARG_ASSURED_REPLICATION_TIMEOUT));
        this.assuredReplication.addLongIdentifier("assuredReplication", true);
        this.assuredReplication.addLongIdentifier("use-assured-replication", true);
        this.assuredReplication.addLongIdentifier("assured-replication", true);
        this.assuredReplication.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.assuredReplication);
        Set<String> assuredReplicationLocalLevelAllowedValues = StaticUtils.setOf("none", "received-any-server", "processed-all-servers");
        this.assuredReplicationLocalLevel = new StringArgument(null, ARG_ASSURED_REPLICATION_LOCAL_LEVEL, false, 1, ToolMessages.INFO_PLACEHOLDER_LEVEL.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ASSURED_REPL_LOCAL_LEVEL.get(this.assuredReplication.getIdentifierString()), assuredReplicationLocalLevelAllowedValues);
        this.assuredReplicationLocalLevel.addLongIdentifier("assured-replication-local-level", true);
        this.assuredReplicationLocalLevel.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.assuredReplicationLocalLevel);
        Set<String> assuredReplicationRemoteLevelAllowedValues = StaticUtils.setOf("none", "received-any-remote-location", "received-all-remote-locations", "processed-all-remote-servers");
        this.assuredReplicationRemoteLevel = new StringArgument(null, ARG_ASSURED_REPLICATION_REMOTE_LEVEL, false, 1, ToolMessages.INFO_PLACEHOLDER_LEVEL.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ASSURED_REPL_REMOTE_LEVEL.get(this.assuredReplication.getIdentifierString()), assuredReplicationRemoteLevelAllowedValues);
        this.assuredReplicationRemoteLevel.addLongIdentifier("assured-replication-remote-level", true);
        this.assuredReplicationRemoteLevel.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.assuredReplicationRemoteLevel);
        this.assuredReplicationTimeout = new DurationArgument(null, ARG_ASSURED_REPLICATION_TIMEOUT, false, ToolMessages.INFO_PLACEHOLDER_TIMEOUT.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ASSURED_REPL_TIMEOUT.get(this.assuredReplication.getIdentifierString()));
        this.assuredReplicationTimeout.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.assuredReplicationTimeout);
        this.replicationRepair = new BooleanArgument(null, "replicationRepair", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_REPLICATION_REPAIR.get());
        this.replicationRepair.addLongIdentifier("replication-repair", true);
        this.replicationRepair.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.replicationRepair);
        this.nameWithEntryUUID = new BooleanArgument(null, "nameWithEntryUUID", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_NAME_WITH_ENTRY_UUID.get());
        this.nameWithEntryUUID.addLongIdentifier("name-with-entryUUID", true);
        this.nameWithEntryUUID.addLongIdentifier("name-with-entry-uuid", true);
        this.nameWithEntryUUID.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.nameWithEntryUUID);
        this.noOperation = new BooleanArgument(null, "noOperation", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_NO_OPERATION.get());
        this.noOperation.addLongIdentifier("noOp", true);
        this.noOperation.addLongIdentifier("no-operation", true);
        this.noOperation.addLongIdentifier("no-op", true);
        this.noOperation.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.noOperation);
        this.passwordUpdateBehavior = new StringArgument(null, "passwordUpdateBehavior", false, 0, ToolMessages.INFO_LDAPMODIFY_PLACEHOLDER_NAME_EQUALS_VALUE.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_PW_UPDATE_BEHAVIOR.get());
        this.passwordUpdateBehavior.addLongIdentifier("password-update-behavior", true);
        this.passwordUpdateBehavior.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.passwordUpdateBehavior);
        this.passwordValidationDetails = new BooleanArgument(null, "getPasswordValidationDetails", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_PASSWORD_VALIDATION_DETAILS.get(ATTR_USER_PASSWORD, ATTR_AUTH_PASSWORD));
        this.passwordValidationDetails.addLongIdentifier("passwordValidationDetails", true);
        this.passwordValidationDetails.addLongIdentifier("get-password-validation-details", true);
        this.passwordValidationDetails.addLongIdentifier("password-validation-details", true);
        this.passwordValidationDetails.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.passwordValidationDetails);
        this.permissiveModify = new BooleanArgument(null, "permissiveModify", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_PERMISSIVE_MODIFY.get());
        this.permissiveModify.addLongIdentifier("permissive-modify", true);
        this.permissiveModify.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.permissiveModify);
        this.clientSideSubtreeDelete = new BooleanArgument(null, "clientSideSubtreeDelete", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_CLIENT_SIDE_SUBTREE_DELETE.get());
        this.clientSideSubtreeDelete.addLongIdentifier("client-side-subtree-delete", true);
        this.clientSideSubtreeDelete.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.clientSideSubtreeDelete);
        this.serverSideSubtreeDelete = new BooleanArgument(null, "serverSideSubtreeDelete", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_SERVER_SIDE_SUBTREE_DELETE.get());
        this.serverSideSubtreeDelete.addLongIdentifier("server-side-subtree-delete", true);
        this.serverSideSubtreeDelete.addLongIdentifier("subtreeDelete", true);
        this.serverSideSubtreeDelete.addLongIdentifier("subtree-delete", true);
        this.serverSideSubtreeDelete.addLongIdentifier("subtreeDeleteControl", true);
        this.serverSideSubtreeDelete.addLongIdentifier("subtree-delete-control", true);
        this.serverSideSubtreeDelete.addLongIdentifier("useSubtreeDeleteControl", true);
        this.serverSideSubtreeDelete.addLongIdentifier("use-subtree-delete-control", true);
        this.serverSideSubtreeDelete.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.serverSideSubtreeDelete);
        this.softDelete = new BooleanArgument(Character.valueOf('s'), "softDelete", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_SOFT_DELETE.get());
        this.softDelete.addLongIdentifier("useSoftDelete", true);
        this.softDelete.addLongIdentifier("soft-delete", true);
        this.softDelete.addLongIdentifier("use-soft-delete", true);
        this.softDelete.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.softDelete);
        this.hardDelete = new BooleanArgument(null, "hardDelete", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_HARD_DELETE.get());
        this.hardDelete.addLongIdentifier("hard-delete", true);
        this.hardDelete.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.hardDelete);
        this.allowUndelete = new BooleanArgument(null, "allowUndelete", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ALLOW_UNDELETE.get(ATTR_UNDELETE_FROM_DN));
        this.allowUndelete.addLongIdentifier("allow-undelete", true);
        this.allowUndelete.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.allowUndelete);
        this.retireCurrentPassword = new BooleanArgument(null, "retireCurrentPassword", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_RETIRE_CURRENT_PASSWORD.get(ATTR_USER_PASSWORD, ATTR_AUTH_PASSWORD));
        this.retireCurrentPassword.addLongIdentifier("retire-current-password", true);
        this.retireCurrentPassword.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.retireCurrentPassword);
        this.purgeCurrentPassword = new BooleanArgument(null, "purgeCurrentPassword", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_PURGE_CURRENT_PASSWORD.get(ATTR_USER_PASSWORD, ATTR_AUTH_PASSWORD));
        this.purgeCurrentPassword.addLongIdentifier("purge-current-password", true);
        this.purgeCurrentPassword.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.purgeCurrentPassword);
        Set<String> suppressOperationalAttributeUpdatesAllowedValues = StaticUtils.setOf("last-access-time", "last-login-time", "last-login-ip", "lastmod");
        this.suppressOperationalAttributeUpdates = new StringArgument(null, "suppressOperationalAttributeUpdates", false, -1, ToolMessages.INFO_PLACEHOLDER_ATTR.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_SUPPRESS_OP_ATTR_UPDATES.get(), suppressOperationalAttributeUpdatesAllowedValues);
        this.suppressOperationalAttributeUpdates.addLongIdentifier("suppress-operational-attribute-updates", true);
        this.suppressOperationalAttributeUpdates.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.suppressOperationalAttributeUpdates);
        this.suppressReferentialIntegrityUpdates = new BooleanArgument(null, "suppressReferentialIntegrityUpdates", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_SUPPRESS_REFERINT_UPDATES.get());
        this.suppressReferentialIntegrityUpdates.addLongIdentifier("suppress-referential-integrity-updates", true);
        this.suppressReferentialIntegrityUpdates.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.suppressReferentialIntegrityUpdates);
        this.usePasswordPolicyControl = new BooleanArgument(null, "usePasswordPolicyControl", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_PASSWORD_POLICY.get());
        this.usePasswordPolicyControl.addLongIdentifier("use-password-policy-control", true);
        this.usePasswordPolicyControl.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.usePasswordPolicyControl);
        this.uniquenessAttribute = new StringArgument(null, "uniquenessAttribute", false, 0, ToolMessages.INFO_PLACEHOLDER_ATTR.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_UNIQUE_ATTR.get());
        this.uniquenessAttribute.addLongIdentifier("uniquenessAttributeType", true);
        this.uniquenessAttribute.addLongIdentifier("uniqueAttribute", true);
        this.uniquenessAttribute.addLongIdentifier("uniqueAttributeType", true);
        this.uniquenessAttribute.addLongIdentifier("uniqueness-attribute", true);
        this.uniquenessAttribute.addLongIdentifier("uniqueness-attribute-type", true);
        this.uniquenessAttribute.addLongIdentifier("unique-attribute", true);
        this.uniquenessAttribute.addLongIdentifier("unique-attribute-type", true);
        this.uniquenessAttribute.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.uniquenessAttribute);
        this.uniquenessFilter = new FilterArgument(null, "uniquenessFilter", false, 1, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_UNIQUE_FILTER.get());
        this.uniquenessFilter.addLongIdentifier("uniqueness-filter", true);
        this.uniquenessFilter.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.uniquenessFilter);
        this.uniquenessBaseDN = new DNArgument(null, "uniquenessBaseDN", false, 1, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_UNIQUE_BASE_DN.get());
        this.uniquenessBaseDN.addLongIdentifier("uniqueness-base-dn", true);
        this.uniquenessBaseDN.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.uniquenessBaseDN);
        parser.addDependentArgumentSet(this.uniquenessBaseDN, this.uniquenessAttribute, this.uniquenessFilter);
        Set<String> mabValues = StaticUtils.setOf("unique-within-each-attribute", "unique-across-all-attributes-including-in-same-entry", "unique-across-all-attributes-except-in-same-entry", "unique-in-combination");
        this.uniquenessMultipleAttributeBehavior = new StringArgument(null, "uniquenessMultipleAttributeBehavior", false, 1, ToolMessages.INFO_LDAPMODIFY_PLACEHOLDER_BEHAVIOR.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_UNIQUE_MULTIPLE_ATTRIBUTE_BEHAVIOR.get(), mabValues);
        this.uniquenessMultipleAttributeBehavior.addLongIdentifier("uniqueness-multiple-attribute-behavior", true);
        this.uniquenessMultipleAttributeBehavior.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.uniquenessMultipleAttributeBehavior);
        parser.addDependentArgumentSet(this.uniquenessMultipleAttributeBehavior, this.uniquenessAttribute, new Argument[0]);
        Set<String> vlValues = StaticUtils.setOf("none", "all-subtree-views", "all-backend-sets", "all-available-backend-servers");
        this.uniquenessPreCommitValidationLevel = new StringArgument(null, "uniquenessPreCommitValidationLevel", false, 1, ToolMessages.INFO_LDAPMODIFY_PLACEHOLDER_LEVEL.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_UNIQUE_PRE_COMMIT_LEVEL.get(), vlValues);
        this.uniquenessPreCommitValidationLevel.addLongIdentifier("uniqueness-pre-commit-validation-level", true);
        this.uniquenessPreCommitValidationLevel.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.uniquenessPreCommitValidationLevel);
        parser.addDependentArgumentSet(this.uniquenessPreCommitValidationLevel, this.uniquenessAttribute, this.uniquenessFilter);
        this.uniquenessPostCommitValidationLevel = new StringArgument(null, "uniquenessPostCommitValidationLevel", false, 1, ToolMessages.INFO_LDAPMODIFY_PLACEHOLDER_LEVEL.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_UNIQUE_POST_COMMIT_LEVEL.get(), vlValues);
        this.uniquenessPostCommitValidationLevel.addLongIdentifier("uniqueness-post-commit-validation-level", true);
        this.uniquenessPostCommitValidationLevel.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.uniquenessPostCommitValidationLevel);
        parser.addDependentArgumentSet(this.uniquenessPostCommitValidationLevel, this.uniquenessAttribute, this.uniquenessFilter);
        this.operationControl = new ControlArgument(Character.valueOf('J'), "control", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_OP_CONTROL.get());
        this.operationControl.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.operationControl);
        this.addControl = new ControlArgument(null, "addControl", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_ADD_CONTROL.get());
        this.addControl.addLongIdentifier("add-control", true);
        this.addControl.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.addControl);
        this.bindControl = new ControlArgument(null, "bindControl", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_BIND_CONTROL.get());
        this.bindControl.addLongIdentifier("bind-control", true);
        this.bindControl.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.bindControl);
        this.deleteControl = new ControlArgument(null, "deleteControl", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_DELETE_CONTROL.get());
        this.deleteControl.addLongIdentifier("delete-control", true);
        this.deleteControl.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.deleteControl);
        this.modifyControl = new ControlArgument(null, "modifyControl", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_MODIFY_CONTROL.get());
        this.modifyControl.addLongIdentifier("modify-control", true);
        this.modifyControl.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.modifyControl);
        this.modifyDNControl = new ControlArgument(null, "modifyDNControl", false, 0, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_MODIFY_DN_CONTROL.get());
        this.modifyDNControl.addLongIdentifier("modify-dn-control", true);
        this.modifyDNControl.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_CONTROLS.get());
        parser.addArgument(this.modifyDNControl);
        this.ratePerSecond = new IntegerArgument(Character.valueOf('r'), "ratePerSecond", false, 1, ToolMessages.INFO_PLACEHOLDER_NUM.get(), ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_RATE_PER_SECOND.get(), 1, Integer.MAX_VALUE);
        this.ratePerSecond.addLongIdentifier("rate-per-second", true);
        this.ratePerSecond.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_OPS.get());
        parser.addArgument(this.ratePerSecond);
        BooleanArgument scriptFriendly = new BooleanArgument(null, "scriptFriendly", 1, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_SCRIPT_FRIENDLY.get());
        scriptFriendly.addLongIdentifier("script-friendly", true);
        scriptFriendly.setArgumentGroupName(ToolMessages.INFO_LDAPMODIFY_ARG_GROUP_DATA.get());
        scriptFriendly.setHidden(true);
        parser.addArgument(scriptFriendly);
        IntegerArgument ldapVersion = new IntegerArgument(Character.valueOf('V'), "ldapVersion", false, 1, null, ToolMessages.INFO_LDAPMODIFY_ARG_DESCRIPTION_LDAP_VERSION.get());
        ldapVersion.addLongIdentifier("ldap-version", true);
        ldapVersion.setHidden(true);
        parser.addArgument(ldapVersion);
        parser.addDependentArgumentSet(this.assuredReplicationLocalLevel, this.assuredReplication, new Argument[0]);
        parser.addDependentArgumentSet(this.assuredReplicationRemoteLevel, this.assuredReplication, new Argument[0]);
        parser.addDependentArgumentSet(this.assuredReplicationTimeout, this.assuredReplication, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.multiUpdateErrorBehavior, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.rejectFile, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.retryFailedOperations, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.continueOnError, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.dryRun, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.followReferrals, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.nameWithEntryUUID, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.noOperation, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.modifyEntriesMatchingFilter, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.modifyEntriesMatchingFiltersFromFile, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.modifyEntryWithDN, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.modifyEntriesWithDNsFromFile, new Argument[0]);
        parser.addExclusiveArgumentSet(this.useTransaction, this.clientSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.ratePerSecond, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.rejectFile, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.retryFailedOperations, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.continueOnError, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.dryRun, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.followReferrals, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.nameWithEntryUUID, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.noOperation, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.modifyEntriesMatchingFilter, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.modifyEntriesMatchingFiltersFromFile, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.modifyEntryWithDN, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.modifyEntriesWithDNsFromFile, new Argument[0]);
        parser.addExclusiveArgumentSet(this.multiUpdateErrorBehavior, this.clientSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.clientSideSubtreeDelete, this.serverSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.softDelete, this.hardDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.softDelete, this.clientSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.softDelete, this.serverSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.clientSideSubtreeDelete, this.followReferrals, new Argument[0]);
        parser.addExclusiveArgumentSet(this.clientSideSubtreeDelete, this.preReadAttribute, new Argument[0]);
        parser.addExclusiveArgumentSet(this.clientSideSubtreeDelete, this.getBackendSetID, new Argument[0]);
        parser.addExclusiveArgumentSet(this.clientSideSubtreeDelete, this.getServerID, new Argument[0]);
        parser.addExclusiveArgumentSet(this.clientSideSubtreeDelete, this.noOperation, new Argument[0]);
        parser.addExclusiveArgumentSet(this.clientSideSubtreeDelete, this.dryRun, new Argument[0]);
        parser.addExclusiveArgumentSet(this.retireCurrentPassword, this.purgeCurrentPassword, new Argument[0]);
        parser.addExclusiveArgumentSet(this.followReferrals, this.manageDsaIT, new Argument[0]);
        parser.addExclusiveArgumentSet(this.proxyAs, this.proxyV1As, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.allowUndelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.defaultAdd, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.dryRun, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.hardDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.ignoreNoUserModification, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.nameWithEntryUUID, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.softDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.clientSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.serverSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.suppressReferentialIntegrityUpdates, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.addControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.deleteControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFilter, this.modifyDNControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.allowUndelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.defaultAdd, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.dryRun, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.hardDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.ignoreNoUserModification, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.nameWithEntryUUID, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.softDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.clientSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.serverSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.suppressReferentialIntegrityUpdates, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.addControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.deleteControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesMatchingFiltersFromFile, this.modifyDNControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.allowUndelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.defaultAdd, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.dryRun, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.hardDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.ignoreNoUserModification, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.nameWithEntryUUID, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.softDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.clientSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.serverSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.suppressReferentialIntegrityUpdates, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.addControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.deleteControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntryWithDN, this.modifyDNControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.allowUndelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.defaultAdd, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.dryRun, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.hardDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.ignoreNoUserModification, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.nameWithEntryUUID, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.softDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.clientSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.serverSideSubtreeDelete, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.suppressReferentialIntegrityUpdates, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.addControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.deleteControl, new Argument[0]);
        parser.addExclusiveArgumentSet(this.modifyEntriesWithDNsFromFile, this.modifyDNControl, new Argument[0]);
    }

    @Override
    public void doExtendedNonLDAPArgumentValidation() throws ArgumentException {
        if (this.routeToBackendSet.isPresent()) {
            List<String> values2 = this.routeToBackendSet.getValues();
            LinkedHashMap<String, ArrayList<String>> idsByRP = new LinkedHashMap<String, ArrayList<String>>(StaticUtils.computeMapCapacity(values2.size()));
            for (String string : values2) {
                int colonPos = string.indexOf(58);
                if (colonPos <= 0) {
                    throw new ArgumentException(ToolMessages.ERR_LDAPMODIFY_ROUTE_TO_BACKEND_SET_INVALID_FORMAT.get(string, this.routeToBackendSet.getIdentifierString()));
                }
                String rpID = string.substring(0, colonPos);
                String bsID = string.substring(colonPos + 1);
                ArrayList<String> idsForRP = (ArrayList<String>)idsByRP.get(rpID);
                if (idsForRP == null) {
                    idsForRP = new ArrayList<String>(values2.size());
                    idsByRP.put(rpID, idsForRP);
                }
                idsForRP.add(bsID);
            }
            for (Map.Entry entry : idsByRP.entrySet()) {
                String rpID = (String)entry.getKey();
                List bsIDs = (List)entry.getValue();
                this.routeToBackendSetRequestControls.add(RouteToBackendSetRequestControl.createAbsoluteRoutingRequest(true, rpID, bsIDs));
            }
        }
    }

    @Override
    @NotNull
    protected List<Control> getBindControls() {
        ArrayList<Control> bindControls = new ArrayList<Control>(10);
        if (this.bindControl.isPresent()) {
            bindControls.addAll(this.bindControl.getValues());
        }
        if (this.authorizationIdentity.isPresent()) {
            bindControls.add(new AuthorizationIdentityRequestControl(false));
        }
        if (this.getAuthorizationEntryAttribute.isPresent()) {
            bindControls.add(new GetAuthorizationEntryRequestControl(true, true, this.getAuthorizationEntryAttribute.getValues()));
        }
        if (this.getRecentLoginHistory.isPresent()) {
            bindControls.add(new GetRecentLoginHistoryRequestControl());
        }
        if (this.getUserResourceLimits.isPresent()) {
            bindControls.add(new GetUserResourceLimitsRequestControl());
        }
        if (this.usePasswordPolicyControl.isPresent()) {
            bindControls.add(new PasswordPolicyRequestControl());
        }
        if (this.suppressOperationalAttributeUpdates.isPresent()) {
            EnumSet<SuppressType> suppressTypes = EnumSet.noneOf(SuppressType.class);
            for (String s : this.suppressOperationalAttributeUpdates.getValues()) {
                if (s.equalsIgnoreCase("last-access-time")) {
                    suppressTypes.add(SuppressType.LAST_ACCESS_TIME);
                    continue;
                }
                if (s.equalsIgnoreCase("last-login-time")) {
                    suppressTypes.add(SuppressType.LAST_LOGIN_TIME);
                    continue;
                }
                if (!s.equalsIgnoreCase("last-login-ip")) continue;
                suppressTypes.add(SuppressType.LAST_LOGIN_IP);
            }
            bindControls.add(new SuppressOperationalAttributeUpdateRequestControl(suppressTypes));
        }
        return bindControls;
    }

    @Override
    protected boolean supportsMultipleServers() {
        return true;
    }

    @Override
    @NotNull
    public LDAPConnectionOptions getConnectionOptions() {
        LDAPConnectionOptions options = new LDAPConnectionOptions();
        options.setUseSynchronousMode(true);
        options.setFollowReferrals(this.followReferrals.isPresent());
        options.setUnsolicitedNotificationHandler(this);
        options.setResponseTimeoutMillis(0L);
        return options;
    }

    /*
     * Exception decompiling
     */
    @Override
    @NotNull
    public ResultCode doToolProcessing() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [164[UNCONDITIONALDOLOOP]], but top level block is 34[TRYBLOCK]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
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

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @NotNull
    private ResultCode handleModifyMatchingFilter(@NotNull LDAPConnectionPool connectionPool, @NotNull LDIFChangeRecord changeRecord, @NotNull String argIdentifierString, @NotNull Filter filter, @NotNull List<Control> searchControls, @NotNull List<Control> modifyControls, @Nullable FixedRateBarrier rateLimiter, @Nullable LDIFWriter rejectWriter) {
        SearchResult searchResult;
        ResultCode resultCode;
        long entriesProcessed;
        LDIFModifyChangeRecord modifyChangeRecord;
        block35: {
            if (!(changeRecord instanceof LDIFModifyChangeRecord)) {
                this.writeRejectedChange(rejectWriter, ToolMessages.ERR_LDAPMODIFY_NON_MODIFY_WITH_BULK.get(argIdentifierString), changeRecord);
                return ResultCode.PARAM_ERROR;
            }
            modifyChangeRecord = (LDIFModifyChangeRecord)changeRecord;
            HashSet<DN> processedDNs = new HashSet<DN>(StaticUtils.computeMapCapacity(100));
            ASN1OctetString pagedResultsCookie = null;
            entriesProcessed = 0L;
            resultCode = ResultCode.SUCCESS;
            while (true) {
                SimplePagedResultsControl responseControl;
                LDAPModifySearchListener listener;
                block34: {
                    LDAPConnection connection;
                    listener = new LDAPModifySearchListener(this, modifyChangeRecord, filter, modifyControls, connectionPool, rateLimiter, rejectWriter, processedDNs);
                    SearchRequest searchRequest = new SearchRequest((SearchResultListener)listener, modifyChangeRecord.getDN(), SearchScope.SUB, filter, "1.1");
                    searchRequest.setControls(searchControls);
                    if (this.searchPageSize.isPresent()) {
                        searchRequest.addControl(new SimplePagedResultsControl((int)this.searchPageSize.getValue(), pagedResultsCookie));
                    }
                    try {
                        connection = connectionPool.getConnection();
                    } catch (LDAPException le) {
                        Debug.debugException(le);
                        this.writeRejectedChange(rejectWriter, ToolMessages.ERR_LDAPMODIFY_CANNOT_GET_SEARCH_CONNECTION.get(modifyChangeRecord.getDN(), String.valueOf(filter), StaticUtils.getExceptionMessage(le)), modifyChangeRecord, le.toLDAPResult());
                        return le.getResultCode();
                    }
                    boolean connectionValid = false;
                    try {
                        ResultCode lse2;
                        try {
                            searchResult = connection.search(searchRequest);
                        } catch (LDAPSearchException lse2) {
                            searchResult = lse2.getSearchResult();
                        }
                        if (searchResult.getResultCode() == ResultCode.SUCCESS) {
                            connectionValid = true;
                            break block34;
                        }
                        if (searchResult.getResultCode().isConnectionUsable()) {
                            connectionValid = true;
                            this.writeRejectedChange(rejectWriter, ToolMessages.ERR_LDAPMODIFY_SEARCH_FAILED.get(modifyChangeRecord.getDN(), String.valueOf(filter)), modifyChangeRecord, searchResult);
                            lse2 = searchResult.getResultCode();
                            return lse2;
                        }
                        if (!this.neverRetry.isPresent()) {
                            try {
                                connection = connectionPool.replaceDefunctConnection(connection);
                            } catch (LDAPException le) {
                                Debug.debugException(le);
                                this.writeRejectedChange(rejectWriter, ToolMessages.ERR_LDAPMODIFY_SEARCH_FAILED_CANNOT_RECONNECT.get(modifyChangeRecord.getDN(), String.valueOf(filter)), modifyChangeRecord, searchResult);
                                ResultCode resultCode2 = searchResult.getResultCode();
                                if (connectionValid) {
                                    connectionPool.releaseConnection(connection);
                                } else {
                                    connectionPool.releaseDefunctConnection(connection);
                                }
                                return resultCode2;
                            }
                            try {
                                searchResult = connection.search(searchRequest);
                            } catch (LDAPSearchException lse3) {
                                Debug.debugException(lse3);
                                searchResult = lse3.getSearchResult();
                            }
                            if (searchResult.getResultCode() == ResultCode.SUCCESS) {
                                connectionValid = true;
                                break block34;
                            }
                            connectionValid = searchResult.getResultCode().isConnectionUsable();
                            this.writeRejectedChange(rejectWriter, ToolMessages.ERR_LDAPMODIFY_SEARCH_FAILED.get(modifyChangeRecord.getDN(), String.valueOf(filter)), modifyChangeRecord, searchResult);
                            lse2 = searchResult.getResultCode();
                            return lse2;
                        }
                        this.writeRejectedChange(rejectWriter, ToolMessages.ERR_LDAPMODIFY_SEARCH_FAILED.get(modifyChangeRecord.getDN(), String.valueOf(filter)), modifyChangeRecord, searchResult);
                        lse2 = searchResult.getResultCode();
                        return lse2;
                    } finally {
                        if (connectionValid) {
                            connectionPool.releaseConnection(connection);
                        } else {
                            connectionPool.releaseDefunctConnection(connection);
                        }
                    }
                }
                if (resultCode == ResultCode.SUCCESS && listener.getResultCode() != ResultCode.SUCCESS) {
                    resultCode = listener.getResultCode();
                }
                entriesProcessed += (long)searchResult.getEntryCount();
                if (!this.searchPageSize.isPresent()) break block35;
                try {
                    responseControl = SimplePagedResultsControl.get(searchResult);
                } catch (LDAPException le) {
                    Debug.debugException(le);
                    this.writeRejectedChange(rejectWriter, ToolMessages.ERR_LDAPMODIFY_CANNOT_DECODE_PAGED_RESULTS_CONTROL.get(modifyChangeRecord.getDN(), String.valueOf(filter)), modifyChangeRecord, le.toLDAPResult());
                    return le.getResultCode();
                }
                if (responseControl == null) {
                    this.writeRejectedChange(rejectWriter, ToolMessages.ERR_LDAPMODIFY_MISSING_PAGED_RESULTS_RESPONSE.get(modifyChangeRecord.getDN(), String.valueOf(filter)), modifyChangeRecord);
                    return ResultCode.CONTROL_NOT_FOUND;
                }
                pagedResultsCookie = responseControl.getCookie();
                if (!responseControl.moreResultsToReturn()) break;
                if (!this.verbose.isPresent()) continue;
                this.commentToOut(ToolMessages.INFO_LDAPMODIFY_SEARCH_COMPLETED_MORE_PAGES.get(modifyChangeRecord.getDN(), String.valueOf(filter), entriesProcessed));
                for (String resultLine : ResultUtils.formatResult(searchResult, true, 0, WRAP_COLUMN)) {
                    this.out(resultLine);
                }
                this.out(new Object[0]);
            }
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_SEARCH_COMPLETED.get(entriesProcessed, modifyChangeRecord.getDN(), String.valueOf(filter)));
            if (this.verbose.isPresent()) {
                for (String resultLine : ResultUtils.formatResult(searchResult, true, 0, WRAP_COLUMN)) {
                    this.out(resultLine);
                }
            }
            this.out(new Object[0]);
            return resultCode;
        }
        this.commentToOut(ToolMessages.INFO_LDAPMODIFY_SEARCH_COMPLETED.get(entriesProcessed, modifyChangeRecord.getDN(), String.valueOf(filter)));
        if (this.verbose.isPresent()) {
            for (String resultLine : ResultUtils.formatResult(searchResult, true, 0, WRAP_COLUMN)) {
                this.out(resultLine);
            }
        }
        this.out(new Object[0]);
        return resultCode;
    }

    @NotNull
    private ResultCode handleModifyWithDN(@NotNull LDAPConnectionPool connectionPool, @NotNull LDIFChangeRecord changeRecord, @NotNull String argIdentifierString, @NotNull DN dn, @NotNull List<Control> modifyControls, @Nullable FixedRateBarrier rateLimiter, @Nullable LDIFWriter rejectWriter) {
        if (!(changeRecord instanceof LDIFModifyChangeRecord)) {
            this.writeRejectedChange(rejectWriter, ToolMessages.ERR_LDAPMODIFY_NON_MODIFY_WITH_BULK.get(argIdentifierString), changeRecord);
            return ResultCode.PARAM_ERROR;
        }
        LDIFModifyChangeRecord originalChangeRecord = (LDIFModifyChangeRecord)changeRecord;
        LDIFModifyChangeRecord updatedChangeRecord = new LDIFModifyChangeRecord(dn.toString(), originalChangeRecord.getModifications(), originalChangeRecord.getControls());
        if (rateLimiter != null) {
            rateLimiter.await();
        }
        try {
            return this.doModify(updatedChangeRecord, modifyControls, connectionPool, null, rejectWriter);
        } catch (LDAPException le) {
            Debug.debugException(le);
            return le.getResultCode();
        }
    }

    private void createRequestControls(@NotNull List<Control> addControls, @NotNull List<Control> deleteControls, @NotNull List<Control> modifyControls, @NotNull List<Control> modifyDNControls, @NotNull List<Control> searchControls) throws LDAPException {
        Control c;
        String[] attrArray;
        StringTokenizer tokenizer;
        ArrayList<String> attrList;
        Control c2;
        Control c3;
        if (this.addControl.isPresent()) {
            addControls.addAll(this.addControl.getValues());
        }
        if (this.deleteControl.isPresent()) {
            deleteControls.addAll(this.deleteControl.getValues());
        }
        if (this.modifyControl.isPresent()) {
            modifyControls.addAll(this.modifyControl.getValues());
        }
        if (this.modifyDNControl.isPresent()) {
            modifyDNControls.addAll(this.modifyDNControl.getValues());
        }
        if (this.operationControl.isPresent()) {
            addControls.addAll(this.operationControl.getValues());
            deleteControls.addAll(this.operationControl.getValues());
            modifyControls.addAll(this.operationControl.getValues());
            modifyDNControls.addAll(this.operationControl.getValues());
        }
        addControls.addAll(this.routeToBackendSetRequestControls);
        deleteControls.addAll(this.routeToBackendSetRequestControls);
        modifyControls.addAll(this.routeToBackendSetRequestControls);
        modifyDNControls.addAll(this.routeToBackendSetRequestControls);
        if (this.noOperation.isPresent()) {
            c3 = new NoOpRequestControl();
            addControls.add(c3);
            deleteControls.add(c3);
            modifyControls.add(c3);
            modifyDNControls.add(c3);
        }
        if (this.generatePassword.isPresent()) {
            addControls.add(new GeneratePasswordRequestControl());
        }
        if (this.getBackendSetID.isPresent()) {
            c3 = new GetBackendSetIDRequestControl(false);
            addControls.add(c3);
            deleteControls.add(c3);
            modifyControls.add(c3);
            modifyDNControls.add(c3);
        }
        if (this.getServerID.isPresent()) {
            c3 = new GetServerIDRequestControl(false);
            addControls.add(c3);
            deleteControls.add(c3);
            modifyControls.add(c3);
            modifyDNControls.add(c3);
        }
        if (this.ignoreNoUserModification.isPresent()) {
            addControls.add(new IgnoreNoUserModificationRequestControl(false));
            modifyControls.add(new IgnoreNoUserModificationRequestControl(false));
        }
        if (this.nameWithEntryUUID.isPresent()) {
            addControls.add(new NameWithEntryUUIDRequestControl(true));
        }
        if (this.permissiveModify.isPresent()) {
            modifyControls.add(new PermissiveModifyRequestControl(false));
        }
        if (this.routeToServer.isPresent()) {
            c3 = new RouteToServerRequestControl(false, this.routeToServer.getValue(), false, false, false);
            addControls.add(c3);
            deleteControls.add(c3);
            modifyControls.add(c3);
            modifyDNControls.add(c3);
        }
        if (this.suppressReferentialIntegrityUpdates.isPresent()) {
            c3 = new SuppressReferentialIntegrityUpdatesRequestControl(true);
            deleteControls.add(c3);
            modifyDNControls.add(c3);
        }
        if (this.suppressOperationalAttributeUpdates.isPresent()) {
            EnumSet<SuppressType> suppressTypes = EnumSet.noneOf(SuppressType.class);
            for (String s : this.suppressOperationalAttributeUpdates.getValues()) {
                if (s.equalsIgnoreCase("last-access-time")) {
                    suppressTypes.add(SuppressType.LAST_ACCESS_TIME);
                    continue;
                }
                if (s.equalsIgnoreCase("last-login-time")) {
                    suppressTypes.add(SuppressType.LAST_LOGIN_TIME);
                    continue;
                }
                if (s.equalsIgnoreCase("last-login-ip")) {
                    suppressTypes.add(SuppressType.LAST_LOGIN_IP);
                    continue;
                }
                if (!s.equalsIgnoreCase("lastmod")) continue;
                suppressTypes.add(SuppressType.LASTMOD);
            }
            c2 = new SuppressOperationalAttributeUpdateRequestControl(suppressTypes);
            addControls.add(c2);
            deleteControls.add(c2);
            modifyControls.add(c2);
            modifyDNControls.add(c2);
        }
        if (this.usePasswordPolicyControl.isPresent()) {
            c3 = new PasswordPolicyRequestControl();
            addControls.add(c3);
            modifyControls.add(c3);
        }
        if (this.assuredReplication.isPresent()) {
            AssuredReplicationLocalLevel localLevel = null;
            if (this.assuredReplicationLocalLevel.isPresent()) {
                String level = this.assuredReplicationLocalLevel.getValue();
                if (level.equalsIgnoreCase("none")) {
                    localLevel = AssuredReplicationLocalLevel.NONE;
                } else if (level.equalsIgnoreCase("received-any-server")) {
                    localLevel = AssuredReplicationLocalLevel.RECEIVED_ANY_SERVER;
                } else if (level.equalsIgnoreCase("processed-all-servers")) {
                    localLevel = AssuredReplicationLocalLevel.PROCESSED_ALL_SERVERS;
                }
            }
            AssuredReplicationRemoteLevel remoteLevel = null;
            if (this.assuredReplicationRemoteLevel.isPresent()) {
                String level = this.assuredReplicationRemoteLevel.getValue();
                if (level.equalsIgnoreCase("none")) {
                    remoteLevel = AssuredReplicationRemoteLevel.NONE;
                } else if (level.equalsIgnoreCase("received-any-remote-location")) {
                    remoteLevel = AssuredReplicationRemoteLevel.RECEIVED_ANY_REMOTE_LOCATION;
                } else if (level.equalsIgnoreCase("received-all-remote-locations")) {
                    remoteLevel = AssuredReplicationRemoteLevel.RECEIVED_ALL_REMOTE_LOCATIONS;
                } else if (level.equalsIgnoreCase("processed-all-remote-servers")) {
                    remoteLevel = AssuredReplicationRemoteLevel.PROCESSED_ALL_REMOTE_SERVERS;
                }
            }
            Long timeoutMillis = null;
            if (this.assuredReplicationTimeout.isPresent()) {
                timeoutMillis = this.assuredReplicationTimeout.getValue(TimeUnit.MILLISECONDS);
            }
            AssuredReplicationRequestControl c4 = new AssuredReplicationRequestControl(true, localLevel, localLevel, remoteLevel, remoteLevel, timeoutMillis, false);
            addControls.add(c4);
            deleteControls.add(c4);
            modifyControls.add(c4);
            modifyDNControls.add(c4);
        }
        if (this.hardDelete.isPresent() && !this.clientSideSubtreeDelete.isPresent()) {
            deleteControls.add(new HardDeleteRequestControl(true));
        }
        if (this.replicationRepair.isPresent()) {
            c3 = new ReplicationRepairRequestControl();
            addControls.add(c3);
            deleteControls.add(c3);
            modifyControls.add(c3);
            modifyDNControls.add(c3);
        }
        if (this.softDelete.isPresent()) {
            deleteControls.add(new SoftDeleteRequestControl(true, true));
        }
        if (this.serverSideSubtreeDelete.isPresent()) {
            deleteControls.add(new SubtreeDeleteRequestControl());
        }
        if (this.assertionFilter.isPresent()) {
            c3 = new AssertionRequestControl(this.assertionFilter.getValue(), true);
            addControls.add(c3);
            deleteControls.add(c3);
            modifyControls.add(c3);
            modifyDNControls.add(c3);
        }
        if (this.operationPurpose.isPresent()) {
            c3 = new OperationPurposeRequestControl(false, "ldapmodify", "6.0.3", LDAPModify.class.getName() + ".createRequestControls", this.operationPurpose.getValue());
            addControls.add(c3);
            deleteControls.add(c3);
            modifyControls.add(c3);
            modifyDNControls.add(c3);
        }
        if (this.manageDsaIT.isPresent()) {
            c3 = new ManageDsaITRequestControl(true);
            addControls.add(c3);
            if (!this.clientSideSubtreeDelete.isPresent()) {
                deleteControls.add(c3);
            }
            modifyControls.add(c3);
            modifyDNControls.add(c3);
        }
        if (this.passwordUpdateBehavior.isPresent()) {
            c3 = LDAPModify.createPasswordUpdateBehaviorRequestControl(this.passwordUpdateBehavior.getIdentifierString(), this.passwordUpdateBehavior.getValues());
            addControls.add(c3);
            modifyControls.add(c3);
        }
        if (this.preReadAttribute.isPresent()) {
            attrList = new ArrayList<String>(10);
            for (String value : this.preReadAttribute.getValues()) {
                tokenizer = new StringTokenizer(value, ", ");
                while (tokenizer.hasMoreTokens()) {
                    attrList.add(tokenizer.nextToken());
                }
            }
            attrArray = attrList.toArray(StaticUtils.NO_STRINGS);
            c = new PreReadRequestControl(attrArray);
            deleteControls.add(c);
            modifyControls.add(c);
            modifyDNControls.add(c);
        }
        if (this.postReadAttribute.isPresent()) {
            attrList = new ArrayList(10);
            for (String value : this.postReadAttribute.getValues()) {
                tokenizer = new StringTokenizer(value, ", ");
                while (tokenizer.hasMoreTokens()) {
                    attrList.add(tokenizer.nextToken());
                }
            }
            attrArray = attrList.toArray(StaticUtils.NO_STRINGS);
            c = new PostReadRequestControl(attrArray);
            addControls.add(c);
            modifyControls.add(c);
            modifyDNControls.add(c);
        }
        if (this.proxyAs.isPresent() && !this.useTransaction.isPresent() && !this.multiUpdateErrorBehavior.isPresent()) {
            c3 = new ProxiedAuthorizationV2RequestControl(this.proxyAs.getValue());
            addControls.add(c3);
            deleteControls.add(c3);
            modifyControls.add(c3);
            modifyDNControls.add(c3);
            searchControls.add(c3);
        }
        if (this.proxyV1As.isPresent() && !this.useTransaction.isPresent() && !this.multiUpdateErrorBehavior.isPresent()) {
            c3 = new ProxiedAuthorizationV1RequestControl(this.proxyV1As.getValue());
            addControls.add(c3);
            deleteControls.add(c3);
            modifyControls.add(c3);
            modifyDNControls.add(c3);
            searchControls.add(c3);
        }
        if (this.uniquenessAttribute.isPresent() || this.uniquenessFilter.isPresent()) {
            String value;
            UniquenessRequestControlProperties uniquenessProperties;
            if (this.uniquenessAttribute.isPresent()) {
                uniquenessProperties = new UniquenessRequestControlProperties(this.uniquenessAttribute.getValues());
                if (this.uniquenessFilter.isPresent()) {
                    uniquenessProperties.setFilter(this.uniquenessFilter.getValue());
                }
            } else {
                uniquenessProperties = new UniquenessRequestControlProperties(this.uniquenessFilter.getValue());
            }
            if (this.uniquenessBaseDN.isPresent()) {
                uniquenessProperties.setBaseDN(this.uniquenessBaseDN.getStringValue());
            }
            if (this.uniquenessMultipleAttributeBehavior.isPresent()) {
                switch (value = this.uniquenessMultipleAttributeBehavior.getValue().toLowerCase()) {
                    case "unique-within-each-attribute": {
                        uniquenessProperties.setMultipleAttributeBehavior(UniquenessMultipleAttributeBehavior.UNIQUE_WITHIN_EACH_ATTRIBUTE);
                        break;
                    }
                    case "unique-across-all-attributes-including-in-same-entry": {
                        uniquenessProperties.setMultipleAttributeBehavior(UniquenessMultipleAttributeBehavior.UNIQUE_ACROSS_ALL_ATTRIBUTES_INCLUDING_IN_SAME_ENTRY);
                        break;
                    }
                    case "unique-across-all-attributes-except-in-same-entry": {
                        uniquenessProperties.setMultipleAttributeBehavior(UniquenessMultipleAttributeBehavior.UNIQUE_ACROSS_ALL_ATTRIBUTES_EXCEPT_IN_SAME_ENTRY);
                        break;
                    }
                    case "unique-in-combination": {
                        uniquenessProperties.setMultipleAttributeBehavior(UniquenessMultipleAttributeBehavior.UNIQUE_IN_COMBINATION);
                    }
                }
            }
            if (this.uniquenessPreCommitValidationLevel.isPresent()) {
                switch (value = this.uniquenessPreCommitValidationLevel.getValue().toLowerCase()) {
                    case "none": {
                        uniquenessProperties.setPreCommitValidationLevel(UniquenessValidationLevel.NONE);
                        break;
                    }
                    case "all-subtree-views": {
                        uniquenessProperties.setPreCommitValidationLevel(UniquenessValidationLevel.ALL_SUBTREE_VIEWS);
                        break;
                    }
                    case "all-backend-sets": {
                        uniquenessProperties.setPreCommitValidationLevel(UniquenessValidationLevel.ALL_BACKEND_SETS);
                        break;
                    }
                    case "all-available-backend-servers": {
                        uniquenessProperties.setPreCommitValidationLevel(UniquenessValidationLevel.ALL_AVAILABLE_BACKEND_SERVERS);
                    }
                }
            }
            if (this.uniquenessPostCommitValidationLevel.isPresent()) {
                switch (value = this.uniquenessPostCommitValidationLevel.getValue().toLowerCase()) {
                    case "none": {
                        uniquenessProperties.setPostCommitValidationLevel(UniquenessValidationLevel.NONE);
                        break;
                    }
                    case "all-subtree-views": {
                        uniquenessProperties.setPostCommitValidationLevel(UniquenessValidationLevel.ALL_SUBTREE_VIEWS);
                        break;
                    }
                    case "all-backend-sets": {
                        uniquenessProperties.setPostCommitValidationLevel(UniquenessValidationLevel.ALL_BACKEND_SETS);
                        break;
                    }
                    case "all-available-backend-servers": {
                        uniquenessProperties.setPostCommitValidationLevel(UniquenessValidationLevel.ALL_AVAILABLE_BACKEND_SERVERS);
                    }
                }
            }
            c2 = new UniquenessRequestControl(true, null, uniquenessProperties);
            addControls.add(c2);
            modifyControls.add(c2);
            modifyDNControls.add(c2);
        }
    }

    @NotNull
    static PasswordUpdateBehaviorRequestControl createPasswordUpdateBehaviorRequestControl(@NotNull String argIdentifier, @NotNull List<String> argValues) throws LDAPException {
        PasswordUpdateBehaviorRequestControlProperties properties = new PasswordUpdateBehaviorRequestControlProperties();
        for (String argValue : argValues) {
            int delimiterPos = argValue.indexOf(61);
            if (delimiterPos < 0) {
                delimiterPos = argValue.indexOf(58);
            }
            if (delimiterPos <= 0 || delimiterPos >= argValue.length() - 1) {
                throw new LDAPException(ResultCode.PARAM_ERROR, ToolMessages.ERR_LDAPMODIFY_MALFORMED_PW_UPDATE_BEHAVIOR.get(argValue, argIdentifier));
            }
            String name = argValue.substring(0, delimiterPos).trim();
            String value = argValue.substring(delimiterPos + 1).trim();
            if (name.equalsIgnoreCase("is-self-change") || name.equalsIgnoreCase("self-change") || name.equalsIgnoreCase("isSelfChange") || name.equalsIgnoreCase("selfChange")) {
                properties.setIsSelfChange(LDAPModify.parseBooleanValue(name, value));
                continue;
            }
            if (name.equalsIgnoreCase("allow-pre-encoded-password") || name.equalsIgnoreCase("allow-pre-encoded-passwords") || name.equalsIgnoreCase("allow-pre-encoded") || name.equalsIgnoreCase("allowPreEncodedPassword") || name.equalsIgnoreCase("allowPreEncodedPasswords") || name.equalsIgnoreCase("allowPreEncoded")) {
                properties.setAllowPreEncodedPassword(LDAPModify.parseBooleanValue(name, value));
                continue;
            }
            if (name.equalsIgnoreCase("skip-password-validation") || name.equalsIgnoreCase("skip-password-validators") || name.equalsIgnoreCase("skip-validation") || name.equalsIgnoreCase("skip-validators") || name.equalsIgnoreCase("skipPasswordValidation") || name.equalsIgnoreCase("skipPasswordValidators") || name.equalsIgnoreCase("skipValidation") || name.equalsIgnoreCase("skipValidators")) {
                properties.setSkipPasswordValidation(LDAPModify.parseBooleanValue(name, value));
                continue;
            }
            if (name.equalsIgnoreCase("ignore-password-history") || name.equalsIgnoreCase("skip-password-history") || name.equalsIgnoreCase("ignore-history") || name.equalsIgnoreCase("skip-history") || name.equalsIgnoreCase("ignorePasswordHistory") || name.equalsIgnoreCase("skipPasswordHistory") || name.equalsIgnoreCase("ignoreHistory") || name.equalsIgnoreCase("skipHistory")) {
                properties.setIgnorePasswordHistory(LDAPModify.parseBooleanValue(name, value));
                continue;
            }
            if (name.equalsIgnoreCase("ignore-minimum-password-age") || name.equalsIgnoreCase("ignore-min-password-age") || name.equalsIgnoreCase("ignore-password-age") || name.equalsIgnoreCase("skip-minimum-password-age") || name.equalsIgnoreCase("skip-min-password-age") || name.equalsIgnoreCase("skip-password-age") || name.equalsIgnoreCase("ignoreMinimumPasswordAge") || name.equalsIgnoreCase("ignoreMinPasswordAge") || name.equalsIgnoreCase("ignorePasswordAge") || name.equalsIgnoreCase("skipMinimumPasswordAge") || name.equalsIgnoreCase("skipMinPasswordAge") || name.equalsIgnoreCase("skipPasswordAge")) {
                properties.setIgnoreMinimumPasswordAge(LDAPModify.parseBooleanValue(name, value));
                continue;
            }
            if (name.equalsIgnoreCase("password-storage-scheme") || name.equalsIgnoreCase("password-scheme") || name.equalsIgnoreCase("storage-scheme") || name.equalsIgnoreCase("scheme") || name.equalsIgnoreCase("passwordStorageScheme") || name.equalsIgnoreCase("passwordScheme") || name.equalsIgnoreCase("storageScheme")) {
                properties.setPasswordStorageScheme(value);
                continue;
            }
            if (!name.equalsIgnoreCase("must-change-password") && !name.equalsIgnoreCase("mustChangePassword")) continue;
            properties.setMustChangePassword(LDAPModify.parseBooleanValue(name, value));
        }
        return new PasswordUpdateBehaviorRequestControl(properties, true);
    }

    private static boolean parseBooleanValue(@NotNull String name, @NotNull String value) throws LDAPException {
        if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("t") || value.equalsIgnoreCase("yes") || value.equalsIgnoreCase("y") || value.equalsIgnoreCase("1")) {
            return true;
        }
        if (value.equalsIgnoreCase("false") || value.equalsIgnoreCase("f") || value.equalsIgnoreCase("no") || value.equalsIgnoreCase("n") || value.equalsIgnoreCase("0")) {
            return false;
        }
        throw new LDAPException(ResultCode.PARAM_ERROR, ToolMessages.ERR_LDAPMODIFY_INVALID_PW_UPDATE_BOOLEAN_VALUE.get(value, name));
    }

    @NotNull
    private ResultCode doAdd(@NotNull LDIFAddChangeRecord changeRecord, @NotNull List<Control> controls, @NotNull LDAPConnectionPool pool, @Nullable List<LDAPRequest> multiUpdateRequests, @Nullable LDIFWriter rejectWriter) throws LDAPException {
        LDAPResult addResult;
        Entry entryToAdd;
        AddRequest addRequest = changeRecord.toAddRequest(true);
        for (Control c : controls) {
            addRequest.addControl(c);
        }
        if (this.allowUndelete.isPresent() && addRequest.hasAttribute(ATTR_UNDELETE_FROM_DN)) {
            addRequest.addControl(new UndeleteRequestControl());
        }
        if (!(!this.passwordValidationDetails.isPresent() || (entryToAdd = addRequest.toEntry()).getAttributesWithOptions(ATTR_USER_PASSWORD, null).isEmpty() && entryToAdd.getAttributesWithOptions(ATTR_AUTH_PASSWORD, null).isEmpty())) {
            addRequest.addControl(new PasswordValidationDetailsRequestControl());
        }
        if (this.multiUpdateErrorBehavior.isPresent()) {
            multiUpdateRequests.add(addRequest);
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_ADD_ADDED_TO_MULTI_UPDATE.get(addRequest.getDN()));
            return ResultCode.SUCCESS;
        }
        if (this.dryRun.isPresent()) {
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_DRY_RUN_ADD.get(addRequest.getDN(), this.dryRun.getIdentifierString()));
            return ResultCode.SUCCESS;
        }
        this.commentToOut(ToolMessages.INFO_LDAPMODIFY_ADDING_ENTRY.get(addRequest.getDN()));
        if (this.verbose.isPresent()) {
            for (String ldifLine : addRequest.toLDIFChangeRecord().toLDIF(WRAP_COLUMN)) {
                this.out(ldifLine);
            }
            this.out(new Object[0]);
        }
        try {
            addResult = pool.add(addRequest);
        } catch (LDAPException le) {
            Debug.debugException(le);
            addResult = le.toLDAPResult();
        }
        this.displayResult(addResult, this.useTransaction.isPresent());
        switch (addResult.getResultCode().intValue()) {
            case 0: 
            case 16654: {
                break;
            }
            case 122: {
                this.writeRejectedChange(rejectWriter, ToolMessages.INFO_LDAPMODIFY_ASSERTION_FAILED.get(addRequest.getDN(), String.valueOf(this.assertionFilter.getValue())), addRequest.toLDIFChangeRecord(), addResult);
                throw new LDAPException(addResult);
            }
            default: {
                this.writeRejectedChange(rejectWriter, null, addRequest.toLDIFChangeRecord(), addResult);
                if (!this.useTransaction.isPresent() && this.continueOnError.isPresent()) break;
                throw new LDAPException(addResult);
            }
        }
        return addResult.getResultCode();
    }

    @NotNull
    private ResultCode doDelete(@NotNull LDIFDeleteChangeRecord changeRecord, @NotNull List<Control> controls, @NotNull LDAPConnectionPool pool, @Nullable List<LDAPRequest> multiUpdateRequests, @Nullable LDIFWriter rejectWriter) throws LDAPException {
        LDAPResult deleteResult;
        if (this.clientSideSubtreeDelete.isPresent()) {
            return this.doClientSideSubtreeDelete(changeRecord, controls, pool, rejectWriter);
        }
        DeleteRequest deleteRequest = changeRecord.toDeleteRequest(true);
        for (Control c : controls) {
            deleteRequest.addControl(c);
        }
        if (this.multiUpdateErrorBehavior.isPresent()) {
            multiUpdateRequests.add(deleteRequest);
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_DELETE_ADDED_TO_MULTI_UPDATE.get(deleteRequest.getDN()));
            return ResultCode.SUCCESS;
        }
        if (this.dryRun.isPresent()) {
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_DRY_RUN_DELETE.get(deleteRequest.getDN(), this.dryRun.getIdentifierString()));
            return ResultCode.SUCCESS;
        }
        this.commentToOut(ToolMessages.INFO_LDAPMODIFY_DELETING_ENTRY.get(deleteRequest.getDN()));
        if (this.verbose.isPresent()) {
            for (String ldifLine : deleteRequest.toLDIFChangeRecord().toLDIF(WRAP_COLUMN)) {
                this.out(ldifLine);
            }
            this.out(new Object[0]);
        }
        try {
            deleteResult = pool.delete(deleteRequest);
        } catch (LDAPException le) {
            Debug.debugException(le);
            deleteResult = le.toLDAPResult();
        }
        this.displayResult(deleteResult, this.useTransaction.isPresent());
        switch (deleteResult.getResultCode().intValue()) {
            case 0: 
            case 16654: {
                break;
            }
            case 122: {
                this.writeRejectedChange(rejectWriter, ToolMessages.INFO_LDAPMODIFY_ASSERTION_FAILED.get(deleteRequest.getDN(), String.valueOf(this.assertionFilter.getValue())), deleteRequest.toLDIFChangeRecord(), deleteResult);
                throw new LDAPException(deleteResult);
            }
            default: {
                this.writeRejectedChange(rejectWriter, null, deleteRequest.toLDIFChangeRecord(), deleteResult);
                if (!this.useTransaction.isPresent() && this.continueOnError.isPresent()) break;
                throw new LDAPException(deleteResult);
            }
        }
        return deleteResult.getResultCode();
    }

    @NotNull
    private ResultCode doClientSideSubtreeDelete(@NotNull LDIFChangeRecord changeRecord, @NotNull List<Control> controls, @NotNull LDAPConnectionPool pool, @Nullable LDIFWriter rejectWriter) throws LDAPException {
        LDAPResult finalResult;
        List<Control> additionalControls;
        if (changeRecord.getControls().isEmpty()) {
            additionalControls = controls;
        } else {
            additionalControls = new ArrayList<Control>(controls.size() + changeRecord.getControls().size());
            additionalControls.addAll(changeRecord.getControls());
            additionalControls.addAll(controls);
        }
        SubtreeDeleter subtreeDeleter = new SubtreeDeleter();
        subtreeDeleter.setAdditionalDeleteControls(additionalControls);
        this.commentToOut(ToolMessages.INFO_LDAPMODIFY_CLIENT_SIDE_DELETING_SUBTREE.get(changeRecord.getDN()));
        SubtreeDeleterResult subtreeDeleterResult = subtreeDeleter.delete((LDAPInterface)pool, changeRecord.getDN());
        if (subtreeDeleterResult.completelySuccessful()) {
            long entriesDeleted = subtreeDeleterResult.getEntriesDeleted();
            finalResult = entriesDeleted == 0L ? new LDAPResult(-1, ResultCode.NO_SUCH_OBJECT, ToolMessages.ERR_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_SUCCEEDED_WITH_0_ENTRIES.get(changeRecord.getDN()), null, StaticUtils.NO_STRINGS, StaticUtils.NO_CONTROLS) : (entriesDeleted == 1L ? new LDAPResult(-1, ResultCode.SUCCESS, ToolMessages.INFO_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_SUCCEEDED_WITH_1_ENTRY.get(changeRecord.getDN()), null, StaticUtils.NO_STRINGS, StaticUtils.NO_CONTROLS) : new LDAPResult(-1, ResultCode.SUCCESS, ToolMessages.INFO_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_SUCCEEDED_WITH_ENTRIES.get(subtreeDeleterResult.getEntriesDeleted(), changeRecord.getDN()), null, StaticUtils.NO_STRINGS, StaticUtils.NO_CONTROLS));
        } else {
            SearchResult searchError = subtreeDeleterResult.getSearchError();
            if (searchError != null) {
                this.commentToErr(ToolMessages.ERR_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_SEARCH_ERROR.get());
                this.displayResult(searchError, false);
                this.err("#");
            }
            SortedMap<DN, LDAPResult> deleteErrors = subtreeDeleterResult.getDeleteErrorsDescendingMap();
            for (Map.Entry<DN, LDAPResult> deleteError : deleteErrors.entrySet()) {
                this.commentToErr(ToolMessages.ERR_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_ERROR.get(String.valueOf(deleteError.getKey())));
                this.displayResult(deleteError.getValue(), false);
                this.err("#");
            }
            ResultCode resultCode = ResultCode.OTHER;
            StringBuilder buffer = new StringBuilder();
            buffer.append(ToolMessages.ERR_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_FINAL_ERR_BASE.get());
            if (searchError != null) {
                resultCode = searchError.getResultCode();
                buffer.append("  ");
                buffer.append(ToolMessages.ERR_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_FINAL_SEARCH_ERR.get());
            }
            if (!deleteErrors.isEmpty()) {
                resultCode = deleteErrors.values().iterator().next().getResultCode();
                buffer.append("  ");
                int numDeleteErrors = deleteErrors.size();
                if (numDeleteErrors == 1) {
                    buffer.append(ToolMessages.ERR_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_FINAL_DEL_ERR_COUNT_1.get());
                } else {
                    buffer.append(ToolMessages.ERR_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_FINAL_DEL_ERR_COUNT.get(numDeleteErrors));
                }
            }
            buffer.append("  ");
            long deletedCount = subtreeDeleterResult.getEntriesDeleted();
            if (deletedCount == 1L) {
                buffer.append(ToolMessages.ERR_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_FINAL_DEL_COUNT_1.get());
            } else {
                buffer.append(ToolMessages.ERR_LDAPMODIFY_CLIENT_SIDE_SUB_DEL_FINAL_DEL_COUNT.get(deletedCount));
            }
            finalResult = new LDAPResult(-1, resultCode, buffer.toString(), null, StaticUtils.NO_STRINGS, StaticUtils.NO_CONTROLS);
        }
        this.displayResult(finalResult, this.useTransaction.isPresent());
        switch (finalResult.getResultCode().intValue()) {
            case 0: 
            case 16654: {
                break;
            }
            default: {
                this.writeRejectedChange(rejectWriter, null, changeRecord, finalResult);
                if (this.continueOnError.isPresent()) break;
                throw new LDAPException(finalResult);
            }
        }
        return finalResult.getResultCode();
    }

    @NotNull
    ResultCode doModify(@NotNull LDIFModifyChangeRecord changeRecord, @NotNull List<Control> controls, @NotNull LDAPConnectionPool pool, @Nullable List<LDAPRequest> multiUpdateRequests, @Nullable LDIFWriter rejectWriter) throws LDAPException {
        LDAPResult modifyResult;
        ModifyRequest modifyRequest = changeRecord.toModifyRequest(true);
        for (Control c : controls) {
            modifyRequest.addControl(c);
        }
        if (this.retireCurrentPassword.isPresent() || this.purgeCurrentPassword.isPresent() || this.passwordValidationDetails.isPresent()) {
            for (Modification m : modifyRequest.getModifications()) {
                String baseName = m.getAttribute().getBaseName();
                if (!baseName.equalsIgnoreCase(ATTR_USER_PASSWORD) && !baseName.equalsIgnoreCase(ATTR_AUTH_PASSWORD)) continue;
                if (this.retireCurrentPassword.isPresent()) {
                    modifyRequest.addControl(new RetirePasswordRequestControl(false));
                } else if (this.purgeCurrentPassword.isPresent()) {
                    modifyRequest.addControl(new PurgePasswordRequestControl(false));
                }
                if (!this.passwordValidationDetails.isPresent()) break;
                modifyRequest.addControl(new PasswordValidationDetailsRequestControl());
                break;
            }
        }
        if (this.multiUpdateErrorBehavior.isPresent()) {
            multiUpdateRequests.add(modifyRequest);
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_MODIFY_ADDED_TO_MULTI_UPDATE.get(modifyRequest.getDN()));
            return ResultCode.SUCCESS;
        }
        if (this.dryRun.isPresent()) {
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_DRY_RUN_MODIFY.get(modifyRequest.getDN(), this.dryRun.getIdentifierString()));
            return ResultCode.SUCCESS;
        }
        this.commentToOut(ToolMessages.INFO_LDAPMODIFY_MODIFYING_ENTRY.get(modifyRequest.getDN()));
        if (this.verbose.isPresent()) {
            for (String ldifLine : modifyRequest.toLDIFChangeRecord().toLDIF(WRAP_COLUMN)) {
                this.out(ldifLine);
            }
            this.out(new Object[0]);
        }
        try {
            modifyResult = pool.modify(modifyRequest);
        } catch (LDAPException le) {
            Debug.debugException(le);
            modifyResult = le.toLDAPResult();
        }
        this.displayResult(modifyResult, this.useTransaction.isPresent());
        switch (modifyResult.getResultCode().intValue()) {
            case 0: 
            case 16654: {
                break;
            }
            case 122: {
                this.writeRejectedChange(rejectWriter, ToolMessages.INFO_LDAPMODIFY_ASSERTION_FAILED.get(modifyRequest.getDN(), String.valueOf(this.assertionFilter.getValue())), modifyRequest.toLDIFChangeRecord(), modifyResult);
                throw new LDAPException(modifyResult);
            }
            default: {
                this.writeRejectedChange(rejectWriter, null, modifyRequest.toLDIFChangeRecord(), modifyResult);
                if (!this.useTransaction.isPresent() && this.continueOnError.isPresent()) break;
                throw new LDAPException(modifyResult);
            }
        }
        return modifyResult.getResultCode();
    }

    @NotNull
    private ResultCode doModifyDN(@NotNull LDIFModifyDNChangeRecord changeRecord, @NotNull List<Control> controls, @NotNull LDAPConnectionPool pool, @Nullable List<LDAPRequest> multiUpdateRequests, @Nullable LDIFWriter rejectWriter) throws LDAPException {
        LDAPResult modifyDNResult;
        ModifyDNRequest modifyDNRequest = changeRecord.toModifyDNRequest(true);
        for (Control c : controls) {
            modifyDNRequest.addControl(c);
        }
        if (this.multiUpdateErrorBehavior.isPresent()) {
            multiUpdateRequests.add(modifyDNRequest);
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_MODIFY_DN_ADDED_TO_MULTI_UPDATE.get(modifyDNRequest.getDN()));
            return ResultCode.SUCCESS;
        }
        DN newDN = null;
        try {
            newDN = changeRecord.getNewDN();
        } catch (Exception e) {
            Debug.debugException(e);
        }
        if (this.dryRun.isPresent()) {
            if (modifyDNRequest.getNewSuperiorDN() == null) {
                if (newDN == null) {
                    this.commentToOut(ToolMessages.INFO_LDAPMODIFY_DRY_RUN_RENAME.get(modifyDNRequest.getDN(), this.dryRun.getIdentifierString()));
                } else {
                    this.commentToOut(ToolMessages.INFO_LDAPMODIFY_DRY_RUN_RENAME_TO.get(modifyDNRequest.getDN(), newDN.toString(), this.dryRun.getIdentifierString()));
                }
            } else if (newDN == null) {
                this.commentToOut(ToolMessages.INFO_LDAPMODIFY_DRY_RUN_MOVE.get(modifyDNRequest.getDN(), this.dryRun.getIdentifierString()));
            } else {
                this.commentToOut(ToolMessages.INFO_LDAPMODIFY_DRY_RUN_MOVE_TO.get(modifyDNRequest.getDN(), newDN.toString(), this.dryRun.getIdentifierString()));
            }
            return ResultCode.SUCCESS;
        }
        String currentDN = modifyDNRequest.getDN();
        if (modifyDNRequest.getNewSuperiorDN() == null) {
            if (newDN == null) {
                this.commentToOut(ToolMessages.INFO_LDAPMODIFY_MOVING_ENTRY.get(currentDN));
            } else {
                this.commentToOut(ToolMessages.INFO_LDAPMODIFY_MOVING_ENTRY_TO.get(currentDN, newDN.toString()));
            }
        } else if (newDN == null) {
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_RENAMING_ENTRY.get(currentDN));
        } else {
            this.commentToOut(ToolMessages.INFO_LDAPMODIFY_RENAMING_ENTRY_TO.get(currentDN, newDN.toString()));
        }
        if (this.verbose.isPresent()) {
            for (String ldifLine : modifyDNRequest.toLDIFChangeRecord().toLDIF(WRAP_COLUMN)) {
                this.out(ldifLine);
            }
            this.out(new Object[0]);
        }
        try {
            modifyDNResult = pool.modifyDN(modifyDNRequest);
        } catch (LDAPException le) {
            Debug.debugException(le);
            modifyDNResult = le.toLDAPResult();
        }
        this.displayResult(modifyDNResult, this.useTransaction.isPresent());
        switch (modifyDNResult.getResultCode().intValue()) {
            case 0: 
            case 16654: {
                break;
            }
            case 122: {
                this.writeRejectedChange(rejectWriter, ToolMessages.INFO_LDAPMODIFY_ASSERTION_FAILED.get(modifyDNRequest.getDN(), String.valueOf(this.assertionFilter.getValue())), modifyDNRequest.toLDIFChangeRecord(), modifyDNResult);
                throw new LDAPException(modifyDNResult);
            }
            default: {
                this.writeRejectedChange(rejectWriter, null, modifyDNRequest.toLDIFChangeRecord(), modifyDNResult);
                if (!this.useTransaction.isPresent() && this.continueOnError.isPresent()) break;
                throw new LDAPException(modifyDNResult);
            }
        }
        return modifyDNResult.getResultCode();
    }

    private void displayResult(@NotNull LDAPResult result, boolean inTransaction) {
        ArrayList<String> resultLines = new ArrayList<String>(10);
        ResultUtils.formatResult(resultLines, result, true, inTransaction, 0, WRAP_COLUMN);
        if (result.getResultCode() == ResultCode.SUCCESS) {
            for (String line : resultLines) {
                this.out(line);
            }
            this.out(new Object[0]);
        } else {
            for (String line : resultLines) {
                this.err(line);
            }
            this.err(new Object[0]);
        }
    }

    private void commentToOut(@NotNull String message) {
        for (String line : StaticUtils.wrapLine(message, WRAP_COLUMN - 2)) {
            this.out("# ", line);
        }
    }

    private void commentToErr(@NotNull String message) {
        for (String line : StaticUtils.wrapLine(message, WRAP_COLUMN - 2)) {
            this.err("# ", line);
        }
    }

    private void writeRejectedChange(@Nullable LDIFWriter writer, @Nullable String comment, @NotNull LDIFChangeRecord changeRecord, @NotNull LDAPResult ldapResult) {
        if (writer == null) {
            return;
        }
        StringBuilder buffer = new StringBuilder();
        if (comment != null) {
            buffer.append(comment);
            buffer.append(StaticUtils.EOL);
            buffer.append(StaticUtils.EOL);
        }
        ArrayList<String> resultLines = new ArrayList<String>(10);
        ResultUtils.formatResult(resultLines, ldapResult, false, false, 0, 0);
        for (String resultLine : resultLines) {
            buffer.append(resultLine);
            buffer.append(StaticUtils.EOL);
        }
        this.writeRejectedChange(writer, buffer.toString(), changeRecord);
    }

    void writeRejectedChange(@Nullable LDIFWriter writer, @Nullable String comment, @Nullable LDIFChangeRecord changeRecord) {
        if (writer == null) {
            return;
        }
        if (this.rejectWritten.compareAndSet(false, true)) {
            try {
                writer.writeVersionHeader();
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
        try {
            if (comment != null) {
                writer.writeComment(comment, true, false);
            }
            if (changeRecord != null) {
                writer.writeChangeRecord(changeRecord);
            }
        } catch (Exception e) {
            Debug.debugException(e);
            this.commentToErr(ToolMessages.ERR_LDAPMODIFY_UNABLE_TO_WRITE_REJECTED_CHANGE.get(this.rejectFile.getValue().getAbsolutePath(), StaticUtils.getExceptionMessage(e)));
        }
    }

    @Override
    public void handleUnsolicitedNotification(@NotNull LDAPConnection connection, @NotNull ExtendedResult notification) {
        ArrayList<String> lines = new ArrayList<String>(10);
        ResultUtils.formatUnsolicitedNotification(lines, notification, true, 0, WRAP_COLUMN);
        for (String line : lines) {
            this.err(line);
        }
        this.err(new Object[0]);
    }

    @Override
    @NotNull
    public LinkedHashMap<String[], String> getExampleUsages() {
        LinkedHashMap<String[], String> examples = new LinkedHashMap<String[], String>(StaticUtils.computeMapCapacity(2));
        String[] args1 = new String[]{"--hostname", "ldap.example.com", "--port", "389", "--bindDN", "uid=admin,dc=example,dc=com", "--bindPassword", "password", "--defaultAdd"};
        examples.put(args1, ToolMessages.INFO_LDAPMODIFY_EXAMPLE_1.get());
        String[] args2 = new String[]{"--hostname", "ds1.example.com", "--port", "636", "--hostname", "ds2.example.com", "--port", "636", "--useSSL", "--bindDN", "uid=admin,dc=example,dc=com", "--bindPassword", "password", "--ldifFile", "changes.ldif", "--modifyEntriesMatchingFilter", "(objectClass=person)", "--searchPageSize", "100"};
        examples.put(args2, ToolMessages.INFO_LDAPMODIFY_EXAMPLE_2.get());
        return examples;
    }
}

