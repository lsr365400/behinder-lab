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
import com.unboundid.ldap.sdk.AsyncHelper;
import com.unboundid.ldap.sdk.AsyncRequestID;
import com.unboundid.ldap.sdk.AsyncResultListener;
import com.unboundid.ldap.sdk.AsyncTimeoutTimerTask;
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
import com.unboundid.ldap.sdk.Modification;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.ldap.sdk.ReadOnlyModifyRequest;
import com.unboundid.ldap.sdk.ResponseAcceptor;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.ToCodeArgHelper;
import com.unboundid.ldap.sdk.ToCodeHelper;
import com.unboundid.ldap.sdk.UpdatableLDAPRequest;
import com.unboundid.ldif.LDIFChangeRecord;
import com.unboundid.ldif.LDIFException;
import com.unboundid.ldif.LDIFModifyChangeRecord;
import com.unboundid.ldif.LDIFReader;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class ModifyRequest
extends UpdatableLDAPRequest
implements ReadOnlyModifyRequest,
ResponseAcceptor,
ProtocolOp {
    private static final long serialVersionUID = -4747622844001634758L;
    @NotNull
    private final LinkedBlockingQueue<LDAPResponse> responseQueue = new LinkedBlockingQueue();
    @NotNull
    private final ArrayList<Modification> modifications;
    private int messageID = -1;
    @NotNull
    private String dn;

    public ModifyRequest(@NotNull String dn, @NotNull Modification mod) {
        super(null);
        Validator.ensureNotNull(dn, mod);
        this.dn = dn;
        this.modifications = new ArrayList(1);
        this.modifications.add(mod);
    }

    public ModifyRequest(@NotNull String dn, @NotNull Modification ... mods) {
        super(null);
        Validator.ensureNotNull(dn, mods);
        Validator.ensureFalse(mods.length == 0, "ModifyRequest.mods must not be empty.");
        this.dn = dn;
        this.modifications = new ArrayList(mods.length);
        this.modifications.addAll(Arrays.asList(mods));
    }

    public ModifyRequest(@NotNull String dn, @NotNull List<Modification> mods) {
        super(null);
        Validator.ensureNotNull(dn, mods);
        Validator.ensureFalse(mods.isEmpty(), "ModifyRequest.mods must not be empty.");
        this.dn = dn;
        this.modifications = new ArrayList<Modification>(mods);
    }

    public ModifyRequest(@NotNull DN dn, @NotNull Modification mod) {
        super(null);
        Validator.ensureNotNull(dn, mod);
        this.dn = dn.toString();
        this.modifications = new ArrayList(1);
        this.modifications.add(mod);
    }

    public ModifyRequest(@NotNull DN dn, @NotNull Modification ... mods) {
        super(null);
        Validator.ensureNotNull(dn, mods);
        Validator.ensureFalse(mods.length == 0, "ModifyRequest.mods must not be empty.");
        this.dn = dn.toString();
        this.modifications = new ArrayList(mods.length);
        this.modifications.addAll(Arrays.asList(mods));
    }

    public ModifyRequest(@NotNull DN dn, @NotNull List<Modification> mods) {
        super(null);
        Validator.ensureNotNull(dn, mods);
        Validator.ensureFalse(mods.isEmpty(), "ModifyRequest.mods must not be empty.");
        this.dn = dn.toString();
        this.modifications = new ArrayList<Modification>(mods);
    }

    public ModifyRequest(@NotNull String dn, @NotNull Modification mod, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, mod);
        this.dn = dn;
        this.modifications = new ArrayList(1);
        this.modifications.add(mod);
    }

    public ModifyRequest(@NotNull String dn, @NotNull Modification[] mods, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, mods);
        Validator.ensureFalse(mods.length == 0, "ModifyRequest.mods must not be empty.");
        this.dn = dn;
        this.modifications = new ArrayList(mods.length);
        this.modifications.addAll(Arrays.asList(mods));
    }

    public ModifyRequest(@NotNull String dn, @NotNull List<Modification> mods, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, mods);
        Validator.ensureFalse(mods.isEmpty(), "ModifyRequest.mods must not be empty.");
        this.dn = dn;
        this.modifications = new ArrayList<Modification>(mods);
    }

    public ModifyRequest(@NotNull DN dn, @NotNull Modification mod, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, mod);
        this.dn = dn.toString();
        this.modifications = new ArrayList(1);
        this.modifications.add(mod);
    }

    public ModifyRequest(@NotNull DN dn, @NotNull Modification[] mods, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, mods);
        Validator.ensureFalse(mods.length == 0, "ModifyRequest.mods must not be empty.");
        this.dn = dn.toString();
        this.modifications = new ArrayList(mods.length);
        this.modifications.addAll(Arrays.asList(mods));
    }

    public ModifyRequest(@NotNull DN dn, @NotNull List<Modification> mods, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, mods);
        Validator.ensureFalse(mods.isEmpty(), "ModifyRequest.mods must not be empty.");
        this.dn = dn.toString();
        this.modifications = new ArrayList<Modification>(mods);
    }

    public ModifyRequest(@NotNull String ... ldifModificationLines) throws LDIFException {
        super(null);
        LDIFChangeRecord changeRecord = LDIFReader.decodeChangeRecord(ldifModificationLines);
        if (!(changeRecord instanceof LDIFModifyChangeRecord)) {
            throw new LDIFException(LDAPMessages.ERR_MODIFY_INVALID_LDIF.get(), 0L, false, ldifModificationLines, null);
        }
        LDIFModifyChangeRecord modifyRecord = (LDIFModifyChangeRecord)changeRecord;
        ModifyRequest r = modifyRecord.toModifyRequest();
        this.dn = r.dn;
        this.modifications = r.modifications;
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
    public List<Modification> getModifications() {
        return Collections.unmodifiableList(this.modifications);
    }

    public void addModification(@NotNull Modification mod) {
        Validator.ensureNotNull(mod);
        this.modifications.add(mod);
    }

    public boolean removeModification(@NotNull Modification mod) {
        Validator.ensureNotNull(mod);
        return this.modifications.remove(mod);
    }

    public void setModifications(@NotNull Modification mod) {
        Validator.ensureNotNull(mod);
        this.modifications.clear();
        this.modifications.add(mod);
    }

    public void setModifications(@NotNull Modification[] mods) {
        Validator.ensureNotNull(mods);
        Validator.ensureFalse(mods.length == 0, "ModifyRequest.setModifications.mods must not be empty.");
        this.modifications.clear();
        this.modifications.addAll(Arrays.asList(mods));
    }

    public void setModifications(@NotNull List<Modification> mods) {
        Validator.ensureNotNull(mods);
        Validator.ensureFalse(mods.isEmpty(), "ModifyRequest.setModifications.mods must not be empty.");
        this.modifications.clear();
        this.modifications.addAll(mods);
    }

    @Override
    public byte getProtocolOpType() {
        return 102;
    }

    @Override
    public void writeTo(@NotNull ASN1Buffer writer) {
        ASN1BufferSequence requestSequence = writer.beginSequence((byte)102);
        writer.addOctetString(this.dn);
        ASN1BufferSequence modSequence = writer.beginSequence();
        for (Modification m : this.modifications) {
            m.writeTo(writer);
        }
        modSequence.end();
        requestSequence.end();
    }

    @Override
    @NotNull
    public ASN1Element encodeProtocolOp() {
        ASN1Element[] modElements = new ASN1Element[this.modifications.size()];
        for (int i = 0; i < modElements.length; ++i) {
            modElements[i] = this.modifications.get(i).encode();
        }
        ASN1Element[] protocolOpElements = new ASN1Element[]{new ASN1OctetString(this.dn), new ASN1Sequence(modElements)};
        return new ASN1Sequence(102, protocolOpElements);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    @NotNull
    protected LDAPResult process(@NotNull LDAPConnection connection, int depth) throws LDAPException {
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
                throw new LDAPException(ResultCode.LOCAL_ERROR, LDAPMessages.ERR_MODIFY_INTERRUPTED.get(connection.getHostPort()), ie);
            }
            LDAPResult lDAPResult = this.handleResponse(connection, response, requestTime, depth, false);
            return lDAPResult;
        } finally {
            connection.deregisterResponseAcceptor(this.messageID);
        }
    }

    @Nullable
    AsyncRequestID processAsync(@NotNull LDAPConnection connection, @Nullable AsyncResultListener resultListener) throws LDAPException {
        AsyncRequestID asyncRequestID;
        this.messageID = connection.nextMessageID();
        LDAPMessage message = new LDAPMessage(this.messageID, (ProtocolOp)this, this.getControls());
        long timeout2 = this.getResponseTimeoutMillis(connection);
        if (resultListener == null) {
            asyncRequestID = null;
            connection.registerResponseAcceptor(this.messageID, this);
        } else {
            AsyncHelper helper = new AsyncHelper(connection, OperationType.MODIFY, this.messageID, resultListener, this.getIntermediateResponseListener());
            connection.registerResponseAcceptor(this.messageID, helper);
            asyncRequestID = helper.getAsyncRequestID();
            if (timeout2 > 0L) {
                Timer timer = connection.getTimer();
                AsyncTimeoutTimerTask timerTask2 = new AsyncTimeoutTimerTask(helper);
                timer.schedule((TimerTask)timerTask2, timeout2);
                asyncRequestID.setTimerTask(timerTask2);
            }
        }
        try {
            Debug.debugLDAPRequest(Level.INFO, this, this.messageID, connection);
            LDAPConnectionLogger logger = connection.getConnectionOptions().getConnectionLogger();
            if (logger != null) {
                logger.logModifyRequest(connection, this.messageID, this);
            }
            connection.getConnectionStatistics().incrementNumModifyRequests();
            connection.sendMessage(message, timeout2);
            return asyncRequestID;
        } catch (LDAPException le) {
            Debug.debugException(le);
            connection.deregisterResponseAcceptor(this.messageID);
            throw le;
        }
    }

    @NotNull
    private LDAPResult processSync(@NotNull LDAPConnection connection, int depth, boolean allowRetry) throws LDAPException {
        LDAPResponse response;
        this.messageID = connection.nextMessageID();
        LDAPMessage message = new LDAPMessage(this.messageID, (ProtocolOp)this, this.getControls());
        long requestTime = System.nanoTime();
        Debug.debugLDAPRequest(Level.INFO, this, this.messageID, connection);
        LDAPConnectionLogger logger = connection.getConnectionOptions().getConnectionLogger();
        if (logger != null) {
            logger.logModifyRequest(connection, this.messageID, this);
        }
        connection.getConnectionStatistics().incrementNumModifyRequests();
        try {
            connection.sendMessage(message, this.getResponseTimeoutMillis(connection));
        } catch (LDAPException le) {
            LDAPResult retryResult;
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
                LDAPResult retryResult;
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
    private LDAPResult handleResponse(@NotNull LDAPConnection connection, @Nullable LDAPResponse response, long requestTime, int depth, boolean allowRetry) throws LDAPException {
        LDAPResult retryResult;
        if (response == null) {
            long waitTime = StaticUtils.nanosToMillis(System.nanoTime() - requestTime);
            if (connection.getConnectionOptions().abandonOnTimeout()) {
                connection.abandon(this.messageID, new Control[0]);
            }
            throw new LDAPException(ResultCode.TIMEOUT, LDAPMessages.ERR_MODIFY_CLIENT_TIMEOUT.get(waitTime, this.messageID, this.dn, connection.getHostPort()));
        }
        connection.getConnectionStatistics().incrementNumModifyResponses(System.nanoTime() - requestTime);
        if (response instanceof ConnectionClosedResponse) {
            LDAPResult retryResult2;
            if (allowRetry && (retryResult2 = this.reconnectAndRetry(connection, depth, ResultCode.SERVER_DOWN)) != null) {
                return retryResult2;
            }
            ConnectionClosedResponse ccr = (ConnectionClosedResponse)response;
            String message = ccr.getMessage();
            if (message == null) {
                throw new LDAPException(ccr.getResultCode(), LDAPMessages.ERR_CONN_CLOSED_WAITING_FOR_MODIFY_RESPONSE.get(connection.getHostPort(), this.toString()));
            }
            throw new LDAPException(ccr.getResultCode(), LDAPMessages.ERR_CONN_CLOSED_WAITING_FOR_MODIFY_RESPONSE_WITH_MESSAGE.get(connection.getHostPort(), this.toString(), message));
        }
        LDAPResult result = (LDAPResult)response;
        if (result.getResultCode().equals(ResultCode.REFERRAL) && this.followReferrals(connection)) {
            if (depth >= connection.getConnectionOptions().getReferralHopLimit()) {
                return new LDAPResult(this.messageID, ResultCode.REFERRAL_LIMIT_EXCEEDED, LDAPMessages.ERR_TOO_MANY_REFERRALS.get(), result.getMatchedDN(), result.getReferralURLs(), result.getResponseControls());
            }
            return this.followReferral(result, connection, depth);
        }
        if (allowRetry && (retryResult = this.reconnectAndRetry(connection, depth, result.getResultCode())) != null) {
            return retryResult;
        }
        return result;
    }

    @Nullable
    private LDAPResult reconnectAndRetry(@NotNull LDAPConnection connection, int depth, @NotNull ResultCode resultCode) {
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
    private LDAPResult followReferral(@NotNull LDAPResult referralResult, @NotNull LDAPConnection connection, int depth) throws LDAPException {
        for (String urlString : referralResult.getReferralURLs()) {
            LDAPURL referralURL = new LDAPURL(urlString);
            String host = referralURL.getHost();
            if (host == null) continue;
            ModifyRequest modifyRequest = referralURL.baseDNProvided() ? new ModifyRequest(referralURL.getBaseDN(), this.modifications, this.getControls()) : this;
            LDAPConnection referralConn = this.getReferralConnector(connection).getReferralConnection(referralURL, connection);
            try {
                LDAPResult lDAPResult = modifyRequest.process(referralConn, depth + 1);
                referralConn.setDisconnectInfo(DisconnectType.REFERRAL, null, null);
                referralConn.close();
                return lDAPResult;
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
        return OperationType.MODIFY;
    }

    @Override
    @NotNull
    public ModifyRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public ModifyRequest duplicate(@Nullable Control[] controls) {
        ModifyRequest r = new ModifyRequest(this.dn, new ArrayList<Modification>(this.modifications), controls);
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
    @NotNull
    public LDIFModifyChangeRecord toLDIFChangeRecord() {
        return new LDIFModifyChangeRecord(this);
    }

    @Override
    @NotNull
    public String[] toLDIF() {
        return this.toLDIFChangeRecord().toLDIF();
    }

    @Override
    @NotNull
    public String toLDIFString() {
        return this.toLDIFChangeRecord().toLDIFString();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("ModifyRequest(dn='");
        buffer.append(this.dn);
        buffer.append("', mods={");
        for (int i = 0; i < this.modifications.size(); ++i) {
            Modification m = this.modifications.get(i);
            if (i > 0) {
                buffer.append(", ");
            }
            switch (m.getModificationType().intValue()) {
                case 0: {
                    buffer.append("ADD ");
                    break;
                }
                case 1: {
                    buffer.append("DELETE ");
                    break;
                }
                case 2: {
                    buffer.append("REPLACE ");
                    break;
                }
                case 3: {
                    buffer.append("INCREMENT ");
                }
            }
            buffer.append(m.getAttributeName());
        }
        buffer.append('}');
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
        ArrayList<ToCodeArgHelper> constructorArgs = new ArrayList<ToCodeArgHelper>(this.modifications.size() + 1);
        constructorArgs.add(ToCodeArgHelper.createString(this.dn, "Entry DN"));
        boolean firstMod = true;
        for (Modification m : this.modifications) {
            String comment;
            if (firstMod) {
                firstMod = false;
                comment = "Modifications";
            } else {
                comment = null;
            }
            constructorArgs.add(ToCodeArgHelper.createModification(m, comment));
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "ModifyRequest", requestID + "Request", "new ModifyRequest", constructorArgs);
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
            lineList.add(indent + "  LDAPResult " + requestID + "Result = connection.modify(" + requestID + "Request);");
            lineList.add(indent + "  // The modify was processed successfully.");
            lineList.add(indent + '}');
            lineList.add(indent + "catch (LDAPException e)");
            lineList.add(indent + '{');
            lineList.add(indent + "  // The modify failed.  Maybe the following " + "will help explain why.");
            lineList.add(indent + "  ResultCode resultCode = e.getResultCode();");
            lineList.add(indent + "  String message = e.getMessage();");
            lineList.add(indent + "  String matchedDN = e.getMatchedDN();");
            lineList.add(indent + "  String[] referralURLs = e.getReferralURLs();");
            lineList.add(indent + "  Control[] responseControls = " + "e.getResponseControls();");
            lineList.add(indent + '}');
        }
    }
}

