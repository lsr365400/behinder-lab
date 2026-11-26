/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tools;

import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.ExtendedResult;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionPool;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.PasswordPolicyStateAccountUsabilityError;
import com.unboundid.ldap.sdk.unboundidds.extensions.PasswordPolicyStateAccountUsabilityNotice;
import com.unboundid.ldap.sdk.unboundidds.extensions.PasswordPolicyStateAccountUsabilityWarning;
import com.unboundid.ldap.sdk.unboundidds.extensions.PasswordPolicyStateExtendedRequest;
import com.unboundid.ldap.sdk.unboundidds.extensions.PasswordPolicyStateExtendedResult;
import com.unboundid.ldap.sdk.unboundidds.extensions.PasswordPolicyStateOperation;
import com.unboundid.ldap.sdk.unboundidds.tools.ManageAccount;
import com.unboundid.ldap.sdk.unboundidds.tools.ManageAccountProcessorThread;
import com.unboundid.ldap.sdk.unboundidds.tools.ManageAccountSubCommandType;
import com.unboundid.ldap.sdk.unboundidds.tools.ToolMessages;
import com.unboundid.ldif.LDIFWriter;
import com.unboundid.util.Debug;
import com.unboundid.util.FixedRateBarrier;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.args.ArgumentParser;
import com.unboundid.util.args.BooleanValueArgument;
import com.unboundid.util.args.StringArgument;
import com.unboundid.util.args.SubCommand;
import com.unboundid.util.args.TimestampArgument;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

final class ManageAccountProcessor {
    @NotNull
    private final ArgumentParser parser;
    private final boolean suppressEmptyResultOperations;
    @Nullable
    private final FixedRateBarrier rateLimiter;
    @NotNull
    private final LDAPConnectionPool pool;
    @NotNull
    private final LDIFWriter outputWriter;
    @Nullable
    private final LDIFWriter rejectWriter;
    @Nullable
    private final LinkedBlockingQueue<String> dnQueue;
    @NotNull
    private final List<ManageAccountProcessorThread> processorThreads;
    @NotNull
    private final ManageAccount manageAccount;
    @NotNull
    private final PasswordPolicyStateOperation pwpStateOperation;
    @NotNull
    private final String commandLine;

    ManageAccountProcessor(@NotNull ManageAccount manageAccount, @NotNull LDAPConnectionPool pool, @Nullable FixedRateBarrier rateLimiter, @NotNull LDIFWriter outputWriter, @Nullable LDIFWriter rejectWriter) throws LDAPException {
        this.manageAccount = manageAccount;
        this.pool = pool;
        this.rateLimiter = rateLimiter;
        this.outputWriter = outputWriter;
        this.rejectWriter = rejectWriter;
        this.parser = manageAccount.getArgumentParser();
        this.suppressEmptyResultOperations = this.parser.getBooleanArgument("suppressEmptyResultOperations").isPresent();
        StringBuilder commandBuffer = new StringBuilder();
        this.pwpStateOperation = this.createPasswordPolicyStateOperation(commandBuffer);
        this.commandLine = commandBuffer.toString();
        int numThreads = this.parser.getIntegerArgument("numThreads").getValue();
        if (numThreads > 1) {
            this.dnQueue = new LinkedBlockingQueue(100);
            this.processorThreads = new ArrayList<ManageAccountProcessorThread>(numThreads);
            for (int i = 1; i <= numThreads; ++i) {
                ManageAccountProcessorThread processorThread = new ManageAccountProcessorThread(i, this);
                processorThread.start();
                this.processorThreads.add(processorThread);
            }
        } else {
            this.dnQueue = null;
            this.processorThreads = Collections.emptyList();
        }
    }

    void process(@NotNull String dn) {
        if (this.dnQueue == null) {
            if (this.pwpStateOperation == null) {
                this.process(new PasswordPolicyStateExtendedRequest(dn, new PasswordPolicyStateOperation[0]));
            } else {
                this.process(new PasswordPolicyStateExtendedRequest(dn, this.pwpStateOperation));
            }
        } else {
            while (!this.manageAccount.cancelRequested()) {
                try {
                    if (!this.dnQueue.offer(dn, 100L, TimeUnit.MILLISECONDS)) continue;
                    return;
                } catch (Exception e) {
                    Debug.debugException(e);
                }
            }
        }
    }

