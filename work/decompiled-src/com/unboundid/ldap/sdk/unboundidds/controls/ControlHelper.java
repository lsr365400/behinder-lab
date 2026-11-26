/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.controls;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.unboundidds.controls.AccountUsableResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.AssuredReplicationResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GeneratePasswordResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetAuthorizationEntryResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetBackendSetIDResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetPasswordPolicyStateIssuesResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetRecentLoginHistoryResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetServerIDResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.GetUserResourceLimitsResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.InteractiveTransactionSpecificationResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.IntermediateClientResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.JoinResultControl;
import com.unboundid.ldap.sdk.unboundidds.controls.MatchingEntryCountResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.PasswordPolicyResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.PasswordValidationDetailsResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.SoftDeleteResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.TransactionSettingsResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.UniquenessResponseControl;
import com.unboundid.ldap.sdk.unboundidds.controls.UnsolicitedCancelResponseControl;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@InternalUseOnly
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ControlHelper {
    private ControlHelper() {
    }

    @InternalUseOnly
    public static void registerDefaultResponseControls() {
        Control.registerDecodeableControl("1.3.6.1.4.1.42.2.27.9.5.8", new AccountUsableResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.29", new AssuredReplicationResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.59", new GeneratePasswordResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.6", new GetAuthorizationEntryResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.34", new GetBackendSetIDResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.47", new GetPasswordPolicyStateIssuesResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.62", new GetRecentLoginHistoryResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.15", new GetServerIDResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.26", new GetUserResourceLimitsResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.2", new IntermediateClientResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.4", new InteractiveTransactionSpecificationResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.9", new JoinResultControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.37", new MatchingEntryCountResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.42.2.27.8.5.1", new PasswordPolicyResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.41", new PasswordValidationDetailsResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.21", new SoftDeleteResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.39", new TransactionSettingsResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.7", new UnsolicitedCancelResponseControl());
        Control.registerDecodeableControl("1.3.6.1.4.1.30221.2.5.53", new UniquenessResponseControl());
    }
}

