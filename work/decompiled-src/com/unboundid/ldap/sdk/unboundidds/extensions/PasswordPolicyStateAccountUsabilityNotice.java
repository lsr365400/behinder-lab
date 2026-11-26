/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.extensions;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.unboundidds.extensions.ExtOpMessages;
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
public final class PasswordPolicyStateAccountUsabilityNotice
implements Serializable {
    public static final int NOTICE_TYPE_OUTSTANDING_RETIRED_PASSWORD = 1;
    @NotNull
    public static final String NOTICE_NAME_OUTSTANDING_RETIRED_PASSWORD = "outstanding-retired-password";
    public static final int NOTICE_TYPE_OUTSTANDING_ONE_TIME_PASSWORD = 2;
    @NotNull
    public static final String NOTICE_NAME_OUTSTANDING_ONE_TIME_PASSWORD = "outstanding-one-time-password";
    public static final int NOTICE_TYPE_OUTSTANDING_PASSWORD_RESET_TOKEN = 3;
    @NotNull
    public static final String NOTICE_NAME_OUTSTANDING_PASSWORD_RESET_TOKEN = "outstanding-password-reset-token";
    public static final int NOTICE_TYPE_IN_MINIMUM_PASSWORD_AGE = 4;
    @NotNull
    public static final String NOTICE_NAME_IN_MINIMUM_PASSWORD_AGE = "in-minimum-password-age";
    public static final int NOTICE_TYPE_NO_STATIC_PASSWORD = 5;
    @NotNull
    public static final String NOTICE_NAME_NO_STATIC_PASSWORD = "no-static-password";
    public static final int NOTICE_TYPE_TOO_MANY_OUTSTANDING_BIND_FAILURES = 6;
    @NotNull
    public static final String NOTICE_NAME_TOO_MANY_OUTSTANDING_BIND_FAILURES = "too-many-outstanding-bind-failures";
    private static final long serialVersionUID = 6147730018701385799L;
    private final int intValue;
    @Nullable
    private final String message;
    @NotNull
    private final String name;
    @NotNull
    private final String stringRepresentation;

    public PasswordPolicyStateAccountUsabilityNotice(int intValue, @NotNull String name, @Nullable String message) {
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

    public PasswordPolicyStateAccountUsabilityNotice(@NotNull String stringRepresentation) throws LDAPException {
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
                throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_PWP_STATE_ACCOUNT_USABILITY_NOTICE_CANNOT_DECODE.get(stringRepresentation, ExtOpMessages.ERR_PWP_STATE_ACCOUNT_USABILITY_NOTICE_NO_CODE.get()));
            }
            if (n == null) {
                throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_PWP_STATE_ACCOUNT_USABILITY_NOTICE_CANNOT_DECODE.get(stringRepresentation, ExtOpMessages.ERR_PWP_STATE_ACCOUNT_USABILITY_NOTICE_NO_NAME.get()));
            }
            this.intValue = i;
            this.name = n;
            this.message = m;
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.DECODING_ERROR, ExtOpMessages.ERR_PWP_STATE_ACCOUNT_USABILITY_NOTICE_CANNOT_DECODE.get(stringRepresentation, StaticUtils.getExceptionMessage(e)), e);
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