    @Nullable
    PasswordPolicyStateExtendedRequest getRequest() {
        if (this.manageAccount.cancelRequested()) {
            return null;
        }
        String dn = this.dnQueue.poll();
        while (dn == null) {
            if (this.manageAccount.cancelRequested()) {
                return null;
            }
            if (this.manageAccount.allDNsProvided()) {
                dn = this.dnQueue.poll();
                if (dn != null) break;
                return null;
            }
            try {
                dn = this.dnQueue.poll(100L, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                Debug.debugException(e);
                if (!(e instanceof InterruptedException)) continue;
                Thread.currentThread().interrupt();
            }
        }
        if (this.pwpStateOperation == null) {
            return new PasswordPolicyStateExtendedRequest(dn, new PasswordPolicyStateOperation[0]);
        }
        return new PasswordPolicyStateExtendedRequest(dn, this.pwpStateOperation);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void process(@NotNull PasswordPolicyStateExtendedRequest request) {
        LDAPConnection conn;
        try {
            conn = this.pool.getConnection();
        } catch (LDAPException le) {
            Debug.debugException(le);
            this.handleResult(request, le);
            return;
        }
        boolean alreadyReleased = false;
        boolean releaseAsDefunct = true;
        try {
            PasswordPolicyStateExtendedResult result;
            if (this.rateLimiter != null) {
                this.rateLimiter.await();
            }
            try {
                result = (PasswordPolicyStateExtendedResult)conn.processExtendedOperation(request);
            } catch (LDAPException le) {
                Debug.debugException(le);
                try {
                    result = new PasswordPolicyStateExtendedResult(new ExtendedResult(le));
                } catch (LDAPException le2) {
                    Debug.debugException(le2);
                    result = null;
                }
            }
            if (result != null && result.getResultCode().isConnectionUsable()) {
                this.handleResult(request, result);
                releaseAsDefunct = false;
                return;
            }
            try {
                alreadyReleased = true;
                conn = this.pool.replaceDefunctConnection(conn);
                alreadyReleased = false;
            } catch (LDAPException le) {
                Debug.debugException(le);
                this.handleResult(request, le);
                if (!alreadyReleased) {
                    if (releaseAsDefunct) {
                        this.pool.releaseDefunctConnection(conn);
                    } else {
                        this.pool.releaseConnection(conn);
                    }
                }
                return;
            }
            try {
                result = (PasswordPolicyStateExtendedResult)conn.processExtendedOperation(request);
            } catch (LDAPException le) {
                Debug.debugException(le);
                try {
                    result = new PasswordPolicyStateExtendedResult(new ExtendedResult(le));
                } catch (LDAPException le2) {
                    Debug.debugException(le2);
                    this.handleResult(request, le);
                    if (!alreadyReleased) {
                        if (releaseAsDefunct) {
                            this.pool.releaseDefunctConnection(conn);
                        } else {
                            this.pool.releaseConnection(conn);
                        }
                    }
                    return;
                }
            }
            if (result.getResultCode().isConnectionUsable()) {
                releaseAsDefunct = false;
            }
            this.handleResult(request, result);
        } finally {
            if (!alreadyReleased) {
                if (releaseAsDefunct) {
                    this.pool.releaseDefunctConnection(conn);
                } else {
                    this.pool.releaseConnection(conn);
                }
            }
        }
    }

    private void handleResult(@NotNull PasswordPolicyStateExtendedRequest request, @NotNull LDAPException le) {
        try {
            PasswordPolicyStateExtendedResult result = new PasswordPolicyStateExtendedResult(new ExtendedResult(le));
            this.handleResult(request, result);
            return;
        } catch (Exception e) {
            Debug.debugException(e);
            this.handleResult(this.createResultEntry(request, le.toLDAPResult()), true);
            return;
        }
    }

    private void handleResult(@NotNull PasswordPolicyStateExtendedRequest request, @NotNull PasswordPolicyStateExtendedResult result) {
        this.handleResult(this.createResultEntry(request, result), result.getResultCode() != ResultCode.SUCCESS);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void handleMessage(@NotNull String message, boolean isFailure) {
        LDIFWriter lDIFWriter = this.outputWriter;
        synchronized (lDIFWriter) {
            try {
                this.outputWriter.writeComment(message, true, true);
                this.outputWriter.flush();
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
        if (isFailure && this.rejectWriter != null) {
            lDIFWriter = this.rejectWriter;
            synchronized (lDIFWriter) {
                try {
                    this.rejectWriter.writeComment(message, true, true);
                    this.rejectWriter.flush();
                } catch (Exception e) {
                    Debug.debugException(e);
                }
            }
        }
    }

    @NotNull
    private Entry createResultEntry(@NotNull PasswordPolicyStateExtendedRequest request, @NotNull LDAPResult result) {
        String[] referralURLs;
        String matchedDN;
        String diagnosticMessage;
        Entry e = new Entry(request.getUserDN());
        e.addAttribute("base-command-line", this.commandLine + " --targetDN " + StaticUtils.cleanExampleCommandLineArgument(e.getDN()));
        e.addAttribute("result-code", String.valueOf(result.getResultCode().intValue()));
        String resultCodeName = result.getResultCode().getName();
        if (resultCodeName != null) {
            e.addAttribute("result-code-name", resultCodeName);
        }
        if ((diagnosticMessage = result.getDiagnosticMessage()) != null) {
            e.addAttribute("diagnostic-message", diagnosticMessage);
        }
        if ((matchedDN = result.getMatchedDN()) != null) {
            e.addAttribute("matched-dn", matchedDN);
        }
        if ((referralURLs = result.getReferralURLs()) != null && referralURLs.length > 0) {
            e.addAttribute("referral-url", referralURLs);
        }
        if (!(result instanceof PasswordPolicyStateExtendedResult)) {
            return e;
        }
        PasswordPolicyStateExtendedResult r = (PasswordPolicyStateExtendedResult)result;
        block11: for (PasswordPolicyStateOperation o : r.getOperations()) {
            String[] values2 = o.getStringValues();
            if (values2.length == 0 && this.suppressEmptyResultOperations) continue;
            ManageAccountSubCommandType subcommandType = ManageAccountSubCommandType.forOperationType(o.getOperationType());
            String attrName = subcommandType == null ? (o.getOperationType() == 39 ? "get-password-history" : "unrecognized-operation-type-" + o.getOperationType()) : subcommandType.getPrimaryName();
            if (values2.length == 0) {
                e.addAttribute(attrName, "");
                continue;
            }
            if (subcommandType == null) {
                e.addAttribute(attrName, values2);
                continue;
            }
            switch (subcommandType) {
                case GET_ACCOUNT_USABILITY_NOTICES: {
                    String[] notices = new String[values2.length];
                    for (int i = 0; i < values2.length; ++i) {
                        try {
                            notices[i] = new PasswordPolicyStateAccountUsabilityNotice(values2[i]).getMessage();
                            continue;
                        } catch (Exception ex) {
                            Debug.debugException(ex);
                            notices[i] = values2[i];
                        }
                    }
                    e.addAttribute(attrName, notices);
                    continue block11;
                }
                case GET_ACCOUNT_USABILITY_WARNINGS: {
                    String[] warnings = new String[values2.length];
                    for (int i = 0; i < values2.length; ++i) {
                        try {
                            warnings[i] = new PasswordPolicyStateAccountUsabilityWarning(values2[i]).getMessage();
                            continue;
                        } catch (Exception ex) {
                            Debug.debugException(ex);
                            warnings[i] = values2[i];
                        }
                    }
                    e.addAttribute(attrName, warnings);
                    continue block11;
                }
                case GET_ACCOUNT_USABILITY_ERRORS: {
                    String[] errors = new String[values2.length];
                    for (int i = 0; i < values2.length; ++i) {
                        try {
                            errors[i] = new PasswordPolicyStateAccountUsabilityError(values2[i]).getMessage();
                            continue;
                        } catch (Exception ex) {
                            Debug.debugException(ex);
                            errors[i] = values2[i];
                        }
                    }
                    e.addAttribute(attrName, errors);
                    continue block11;
                }
            }
            e.addAttribute(attrName, values2);
        }
        return e;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void handleResult(@NotNull Entry resultEntry, boolean isFailure) {
        LDIFWriter lDIFWriter = this.outputWriter;
        synchronized (lDIFWriter) {
            try {
                this.outputWriter.writeEntry(resultEntry);
                this.outputWriter.flush();
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
        if (isFailure && this.rejectWriter != null) {
            lDIFWriter = this.rejectWriter;
            synchronized (lDIFWriter) {
                try {
                    this.rejectWriter.writeEntry(resultEntry);
                    this.rejectWriter.flush();
                } catch (Exception e) {
                    Debug.debugException(e);
                }
            }
        }
    }

    @NotNull
    private PasswordPolicyStateOperation createPasswordPolicyStateOperation(@NotNull StringBuilder commandBuffer) throws LDAPException {
        SubCommand subcommand = this.parser.getSelectedSubCommand();
        if (subcommand == null) {
            throw new LDAPException(ResultCode.PARAM_ERROR, ToolMessages.ERR_MANAGE_ACCT_PROCESSOR_NO_SUBCOMMAND.get(this.manageAccount.getToolName()));
        }
        ManageAccountSubCommandType subcommandType = ManageAccountSubCommandType.forName(subcommand.getPrimaryName());
        if (subcommandType == null) {
            throw new LDAPException(ResultCode.LOCAL_ERROR, ToolMessages.ERR_MANAGE_ACCT_PROCESSOR_UNSUPPORTED_SUBCOMMAND.get(subcommand.getPrimaryName(), this.manageAccount.getToolName()));
        }
        commandBuffer.append(this.manageAccount.getToolName());
        commandBuffer.append(' ');
        commandBuffer.append(subcommandType.getPrimaryName());
        switch (subcommandType) {
            case GET_ALL: {
                return null;
            }
            case GET_PASSWORD_POLICY_DN: {
                return PasswordPolicyStateOperation.createGetPasswordPolicyDNOperation();
            }
            case GET_ACCOUNT_IS_USABLE: {
                return PasswordPolicyStateOperation.createGetAccountIsUsableOperation();
            }
            case GET_ACCOUNT_USABILITY_NOTICES: {
                return PasswordPolicyStateOperation.createGetAccountUsabilityNoticesOperation();
            }
            case GET_ACCOUNT_USABILITY_WARNINGS: {
                return PasswordPolicyStateOperation.createGetAccountUsabilityWarningsOperation();
            }
            case GET_ACCOUNT_USABILITY_ERRORS: {
                return PasswordPolicyStateOperation.createGetAccountUsabilityErrorsOperation();
            }
            case GET_PASSWORD_CHANGED_TIME: {
                return PasswordPolicyStateOperation.createGetPasswordChangedTimeOperation();
            }
            case SET_PASSWORD_CHANGED_TIME: {
                return PasswordPolicyStateOperation.createSetPasswordChangedTimeOperation(ManageAccountProcessor.getDate(subcommand, commandBuffer));
            }
            case CLEAR_PASSWORD_CHANGED_TIME: {
                return PasswordPolicyStateOperation.createClearPasswordChangedTimeOperation();
            }
            case GET_ACCOUNT_IS_DISABLED: {
                return PasswordPolicyStateOperation.createGetAccountDisabledStateOperation();
            }
            case SET_ACCOUNT_IS_DISABLED: {
                return PasswordPolicyStateOperation.createSetAccountDisabledStateOperation(ManageAccountProcessor.getBoolean(subcommand, commandBuffer));
            }
            case CLEAR_ACCOUNT_IS_DISABLED: {
                return PasswordPolicyStateOperation.createClearAccountDisabledStateOperation();
            }
            case GET_ACCOUNT_ACTIVATION_TIME: {
                return PasswordPolicyStateOperation.createGetAccountActivationTimeOperation();
            }
            case SET_ACCOUNT_ACTIVATION_TIME: {
                return PasswordPolicyStateOperation.createSetAccountActivationTimeOperation(ManageAccountProcessor.getDate(subcommand, commandBuffer));
            }
            case CLEAR_ACCOUNT_ACTIVATION_TIME: {
                return PasswordPolicyStateOperation.createClearAccountActivationTimeOperation();
            }
            case GET_SECONDS_UNTIL_ACCOUNT_ACTIVATION: {
                return PasswordPolicyStateOperation.createGetSecondsUntilAccountActivationOperation();
            }
            case GET_ACCOUNT_IS_NOT_YET_ACTIVE: {
                return PasswordPolicyStateOperation.createGetAccountIsNotYetActiveOperation();
            }
            case GET_ACCOUNT_EXPIRATION_TIME: {
                return PasswordPolicyStateOperation.createGetAccountExpirationTimeOperation();
            }
            case SET_ACCOUNT_EXPIRATION_TIME: {
                return PasswordPolicyStateOperation.createSetAccountExpirationTimeOperation(ManageAccountProcessor.getDate(subcommand, commandBuffer));
            }
            case CLEAR_ACCOUNT_EXPIRATION_TIME: {
                return PasswordPolicyStateOperation.createClearAccountExpirationTimeOperation();
            }
            case GET_SECONDS_UNTIL_ACCOUNT_EXPIRATION: {
                return PasswordPolicyStateOperation.createGetSecondsUntilAccountExpirationOperation();
            }
            case GET_ACCOUNT_IS_EXPIRED: {
                return PasswordPolicyStateOperation.createGetAccountIsExpiredOperation();
            }
            case GET_PASSWORD_EXPIRATION_WARNED_TIME: {
                return PasswordPolicyStateOperation.createGetPasswordExpirationWarnedTimeOperation();
            }
            case SET_PASSWORD_EXPIRATION_WARNED_TIME: {
                return PasswordPolicyStateOperation.createSetPasswordExpirationWarnedTimeOperation(ManageAccountProcessor.getDate(subcommand, commandBuffer));
            }
            case CLEAR_PASSWORD_EXPIRATION_WARNED_TIME: {
                return PasswordPolicyStateOperation.createClearPasswordExpirationWarnedTimeOperation();
            }
            case GET_SECONDS_UNTIL_PASSWORD_EXPIRATION_WARNING: {
                return PasswordPolicyStateOperation.createGetSecondsUntilPasswordExpirationWarningOperation();
            }
            case GET_PASSWORD_EXPIRATION_TIME: {
                return PasswordPolicyStateOperation.createGetPasswordExpirationTimeOperation();
            }
            case GET_SECONDS_UNTIL_PASSWORD_EXPIRATION: {
                return PasswordPolicyStateOperation.createGetSecondsUntilPasswordExpirationOperation();
            }
            case GET_PASSWORD_IS_EXPIRED: {
                return PasswordPolicyStateOperation.createGetPasswordIsExpiredOperation();
            }
            case GET_ACCOUNT_IS_FAILURE_LOCKED: {
                return PasswordPolicyStateOperation.createGetAccountIsFailureLockedOperation();
            }
            case SET_ACCOUNT_IS_FAILURE_LOCKED: {
                return PasswordPolicyStateOperation.createSetAccountIsFailureLockedOperation(ManageAccountProcessor.getBoolean(subcommand, commandBuffer));
            }
            case GET_FAILURE_LOCKOUT_TIME: {
                return PasswordPolicyStateOperation.createGetFailureLockoutTimeOperation();
            }
            case GET_SECONDS_UNTIL_AUTHENTICATION_FAILURE_UNLOCK: {
                return PasswordPolicyStateOperation.createGetSecondsUntilAuthenticationFailureUnlockOperation();
            }
            case GET_AUTHENTICATION_FAILURE_TIMES: {
                return PasswordPolicyStateOperation.createGetAuthenticationFailureTimesOperation();
            }
            case ADD_AUTHENTICATION_FAILURE_TIME: {
                return PasswordPolicyStateOperation.createAddAuthenticationFailureTimeOperation(ManageAccountProcessor.getDates(subcommand, commandBuffer));
            }
            case SET_AUTHENTICATION_FAILURE_TIMES: {
                return PasswordPolicyStateOperation.createSetAuthenticationFailureTimesOperation(ManageAccountProcessor.getDates(subcommand, commandBuffer));
            }
            case CLEAR_AUTHENTICATION_FAILURE_TIMES: {
                return PasswordPolicyStateOperation.createClearAuthenticationFailureTimesOperation();
            }
            case GET_REMAINING_AUTHENTICATION_FAILURE_COUNT: {
                return PasswordPolicyStateOperation.createGetRemainingAuthenticationFailureCountOperation();
            }
            case GET_ACCOUNT_IS_IDLE_LOCKED: {
                return PasswordPolicyStateOperation.createGetAccountIsIdleLockedOperation();
            }
            case GET_SECONDS_UNTIL_IDLE_LOCKOUT: {
                return PasswordPolicyStateOperation.createGetSecondsUntilIdleLockoutOperation();
            }
            case GET_IDLE_LOCKOUT_TIME: {
                return PasswordPolicyStateOperation.createGetIdleLockoutTimeOperation();
            }
            case GET_MUST_CHANGE_PASSWORD: {
                return PasswordPolicyStateOperation.createGetPasswordResetStateOperation();
            }
            case SET_MUST_CHANGE_PASSWORD: {
                return PasswordPolicyStateOperation.createSetPasswordResetStateOperation(ManageAccountProcessor.getBoolean(subcommand, commandBuffer));
            }
            case CLEAR_MUST_CHANGE_PASSWORD: {
                return PasswordPolicyStateOperation.createClearPasswordResetStateOperation();
            }
            case GET_ACCOUNT_IS_PASSWORD_RESET_LOCKED: {
                return PasswordPolicyStateOperation.createGetAccountIsResetLockedOperation();
            }
            case GET_SECONDS_UNTIL_PASSWORD_RESET_LOCKOUT: {
                return PasswordPolicyStateOperation.createGetSecondsUntilPasswordResetLockoutOperation();
            }
            case GET_PASSWORD_RESET_LOCKOUT_TIME: {
                return PasswordPolicyStateOperation.createGetResetLockoutTimeOperation();
            }
            case GET_LAST_LOGIN_TIME: {
                return PasswordPolicyStateOperation.createGetLastLoginTimeOperation();
            }
            case SET_LAST_LOGIN_TIME: {
                return PasswordPolicyStateOperation.createSetLastLoginTimeOperation(ManageAccountProcessor.getDate(subcommand, commandBuffer));
            }
            case CLEAR_LAST_LOGIN_TIME: {
                return PasswordPolicyStateOperation.createClearLastLoginTimeOperation();
            }
            case GET_LAST_LOGIN_IP_ADDRESS: {
                return PasswordPolicyStateOperation.createGetLastLoginIPAddressOperation();
            }
            case SET_LAST_LOGIN_IP_ADDRESS: {
                return PasswordPolicyStateOperation.createSetLastLoginIPAddressOperation(ManageAccountProcessor.getString(subcommand, commandBuffer));
            }
            case CLEAR_LAST_LOGIN_IP_ADDRESS: {
                return PasswordPolicyStateOperation.createClearLastLoginIPAddressOperation();
            }
            case GET_GRACE_LOGIN_USE_TIMES: {
                return PasswordPolicyStateOperation.createGetGraceLoginUseTimesOperation();
            }
            case ADD_GRACE_LOGIN_USE_TIME: {
                return PasswordPolicyStateOperation.createAddGraceLoginUseTimeOperation(ManageAccountProcessor.getDates(subcommand, commandBuffer));
            }
            case SET_GRACE_LOGIN_USE_TIMES: {
                return PasswordPolicyStateOperation.createSetGraceLoginUseTimesOperation(ManageAccountProcessor.getDates(subcommand, commandBuffer));
            }
            case CLEAR_GRACE_LOGIN_USE_TIMES: {
                return PasswordPolicyStateOperation.createClearGraceLoginUseTimesOperation();
            }
            case GET_REMAINING_GRACE_LOGIN_COUNT: {
                return PasswordPolicyStateOperation.createGetRemainingGraceLoginCountOperation();
            }
            case GET_PASSWORD_CHANGED_BY_REQUIRED_TIME: {
                return PasswordPolicyStateOperation.createGetPasswordChangedByRequiredTimeOperation();
            }
            case SET_PASSWORD_CHANGED_BY_REQUIRED_TIME: {
                return PasswordPolicyStateOperation.createSetPasswordChangedByRequiredTimeOperation(ManageAccountProcessor.getDate(subcommand, commandBuffer));
            }
            case CLEAR_PASSWORD_CHANGED_BY_REQUIRED_TIME: {
                return PasswordPolicyStateOperation.createClearPasswordChangedByRequiredTimeOperation();
            }
            case GET_SECONDS_UNTIL_REQUIRED_PASSWORD_CHANGE_TIME: {
                return PasswordPolicyStateOperation.createGetSecondsUntilRequiredChangeTimeOperation();
            }
            case GET_PASSWORD_HISTORY_COUNT: {
                return PasswordPolicyStateOperation.createGetPasswordHistoryCountOperation();
            }
            case CLEAR_PASSWORD_HISTORY: {
                return PasswordPolicyStateOperation.createClearPasswordHistoryOperation();
            }
            case GET_HAS_RETIRED_PASSWORD: {
                return PasswordPolicyStateOperation.createHasRetiredPasswordOperation();
            }
            case GET_PASSWORD_RETIRED_TIME: {
                return PasswordPolicyStateOperation.createGetPasswordRetiredTimeOperation();
            }
            case GET_RETIRED_PASSWORD_EXPIRATION_TIME: {
                return PasswordPolicyStateOperation.createGetRetiredPasswordExpirationTimeOperation();
            }
            case CLEAR_RETIRED_PASSWORD: {
                return PasswordPolicyStateOperation.createPurgeRetiredPasswordOperation();
            }
            case GET_AVAILABLE_SASL_MECHANISMS: {
                return PasswordPolicyStateOperation.createGetAvailableSASLMechanismsOperation();
            }
            case GET_AVAILABLE_OTP_DELIVERY_MECHANISMS: {
                return PasswordPolicyStateOperation.createGetAvailableOTPDeliveryMechanismsOperation();
            }
            case GET_HAS_TOTP_SHARED_SECRET: {
                return PasswordPolicyStateOperation.createHasTOTPSharedSecretOperation();
            }
            case ADD_TOTP_SHARED_SECRET: {
                return PasswordPolicyStateOperation.createAddTOTPSharedSecretOperation(ManageAccountProcessor.getStrings(subcommand, commandBuffer));
            }
            case REMOVE_TOTP_SHARED_SECRET: {
                return PasswordPolicyStateOperation.createRemoveTOTPSharedSecretOperation(ManageAccountProcessor.getStrings(subcommand, commandBuffer));
            }
            case SET_TOTP_SHARED_SECRETS: {
                return PasswordPolicyStateOperation.createSetTOTPSharedSecretsOperation(ManageAccountProcessor.getStrings(subcommand, commandBuffer));
            }
            case CLEAR_TOTP_SHARED_SECRETS: {
                return PasswordPolicyStateOperation.createClearTOTPSharedSecretsOperation();
            }
            case GET_HAS_REGISTERED_YUBIKEY_PUBLIC_ID: {
                return PasswordPolicyStateOperation.createHasYubiKeyPublicIDOperation();
            }
            case GET_REGISTERED_YUBIKEY_PUBLIC_IDS: {
                return PasswordPolicyStateOperation.createGetRegisteredYubiKeyPublicIDsOperation();
            }
            case ADD_REGISTERED_YUBIKEY_PUBLIC_ID: {
                return PasswordPolicyStateOperation.createAddRegisteredYubiKeyPublicIDOperation(ManageAccountProcessor.getStrings(subcommand, commandBuffer));
            }
            case REMOVE_REGISTERED_YUBIKEY_PUBLIC_ID: {
                return PasswordPolicyStateOperation.createRemoveRegisteredYubiKeyPublicIDOperation(ManageAccountProcessor.getStrings(subcommand, commandBuffer));
            }
            case SET_REGISTERED_YUBIKEY_PUBLIC_IDS: {
                return PasswordPolicyStateOperation.createSetRegisteredYubiKeyPublicIDsOperation(ManageAccountProcessor.getStrings(subcommand, commandBuffer));
            }
            case CLEAR_REGISTERED_YUBIKEY_PUBLIC_IDS: {
                return PasswordPolicyStateOperation.createClearRegisteredYubiKeyPublicIDsOperation();
            }
            case GET_HAS_STATIC_PASSWORD: {
                return PasswordPolicyStateOperation.createHasStaticPasswordOperation();
            }
            case GET_LAST_BIND_PASSWORD_VALIDATION_TIME: {
                return PasswordPolicyStateOperation.createGetLastBindPasswordValidationTimeOperation();
            }
            case GET_SECONDS_SINCE_LAST_BIND_PASSWORD_VALIDATION: {
                return PasswordPolicyStateOperation.createGetSecondsSinceLastBindPasswordValidationOperation();
            }
            case SET_LAST_BIND_PASSWORD_VALIDATION_TIME: {
                return PasswordPolicyStateOperation.createSetLastBindPasswordValidationTimeOperation(ManageAccountProcessor.getDate(subcommand, commandBuffer));
            }
            case CLEAR_LAST_BIND_PASSWORD_VALIDATION_TIME: {
                return PasswordPolicyStateOperation.createClearLastBindPasswordValidationTimeOperation();
            }
            case GET_ACCOUNT_IS_VALIDATION_LOCKED: {
                return PasswordPolicyStateOperation.createGetAccountIsValidationLockedOperation();
            }
            case SET_ACCOUNT_IS_VALIDATION_LOCKED: {
                return PasswordPolicyStateOperation.createSetAccountIsValidationLockedOperation(ManageAccountProcessor.getBoolean(subcommand, commandBuffer));
            }
            case GET_RECENT_LOGIN_HISTORY: {
                return PasswordPolicyStateOperation.createGetRecentLoginHistoryOperation();
            }
            case CLEAR_RECENT_LOGIN_HISTORY: {
                return PasswordPolicyStateOperation.createClearRecentLoginHistoryOperation();
            }
        }
        throw new LDAPException(ResultCode.LOCAL_ERROR, ToolMessages.ERR_MANAGE_ACCT_PROCESSOR_UNSUPPORTED_SUBCOMMAND.get(subcommand.getPrimaryName(), this.manageAccount.getToolName()));
    }

    private static boolean getBoolean(@NotNull SubCommand subcommand, @NotNull StringBuilder commandBuffer) {
        ArgumentParser parser = subcommand.getArgumentParser();
        BooleanValueArgument arg = parser.getBooleanValueArgument("operationValue");
        boolean booleanValue = arg.getValue();
        if (arg.isPresent()) {
            commandBuffer.append(' ');
            commandBuffer.append(arg.getIdentifierString());
            commandBuffer.append(' ');
            commandBuffer.append(booleanValue);
        }
        return booleanValue;
    }

    @NotNull
    private static Date getDate(@NotNull SubCommand subcommand, @NotNull StringBuilder commandBuffer) {
        ArgumentParser parser = subcommand.getArgumentParser();
        TimestampArgument arg = parser.getTimestampArgument("operationValue");
        Date dateValue = arg.getValue();
        if (arg.isPresent()) {
            commandBuffer.append(' ');
            commandBuffer.append(arg.getIdentifierString());
            commandBuffer.append(' ');
            commandBuffer.append(StaticUtils.encodeGeneralizedTime(dateValue));
        }
        return dateValue;
    }

    @NotNull
    private static Date[] getDates(@NotNull SubCommand subcommand, @NotNull StringBuilder commandBuffer) {
        ArgumentParser parser = subcommand.getArgumentParser();
        TimestampArgument arg = parser.getTimestampArgument("operationValue");
        List<Date> dateList = arg.getValues();
        Date[] dateArray = new Date[dateList.size()];
        dateList.toArray(dateArray);
        if (arg.isPresent()) {
            for (Date d : dateArray) {
                commandBuffer.append(' ');
                commandBuffer.append(arg.getIdentifierString());
                commandBuffer.append(' ');
                commandBuffer.append(StaticUtils.encodeGeneralizedTime(d));
            }
        }
        return dateArray;
    }

    @NotNull
    private static String getString(@NotNull SubCommand subcommand, @NotNull StringBuilder commandBuffer) {
        ArgumentParser parser = subcommand.getArgumentParser();
        StringArgument arg = parser.getStringArgument("operationValue");
        String stringValue = arg.getValue();
        if (arg.isPresent()) {
            commandBuffer.append(' ');
            commandBuffer.append(arg.getIdentifierString());
            commandBuffer.append(' ');
            commandBuffer.append(StaticUtils.cleanExampleCommandLineArgument(stringValue));
        }
        return stringValue;
    }

    @NotNull
    private static String[] getStrings(@NotNull SubCommand subcommand, @NotNull StringBuilder commandBuffer) {
        ArgumentParser parser = subcommand.getArgumentParser();
        StringArgument arg = parser.getStringArgument("operationValue");
        List<String> stringList = arg.getValues();
        String[] stringArray = new String[stringList.size()];
        stringList.toArray(stringArray);
        if (arg.isPresent()) {
            for (String s : stringArray) {
                commandBuffer.append(' ');
                commandBuffer.append(arg.getIdentifierString());
                commandBuffer.append(' ');
                commandBuffer.append(StaticUtils.cleanExampleCommandLineArgument(s));
            }
        }
        return stringArray;
    }

    void waitForCompletion() {
        if (this.dnQueue == null) {
            return;
        }
        while (!this.manageAccount.cancelRequested()) {
            if (this.manageAccount.allDNsProvided() && this.dnQueue.peek() == null) {
                for (ManageAccountProcessorThread t2 : this.processorThreads) {
                    try {
                        t2.join();
                    } catch (Exception e) {
                        Debug.debugException(e);
                        if (!(e instanceof InterruptedException)) continue;
                        Thread.currentThread().interrupt();
                    }
                }
                return;
            }
            try {
                Thread.sleep(10L);
                continue;
            } catch (Exception e) {
                Debug.debugException(e);
                continue;
            }
            break;
        }
        return;
    }
}

