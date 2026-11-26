/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.controls;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.controls.ControlMessages;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.io.Serializable;
import java.util.StringTokenizer;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class AuthenticationFailureReason
implements Serializable {
    public static final int FAILURE_TYPE_ACCOUNT_NOT_USABLE = 1;
    @NotNull
    public static final String FAILURE_NAME_ACCOUNT_NOT_USABLE = "account-not-usable";
    public static final int FAILURE_TYPE_CANNOT_ASSIGN_CLIENT_CONNECTION_POLICY = 3;
    @NotNull
    public static final String FAILURE_NAME_CANNOT_ASSIGN_CLIENT_CONNECTION_POLICY = "cannot-assign-client-connection-policy";
    public static final int FAILURE_TYPE_CANNOT_IDENTIFY_USER = 4;
    @NotNull
    public static final String FAILURE_NAME_CANNOT_IDENTIFY_USER = "cannot-identify-user";
    public static final int FAILURE_TYPE_CONSTRAINT_VIOLATION = 5;
    @NotNull
    public static final String FAILURE_NAME_CONSTRAINT_VIOLATION = "constraint-violation";
    public static final int FAILURE_TYPE_CONTROL_PROBLEM = 6;
    @NotNull
    public static final String FAILURE_NAME_CONTROL_PROBLEM = "control-problem";
    public static final int FAILURE_TYPE_IMPROPER_SASL_CREDENTIALS = 7;
    @NotNull
    public static final String FAILURE_NAME_IMPROPER_SASL_CREDENTIALS = "improper-sasl-credentials";
    public static final int FAILURE_TYPE_INSUFFICIENT_ACCESS_RIGHTS = 8;
    @NotNull
    public static final String FAILURE_NAME_INSUFFICIENT_ACCESS_RIGHTS = "insufficient-access-rights";
    public static final int FAILURE_TYPE_INVALID_CREDENTIALS = 9;
    @NotNull
    public static final String FAILURE_NAME_INVALID_CREDENTIALS = "invalid-credentials";
    public static final int FAILURE_TYPE_LOCKDOWN_MODE = 10;
    @NotNull
    public static final String FAILURE_NAME_LOCKDOWN_MODE = "lockdown-mode";
    public static final int FAILURE_TYPE_SECURE_AUTHENTICATION_REQUIRED = 11;
    @NotNull
    public static final String FAILURE_NAME_SECURE_AUTHENTICATION_REQUIRED = "secure-authentication-required";
    public static final int FAILURE_TYPE_SERVER_ERROR = 12;
    @NotNull
    public static final String FAILURE_NAME_SERVER_ERROR = "server-error";
    public static final int FAILURE_TYPE_THIRD_PARTY_SASL_AUTHENTICATION_FAILURE = 13;
    @NotNull
    public static final String FAILURE_NAME_THIRD_PARTY_SASL_AUTHENTICATION_FAILURE = "third-party-sasl-authentication-failure";
    public static final int FAILURE_TYPE_UNAVAILABLE_AUTHENTICATION_TYPE = 14;
    @NotNull
    public static final String FAILURE_NAME_UNAVAILABLE_AUTHENTICATION_TYPE = "unavailable-authentication-type";
    public static final int FAILURE_TYPE_OTHER = 15;
    @NotNull
    public static final String FAILURE_NAME_OTHER = "other";
    public static final int FAILURE_TYPE_PASSWORD_FAILED_VALIDATION = 16;
    @NotNull
    public static final String FAILURE_NAME_PASSWORD_FAILED_VALIDATION = "password-failed-validation";
    public static final int FAILURE_TYPE_SECURITY_PROBLEM = 17;
    @NotNull
    public static final String FAILURE_NAME_SECURITY_PROBLEM = "security-problem";
    public static final int FAILURE_TYPE_PASS_THROUGH_AUTH_FAILURE = 18;
    @NotNull
    public static final String FAILURE_NAME_PASS_THROUGH_AUTH_FAILURE = "pass-through-authentication-failure";
    private static final long serialVersionUID = 534691737103560809L;
    private final int intValue;
    @Nullable
    private final String message;
    @NotNull
    private final String name;
    @NotNull
    private final String stringRepresentation;

    public AuthenticationFailureReason(int intValue, @NotNull String name, @Nullable String message) {
        Validator.ensureNotNull(name);
        this.intValue = intValue;
        this.name = name;
        this.message = message;
        StringBuilder buffer = new StringBuilder();
        buffer.append("code=");
        buffer.append(intValue);
        buffer.append("\tname=");
        buffer.append(name);
        if (message != null) {
            buffer.append("\tmessage=");
            buffer.append(message);
        }
        this.stringRepresentation = buffer.toString();
    }

    public AuthenticationFailureReason(@NotNull String stringRepresentation) throws LDAPException {
        this.stringRepresentation = stringRepresentation;
        try {
            Integer i = null;
            String n = null;
            String m = null;
            StringTokenizer tokenizer = new StringTokenizer(stringRepresentation, "\t");
            while (tokenizer.hasMoreTokens()) {
                String token = tokenizer.nextToken();
                int equalPos = token.indexOf(61);
                String fieldName = token.substring(0, equalPos);
                String fieldValue = token.substring(equalPos + 1);
                if (fieldName.equals("code")) {
                    i = Integer.valueOf(fieldValue);
                    continue;
                }
                if (fieldName.equals("name")) {
                    n = fieldValue;
                    continue;
                }
                if (!fieldName.equals("message")) continue;
                m = fieldValue;
            }
            if (i == null) {
                throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_AUTH_FAILURE_REASON_CANNOT_DECODE.get(stringRepresentation, ControlMessages.ERR_AUTH_FAILURE_REASON_NO_CODE.get()));
            }
            if (n == null) {
                throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_AUTH_FAILURE_REASON_CANNOT_DECODE.get(stringRepresentation, ControlMessages.ERR_AUTH_FAILURE_REASON_NO_NAME.get()));
            }
            this.intValue = i;
            this.name = n;
            this.message = m;
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ControlMessages.ERR_AUTH_FAILURE_REASON_CANNOT_DECODE.get(stringRepresentation, StaticUtils.getExceptionMessage(e)), e);
        }
    }

    public int getIntValue() {
        return this.intValue;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @Nullable
    public String getMessage() {
        return this.message;
    }

    @NotNull
    public String toString() {
        return this.stringRepresentation;
    }
}

