/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.asn1.ASN1BufferSequence;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.protocol.LDAPMessage;
import com.unboundid.ldap.protocol.LDAPResponse;
import com.unboundid.ldap.protocol.ProtocolOp;
import com.unboundid.ldap.sdk.AsyncCompareHelper;
import com.unboundid.ldap.sdk.AsyncCompareResultListener;
import com.unboundid.ldap.sdk.AsyncRequestID;
import com.unboundid.ldap.sdk.AsyncTimeoutTimerTask;
import com.unboundid.ldap.sdk.CompareResult;
import com.unboundid.ldap.sdk.ConnectionClosedResponse;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.DisconnectType;
import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.ldap.sdk.IntermediateResponseListener;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionLogger;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPMessages;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.LDAPURL;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.ldap.sdk.ReadOnlyCompareRequest;
import com.unboundid.ldap.sdk.ResponseAcceptor;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.ToCodeArgHelper;
import com.unboundid.ldap.sdk.ToCodeHelper;
import com.unboundid.ldap.sdk.UpdatableLDAPRequest;
import com.unboundid.util.Debug;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class CompareRequest
extends UpdatableLDAPRequest
implements ReadOnlyCompareRequest,
ResponseAcceptor,
ProtocolOp {
    private static final long serialVersionUID = 6343453776330347024L;
    @NotNull
    private final LinkedBlockingQueue<LDAPResponse> responseQueue = new LinkedBlockingQueue();
    @NotNull
    private ASN1OctetString assertionValue;
    private int messageID = -1;
    @NotNull
    private String attributeName;
    @NotNull
    private String dn;

    public CompareRequest(@NotNull String dn, @NotNull String attributeName, @NotNull String assertionValue) {
        super(null);
        Validator.ensureNotNull(dn, attributeName, assertionValue);
        this.dn = dn;
        this.attributeName = attributeName;
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    public CompareRequest(@NotNull String dn, @NotNull String attributeName, @NotNull byte[] assertionValue) {
        super(null);
        Validator.ensureNotNull(dn, attributeName, assertionValue);
        this.dn = dn;
        this.attributeName = attributeName;
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    public CompareRequest(@NotNull DN dn, @NotNull String attributeName, @NotNull String assertionValue) {
        super(null);
        Validator.ensureNotNull(dn, attributeName, assertionValue);
        this.dn = dn.toString();
        this.attributeName = attributeName;
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    public CompareRequest(@NotNull DN dn, @NotNull String attributeName, @NotNull byte[] assertionValue) {
        super(null);
        Validator.ensureNotNull(dn, attributeName, assertionValue);
        this.dn = dn.toString();
        this.attributeName = attributeName;
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    public CompareRequest(@NotNull String dn, @NotNull String attributeName, @NotNull String assertionValue, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, attributeName, assertionValue);
        this.dn = dn;
        this.attributeName = attributeName;
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    public CompareRequest(@NotNull String dn, @NotNull String attributeName, @NotNull byte[] assertionValue, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, attributeName, assertionValue);
        this.dn = dn;
        this.attributeName = attributeName;
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    public CompareRequest(@NotNull DN dn, @NotNull String attributeName, @NotNull String assertionValue, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, attributeName, assertionValue);
        this.dn = dn.toString();
        this.attributeName = attributeName;
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    public CompareRequest(@NotNull DN dn, @NotNull String attributeName, @NotNull ASN1OctetString assertionValue, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, attributeName, assertionValue);
        this.dn = dn.toString();
        this.attributeName = attributeName;
        this.assertionValue = assertionValue;
    }

    public CompareRequest(@NotNull DN dn, @NotNull String attributeName, @NotNull byte[] assertionValue, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, attributeName, assertionValue);
        this.dn = dn.toString();
        this.attributeName = attributeName;
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    @Override
    @NotNull
    public String getDN() {
        return this.dn;
    }

    public void setDN(@NotNull String dn) {
        Validator.ensureNotNull(dn);
        this.dn = dn;
    }

    public void setDN(@NotNull DN dn) {
        Validator.ensureNotNull(dn);
        this.dn = dn.toString();
    }

    @Override
    @NotNull
    public String getAttributeName() {
        return this.attributeName;
    }

    public void setAttributeName(@NotNull String attributeName) {
        Validator.ensureNotNull(attributeName);
        this.attributeName = attributeName;
    }

    @Override
    @NotNull
    public String getAssertionValue() {
        return this.assertionValue.stringValue();
    }

    @Override
    @NotNull
    public byte[] getAssertionValueBytes() {
        return this.assertionValue.getValue();
    }

    @Override
    @NotNull
    public ASN1OctetString getRawAssertionValue() {
        return this.assertionValue;
    }

    public void setAssertionValue(@NotNull String assertionValue) {
        Validator.ensureNotNull(assertionValue);
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    public void setAssertionValue(@NotNull byte[] assertionValue) {
        Validator.ensureNotNull(assertionValue);
        this.assertionValue = new ASN1OctetString(assertionValue);
    }

    public void setAssertionValue(@NotNull ASN1OctetString assertionValue) {
        this.assertionValue = assertionValue;
    }

    @Override
    public byte getProtocolOpType() {
        return 110;
    }

    @Override
    public void writeTo(@NotNull ASN1Buffer buffer) {
        ASN1BufferSequence requestSequence = buffer.beginSequence((byte)110);
        buffer.addOctetString(this.dn);
        ASN1BufferSequence avaSequence = buffer.beginSequence();
        buffer.addOctetString(this.attributeName);
        buffer.addElement(this.assertionValue);
        avaSequence.end();
        requestSequence.end();
    }

    @Override
    @NotNull
    public ASN1Element encodeProtocolOp() {
        ASN1Element[] avaElements = new ASN1Element[]{new ASN1OctetString(this.attributeName), this.assertionValue};
        ASN1Element[] protocolOpElements = new ASN1Element[]{new ASN1OctetString(this.dn), new ASN1Sequence(avaElements)};
        return new ASN1Sequence(110, protocolOpElements);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    protected CompareResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
        if (connection.synchronousMode()) {
            boolean autoReconnect = connection.getConnectionOptions().autoReconnect();
            return this.processSync(connection, depth, autoReconnect);
        }
        long requestTime = System.nanoTime();
        this.processAsync(connection, null);
        try {
            LDAPResponse response;
            try {
                long responseTimeout = this.getResponseTimeoutMillis(connection);
                response = responseTimeout > 0L ? this.responseQueue.poll(responseTimeout, TimeUnit.MILLISECONDS) : this.responseQueue.take();
            } catch (InterruptedException ie) {
                Debug.debugException(ie);
                Thread.currentThread().interrupt();
                throw new LDAPException(ResultCode.LOCAL_ERROR, LDAPMessages.ERR_COMPARE_INTERRUPTED.get(connection.getHostPort()), ie);
            }
            CompareResult compareResult = this.handleResponse(connection, response, requestTime, depth, false);
            return compareResult;
        } finally {
            connection.deregisterResponseAcceptor(this.messageID);
        }
    }

    @Nullable
    AsyncRequestID processAsync(@NotNull LDAPConnection connection, @Nullable AsyncCompareResultListener resultListener) throws LDAPException {
        AsyncRequestID asyncRequestID;
        this.messageID = connection.nextMessageID();
        LDAPMessage message = new LDAPMessage(this.messageID, (ProtocolOp)this, this.getControls());
        long timeout2 = this.getResponseTimeoutMillis(connection);
        if (resultListener == null) {
            asyncRequestID = null;
            connection.registerResponseAcceptor(this.messageID, this);
        } else {
            AsyncCompareHelper compareHelper = new AsyncCompareHelper(connection, this.messageID, resultListener, this.getIntermediateResponseListener());
            connection.registerResponseAcceptor(this.messageID, compareHelper);
            asyncRequestID = compareHelper.getAsyncRequestID();
            if (timeout2 > 0L) {
                Timer timer = connection.getTimer();
                AsyncTimeoutTimerTask timerTask2 = new AsyncTimeoutTimerTask(compareHelper);
                timer.schedule((TimerTask)timerTask2, timeout2);
                asyncRequestID.setTimerTask(timerTask2);
            }
        }
        try {
            Debug.debugLDAPRequest(Level.INFO, this, this.messageID, connection);
            LDAPConnectionLogger logger = connection.getConnectionOptions().getConnectionLogger();
            if (logger != null) {
                logger.logCompareRequest(connection, this.messageID, this);
            }
            connection.getConnectionStatistics().incrementNumCompareRequests();
            connection.sendMessage(message, timeout2);
            return asyncRequestID;
        } catch (LDAPException le) {
            Debug.debugException(le);
            connection.deregisterResponseAcceptor(this.messageID);
            throw le;
        }
    }

    @NotNull
    private CompareResult processSync(@NotNull LDAPConnection connection, int depth, boolean allowRetry) throws LDAPException {
        LDAPResponse response;
        this.messageID = connection.nextMessageID();
        LDAPMessage message = new LDAPMessage(this.messageID, (ProtocolOp)this, this.getControls());
        long requestTime = System.nanoTime();
        Debug.debugLDAPRequest(Level.INFO, this, this.messageID, connection);
        LDAPConnectionLogger logger = connection.getConnectionOptions().getConnectionLogger();
        if (logger != null) {
            logger.logCompareRequest(connection, this.messageID, this);
        }
        connection.getConnectionStatistics().incrementNumCompareRequests();
        try {
            connection.sendMessage(message, this.getResponseTimeoutMillis(connection));
        } catch (LDAPException le) {
            CompareResult retryResult;
            Debug.debugException(le);
            if (allowRetry && (retryResult = this.reconnectAndRetry(connection, depth, le.getResultCode())) != null) {
                return retryResult;
            }
            throw le;
        }
        while (true) {
            try {
                response = connection.readResponse(this.messageID);
            } catch (LDAPException le) {
                CompareResult retryResult;
                Debug.debugException(le);
                if (le.getResultCode() == ResultCode.TIMEOUT && connection.getConnectionOptions().abandonOnTimeout()) {
                    connection.abandon(this.messageID, new Control[0]);
                }
                if (allowRetry && (retryResult = this.reconnectAndRetry(connection, depth, le.getResultCode())) != null) {
                    return retryResult;
                }
                throw le;
            }
            if (!(response instanceof IntermediateResponse)) break;
            IntermediateResponseListener listener = this.getIntermediateResponseListener();
            if (listener == null) continue;
            listener.intermediateResponseReturned((IntermediateResponse)response);
        }
        return this.handleResponse(connection, response, requestTime, depth, allowRetry);
    }

    @NotNull
    private CompareResult handleResponse(@NotNull LDAPConnection connection, @Nullable LDAPResponse response, long requestTime, int depth, boolean allowRetry) throws LDAPException {
        CompareResult retryResult;
        if (response == null) {
            long waitTime = StaticUtils.nanosToMillis(System.nanoTime() - requestTime);
            if (connection.getConnectionOptions().abandonOnTimeout()) {
                connection.abandon(this.messageID, new Control[0]);
            }
            throw new LDAPException(ResultCode.TIMEOUT, LDAPMessages.ERR_COMPARE_CLIENT_TIMEOUT.get(waitTime, this.messageID, this.dn, connection.getHostPort()));
        }
        connection.getConnectionStatistics().incrementNumCompareResponses(System.nanoTime() - requestTime);
        if (response instanceof ConnectionClosedResponse) {
            CompareResult retryResult2;
            if (allowRetry && (retryResult2 = this.reconnectAndRetry(connection, depth, ResultCode.SERVER_DOWN)) != null) {
                return retryResult2;
            }
            ConnectionClosedResponse ccr = (ConnectionClosedResponse)response;
            String message = ccr.getMessage();
            if (message == null) {
                throw new LDAPException(ccr.getResultCode(), LDAPMessages.ERR_CONN_CLOSED_WAITING_FOR_COMPARE_RESPONSE.get(connection.getHostPort(), this.toString()));
            }
            throw new LDAPException(ccr.getResultCode(), LDAPMessages.ERR_CONN_CLOSED_WAITING_FOR_COMPARE_RESPONSE_WITH_MESSAGE.get(connection.getHostPort(), this.toString(), message));
        }
        CompareResult result = response instanceof CompareResult ? (CompareResult)response : new CompareResult((LDAPResult)response);
        if (result.getResultCode().equals(ResultCode.REFERRAL) && this.followReferrals(connection)) {
            if (depth >= connection.getConnectionOptions().getReferralHopLimit()) {
                return new CompareResult(this.messageID, ResultCode.REFERRAL_LIMIT_EXCEEDED, LDAPMessages.ERR_TOO_MANY_REFERRALS.get(), result.getMatchedDN(), result.getReferralURLs(), result.getResponseControls());
            }
            return this.followReferral(result, connection, depth);
        }
        if (allowRetry && (retryResult = this.reconnectAndRetry(connection, depth, result.getResultCode())) != null) {
            return retryResult;
        }
        return result;
    }

    @Nullable
    private CompareResult reconnectAndRetry(@NotNull LDAPConnection connection, int depth, @NotNull ResultCode resultCode) {
        try {
            switch (resultCode.intValue()) {
                case 81: 
                case 84: 
                case 91: {
                    connection.reconnect();
                    return this.processSync(connection, depth, false);
                }
            }
        } catch (Exception e) {
            Debug.debugException(e);
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @NotNull
    private CompareResult followReferral(@NotNull CompareResult referralResult, @NotNull LDAPConnection connection, int depth) throws LDAPException {
        for (String urlString : referralResult.getReferralURLs()) {
            LDAPURL referralURL = new LDAPURL(urlString);
            String host = referralURL.getHost();
            if (host == null) continue;
            CompareRequest compareRequest = referralURL.baseDNProvided() ? new CompareRequest(referralURL.getBaseDN(), this.attributeName, this.assertionValue, this.getControls()) : this;
            LDAPConnection referralConn = this.getReferralConnector(connection).getReferralConnection(referralURL, connection);
            try {
                CompareResult compareResult = compareRequest.process(referralConn, depth + 1);
                referralConn.setDisconnectInfo(DisconnectType.REFERRAL, null, null);
                referralConn.close();
                return compareResult;
            } catch (Throwable throwable) {
                try {
                    referralConn.setDisconnectInfo(DisconnectType.REFERRAL, null, null);
                    referralConn.close();
                    throw throwable;
                } catch (LDAPException le) {
                    Debug.debugException(le);
                }
            }
        }
        return referralResult;
    }

    @Override
    @InternalUseOnly
    public void responseReceived(@NotNull LDAPResponse response) throws LDAPException {
        try {
            this.responseQueue.put(response);
        } catch (Exception e) {
            Debug.debugException(e);
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new LDAPException(ResultCode.LOCAL_ERROR, LDAPMessages.ERR_EXCEPTION_HANDLING_RESPONSE.get(StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @Override
    public int getLastMessageID() {
        return this.messageID;
    }

    @Override
    @NotNull
    public OperationType getOperationType() {
        return OperationType.COMPARE;
    }

    @Override
    @NotNull
    public CompareRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public CompareRequest duplicate(@Nullable Control[] controls) {
        CompareRequest r = new CompareRequest(this.dn, this.attributeName, this.assertionValue.getValue(), controls);
        if (this.followReferralsInternal() != null) {
            r.setFollowReferrals(this.followReferralsInternal());
        }
        if (this.getReferralConnectorInternal() != null) {
            r.setReferralConnector(this.getReferralConnectorInternal());
        }
        r.setResponseTimeoutMillis(this.getResponseTimeoutMillis(null));
        return r;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("CompareRequest(dn='");
        buffer.append(this.dn);
        buffer.append("', attr='");
        buffer.append(this.attributeName);
        buffer.append("', value='");
        buffer.append(this.assertionValue.stringValue());
        buffer.append('\'');
        Control[] controls = this.getControls();
        if (controls.length > 0) {
            buffer.append(", controls={");
            for (int i = 0; i < controls.length; ++i) {
                if (i > 0) {
                    buffer.append(", ");
                }
                buffer.append(controls[i]);
            }
            buffer.append('}');
        }
        buffer.append(')');
    }

    @Override
    public void toCode(@NotNull List<String> lineList, @NotNull String requestID, int indentSpaces, boolean includeProcessing) {
        ArrayList<ToCodeArgHelper> constructorArgs = new ArrayList<ToCodeArgHelper>(3);
        constructorArgs.add(ToCodeArgHelper.createString(this.dn, "Entry DN"));
        constructorArgs.add(ToCodeArgHelper.createString(this.attributeName, "Attribute Name"));
        if (StaticUtils.isSensitiveToCodeAttribute(this.attributeName)) {
            constructorArgs.add(ToCodeArgHelper.createString("---redacted-value", "Assertion Value (Redacted because " + this.attributeName + " is " + "configured as a sensitive attribute)"));
        } else if (StaticUtils.isPrintableString(this.assertionValue.getValue())) {
            constructorArgs.add(ToCodeArgHelper.createString(this.assertionValue.stringValue(), "Assertion Value"));
        } else {
            constructorArgs.add(ToCodeArgHelper.createByteArray(this.assertionValue.getValue(), true, "Assertion Value"));
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "CompareRequest", requestID + "Request", "new CompareRequest", constructorArgs);
        for (Control c : this.getControls()) {
            ToCodeHelper.generateMethodCall(lineList, indentSpaces, null, null, requestID + "Request.addControl", ToCodeArgHelper.createControl(c, null));
        }
        if (includeProcessing) {
            StringBuilder buffer = new StringBuilder();
            for (int i = 0; i < indentSpaces; ++i) {
                buffer.append(' ');
            }
            String indent = buffer.toString();
            lineList.add("");
            lineList.add(indent + "try");
            lineList.add(indent + '{');
            lineList.add(indent + "  CompareResult " + requestID + "Result = connection.compare(" + requestID + "Request);");
            lineList.add(indent + "  // The compare was processed successfully.");
            lineList.add(indent + "  boolean compareMatched = " + requestID + "Result.compareMatched();");
            lineList.add(indent + '}');
            lineList.add(indent + "catch (LDAPException e)");
            lineList.add(indent + '{');
            lineList.add(indent + "  // The compare failed.  Maybe the following " + "will help explain why.");
            lineList.add(indent + "  ResultCode resultCode = e.getResultCode();");
            lineList.add(indent + "  String message = e.getMessage();");
            lineList.add(indent + "  String matchedDN = e.getMatchedDN();");
            lineList.add(indent + "  String[] referralURLs = e.getReferralURLs();");
            lineList.add(indent + "  Control[] responseControls = " + "e.getResponseControls();");
            lineList.add(indent + '}');
        }
    }
}

