/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.asn1.ASN1BufferSequence;
import com.unboundid.asn1.ASN1Element;
import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.asn1.ASN1Sequence;
import com.unboundid.ldap.matchingrules.MatchingRule;
import com.unboundid.ldap.protocol.LDAPMessage;
import com.unboundid.ldap.protocol.LDAPResponse;
import com.unboundid.ldap.protocol.ProtocolOp;
import com.unboundid.ldap.sdk.AsyncHelper;
import com.unboundid.ldap.sdk.AsyncRequestID;
import com.unboundid.ldap.sdk.AsyncResultListener;
import com.unboundid.ldap.sdk.AsyncTimeoutTimerTask;
import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.ConnectionClosedResponse;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.DisconnectType;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.IntermediateResponse;
import com.unboundid.ldap.sdk.IntermediateResponseListener;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPConnectionLogger;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPMessages;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.LDAPURL;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.ldap.sdk.ReadOnlyAddRequest;
import com.unboundid.ldap.sdk.ResponseAcceptor;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.ToCodeArgHelper;
import com.unboundid.ldap.sdk.ToCodeHelper;
import com.unboundid.ldap.sdk.UpdatableLDAPRequest;
import com.unboundid.ldif.LDIFAddChangeRecord;
import com.unboundid.ldif.LDIFChangeRecord;
import com.unboundid.ldif.LDIFException;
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
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class AddRequest
extends UpdatableLDAPRequest
implements ReadOnlyAddRequest,
ResponseAcceptor,
ProtocolOp {
    private static final long serialVersionUID = 1320730292848237219L;
    @NotNull
    private final LinkedBlockingQueue<LDAPResponse> responseQueue = new LinkedBlockingQueue();
    @NotNull
    private ArrayList<Attribute> attributes;
    private int messageID = -1;
    @NotNull
    private String dn;

    public AddRequest(@NotNull String dn, @NotNull Attribute ... attributes) {
        super(null);
        Validator.ensureNotNull(dn, attributes);
        this.dn = dn;
        this.attributes = new ArrayList(attributes.length);
        this.attributes.addAll(Arrays.asList(attributes));
    }

    public AddRequest(@NotNull String dn, @NotNull Attribute[] attributes, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, attributes);
        this.dn = dn;
        this.attributes = new ArrayList(attributes.length);
        this.attributes.addAll(Arrays.asList(attributes));
    }

    public AddRequest(@NotNull String dn, @NotNull Collection<Attribute> attributes) {
        super(null);
        Validator.ensureNotNull(dn, attributes);
        this.dn = dn;
        this.attributes = new ArrayList<Attribute>(attributes);
    }

    public AddRequest(@NotNull String dn, @NotNull Collection<Attribute> attributes, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, attributes);
        this.dn = dn;
        this.attributes = new ArrayList<Attribute>(attributes);
    }

    public AddRequest(@NotNull DN dn, @NotNull Attribute ... attributes) {
        super(null);
        Validator.ensureNotNull(dn, attributes);
        this.dn = dn.toString();
        this.attributes = new ArrayList(attributes.length);
        this.attributes.addAll(Arrays.asList(attributes));
    }

    public AddRequest(@NotNull DN dn, @NotNull Attribute[] attributes, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, attributes);
        this.dn = dn.toString();
        this.attributes = new ArrayList(attributes.length);
        this.attributes.addAll(Arrays.asList(attributes));
    }

    public AddRequest(@NotNull DN dn, @NotNull Collection<Attribute> attributes) {
        super(null);
        Validator.ensureNotNull(dn, attributes);
        this.dn = dn.toString();
        this.attributes = new ArrayList<Attribute>(attributes);
    }

    public AddRequest(@NotNull DN dn, @NotNull Collection<Attribute> attributes, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(dn, attributes);
        this.dn = dn.toString();
        this.attributes = new ArrayList<Attribute>(attributes);
    }

    public AddRequest(@NotNull Entry entry) {
        super(null);
        Validator.ensureNotNull(entry);
        this.dn = entry.getDN();
        this.attributes = new ArrayList<Attribute>(entry.getAttributes());
    }

    public AddRequest(@NotNull Entry entry, @Nullable Control[] controls) {
        super(controls);
        Validator.ensureNotNull(entry);
        this.dn = entry.getDN();
        this.attributes = new ArrayList<Attribute>(entry.getAttributes());
    }

    public AddRequest(@NotNull String ... ldifLines) throws LDIFException {
        super(null);
        LDIFChangeRecord changeRecord = LDIFReader.decodeChangeRecord(true, ldifLines);
        if (!(changeRecord instanceof LDIFAddChangeRecord)) {
            throw new LDIFException(LDAPMessages.ERR_ADD_INAPPROPRIATE_CHANGE_TYPE.get(changeRecord.getChangeType().name()), 0L, true, Arrays.asList(ldifLines), null);
        }
        this.dn = changeRecord.getDN();
        this.attributes = new ArrayList<Attribute>(Arrays.asList(((LDIFAddChangeRecord)changeRecord).getAttributes()));
        this.setControls(changeRecord.getControls());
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
    public List<Attribute> getAttributes() {
        return Collections.unmodifiableList(this.attributes);
    }

    @Override
    @Nullable
    public Attribute getAttribute(@NotNull String attributeName) {
        Validator.ensureNotNull(attributeName);
        for (Attribute a : this.attributes) {
            if (!a.getName().equalsIgnoreCase(attributeName)) continue;
            return a;
        }
        return null;
    }

    @Override
    public boolean hasAttribute(@NotNull String attributeName) {
        return this.getAttribute(attributeName) != null;
    }

    @Override
    public boolean hasAttribute(@NotNull Attribute attribute) {
        Validator.ensureNotNull(attribute);
        Attribute a = this.getAttribute(attribute.getName());
        return a != null && attribute.equals(a);
    }

    @Override
    public boolean hasAttributeValue(@NotNull String attributeName, @NotNull String attributeValue) {
        Validator.ensureNotNull(attributeName, attributeValue);
        Attribute a = this.getAttribute(attributeName);
        return a != null && a.hasValue(attributeValue);
    }

    @Override
    public boolean hasAttributeValue(@NotNull String attributeName, @NotNull String attributeValue, @NotNull MatchingRule matchingRule) {
        Validator.ensureNotNull(attributeName, attributeValue);
        Attribute a = this.getAttribute(attributeName);
        return a != null && a.hasValue(attributeValue, matchingRule);
    }

    @Override
    public boolean hasAttributeValue(@NotNull String attributeName, @NotNull byte[] attributeValue) {
        Validator.ensureNotNull(attributeName, attributeValue);
        Attribute a = this.getAttribute(attributeName);
        return a != null && a.hasValue(attributeValue);
    }

    @Override
    public boolean hasAttributeValue(@NotNull String attributeName, @NotNull byte[] attributeValue, @NotNull MatchingRule matchingRule) {
        Validator.ensureNotNull(attributeName, attributeValue);
        Attribute a = this.getAttribute(attributeName);
        return a != null && a.hasValue(attributeValue, matchingRule);
    }

    @Override
    public boolean hasObjectClass(@NotNull String objectClassName) {
        return this.hasAttributeValue("objectClass", objectClassName);
    }

    @Override
    @NotNull
    public Entry toEntry() {
        return new Entry(this.dn, this.attributes);
    }

    public void setAttributes(@NotNull Attribute[] attributes) {
        Validator.ensureNotNull(attributes);
        this.attributes.clear();
        this.attributes.addAll(Arrays.asList(attributes));
    }

    public void setAttributes(@NotNull Collection<Attribute> attributes) {
        Validator.ensureNotNull(attributes);
        this.attributes.clear();
        this.attributes.addAll(attributes);
    }

    public void addAttribute(@NotNull Attribute attribute) {
        Validator.ensureNotNull(attribute);
        for (int i = 0; i < this.attributes.size(); ++i) {
            Attribute a = this.attributes.get(i);
            if (!a.getName().equalsIgnoreCase(attribute.getName())) continue;
            this.attributes.set(i, Attribute.mergeAttributes(a, attribute));
            return;
        }
        this.attributes.add(attribute);
    }

    public void addAttribute(@NotNull String name, @NotNull String value) {
        Validator.ensureNotNull(name, value);
        this.addAttribute(new Attribute(name, value));
    }

    public void addAttribute(@NotNull String name, @NotNull byte[] value) {
        Validator.ensureNotNull(name, value);
        this.addAttribute(new Attribute(name, value));
    }

    public void addAttribute(@NotNull String name, @NotNull String ... values2) {
        Validator.ensureNotNull(name, values2);
        this.addAttribute(new Attribute(name, values2));
    }

    public void addAttribute(@NotNull String name, @NotNull byte[] ... values2) {
        Validator.ensureNotNull(name, values2);
        this.addAttribute(new Attribute(name, values2));
    }

    public boolean removeAttribute(@NotNull String attributeName) {
        Validator.ensureNotNull(attributeName);
        Iterator<Attribute> iterator2 = this.attributes.iterator();
        while (iterator2.hasNext()) {
            Attribute a = iterator2.next();
            if (!a.getName().equalsIgnoreCase(attributeName)) continue;
            iterator2.remove();
            return true;
        }
        return false;
    }

    public boolean removeAttributeValue(@NotNull String name, @NotNull String value) {
        Validator.ensureNotNull(name, value);
        int pos = -1;
        for (int i = 0; i < this.attributes.size(); ++i) {
            Attribute a = this.attributes.get(i);
            if (!a.getName().equalsIgnoreCase(name)) continue;
            pos = i;
            break;
        }
        if (pos < 0) {
            return false;
        }
        Attribute a = this.attributes.get(pos);
        Attribute newAttr = Attribute.removeValues(a, new Attribute(name, value));
        if (a.getRawValues().length == newAttr.getRawValues().length) {
            return false;
        }
        if (newAttr.getRawValues().length == 0) {
            this.attributes.remove(pos);
        } else {
            this.attributes.set(pos, newAttr);
        }
        return true;
    }

    public boolean removeAttribute(@NotNull String name, @NotNull byte[] value) {
        Validator.ensureNotNull(name, value);
        int pos = -1;
        for (int i = 0; i < this.attributes.size(); ++i) {
            Attribute a = this.attributes.get(i);
            if (!a.getName().equalsIgnoreCase(name)) continue;
            pos = i;
            break;
        }
        if (pos < 0) {
            return false;
        }
        Attribute a = this.attributes.get(pos);
        Attribute newAttr = Attribute.removeValues(a, new Attribute(name, value));
        if (a.getRawValues().length == newAttr.getRawValues().length) {
            return false;
        }
        if (newAttr.getRawValues().length == 0) {
            this.attributes.remove(pos);
        } else {
            this.attributes.set(pos, newAttr);
        }
        return true;
    }

    public void replaceAttribute(@NotNull Attribute attribute) {
        Validator.ensureNotNull(attribute);
        for (int i = 0; i < this.attributes.size(); ++i) {
            if (!this.attributes.get(i).getName().equalsIgnoreCase(attribute.getName())) continue;
            this.attributes.set(i, attribute);
            return;
        }
        this.attributes.add(attribute);
    }

    public void replaceAttribute(@NotNull String name, @NotNull String value) {
        Validator.ensureNotNull(name, value);
        for (int i = 0; i < this.attributes.size(); ++i) {
            if (!this.attributes.get(i).getName().equalsIgnoreCase(name)) continue;
            this.attributes.set(i, new Attribute(name, value));
            return;
        }
        this.attributes.add(new Attribute(name, value));
    }

    public void replaceAttribute(@NotNull String name, @NotNull byte[] value) {
        Validator.ensureNotNull(name, value);
        for (int i = 0; i < this.attributes.size(); ++i) {
            if (!this.attributes.get(i).getName().equalsIgnoreCase(name)) continue;
            this.attributes.set(i, new Attribute(name, value));
            return;
        }
        this.attributes.add(new Attribute(name, value));
    }

    public void replaceAttribute(@NotNull String name, @NotNull String ... values2) {
        Validator.ensureNotNull(name, values2);
        for (int i = 0; i < this.attributes.size(); ++i) {
            if (!this.attributes.get(i).getName().equalsIgnoreCase(name)) continue;
            this.attributes.set(i, new Attribute(name, values2));
            return;
        }
        this.attributes.add(new Attribute(name, values2));
    }

    public void replaceAttribute(@NotNull String name, @NotNull byte[] ... values2) {
        Validator.ensureNotNull(name, values2);
        for (int i = 0; i < this.attributes.size(); ++i) {
            if (!this.attributes.get(i).getName().equalsIgnoreCase(name)) continue;
            this.attributes.set(i, new Attribute(name, values2));
            return;
        }
        this.attributes.add(new Attribute(name, values2));
    }

    @Override
    public byte getProtocolOpType() {
        return 104;
    }

    @Override
    public void writeTo(@NotNull ASN1Buffer buffer) {
        ASN1BufferSequence requestSequence = buffer.beginSequence((byte)104);
        buffer.addOctetString(this.dn);
        ASN1BufferSequence attrSequence = buffer.beginSequence();
        for (Attribute a : this.attributes) {
            a.writeTo(buffer);
        }
        attrSequence.end();
        requestSequence.end();
    }

    @Override
    @NotNull
    public ASN1Element encodeProtocolOp() {
        ASN1Element[] attrElements = new ASN1Element[this.attributes.size()];
        for (int i = 0; i < attrElements.length; ++i) {
            attrElements[i] = this.attributes.get(i).encode();
        }
        ASN1Element[] addRequestElements = new ASN1Element[]{new ASN1OctetString(this.dn), new ASN1Sequence(attrElements)};
        return new ASN1Sequence(104, addRequestElements);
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
                throw new LDAPException(ResultCode.LOCAL_ERROR, LDAPMessages.ERR_ADD_INTERRUPTED.get(connection.getHostPort()), ie);
            }
            LDAPResult lDAPResult = this.handleResponse(connection, response, requestTime, depth, false);
            return lDAPResult;
        } finally {
            connection.deregisterResponseAcceptor(this.messageID);
        }
    }

    @NotNull
    AsyncRequestID processAsync(@NotNull LDAPConnection connection, @Nullable AsyncResultListener resultListener) throws LDAPException {
        AsyncRequestID asyncRequestID;
        this.messageID = connection.nextMessageID();
        LDAPMessage message = new LDAPMessage(this.messageID, (ProtocolOp)this, this.getControls());
        long timeout2 = this.getResponseTimeoutMillis(connection);
        if (resultListener == null) {
            asyncRequestID = null;
            connection.registerResponseAcceptor(this.messageID, this);
        } else {
            AsyncHelper helper = new AsyncHelper(connection, OperationType.ADD, this.messageID, resultListener, this.getIntermediateResponseListener());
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
                logger.logAddRequest(connection, this.messageID, this);
            }
            connection.getConnectionStatistics().incrementNumAddRequests();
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
            logger.logAddRequest(connection, this.messageID, this);
        }
        connection.getConnectionStatistics().incrementNumAddRequests();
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
            throw new LDAPException(ResultCode.TIMEOUT, LDAPMessages.ERR_ADD_CLIENT_TIMEOUT.get(waitTime, this.messageID, this.dn, connection.getHostPort()));
        }
        connection.getConnectionStatistics().incrementNumAddResponses(System.nanoTime() - requestTime);
        if (response instanceof ConnectionClosedResponse) {
            LDAPResult retryResult2;
            if (allowRetry && (retryResult2 = this.reconnectAndRetry(connection, depth, ResultCode.SERVER_DOWN)) != null) {
                return retryResult2;
            }
            ConnectionClosedResponse ccr = (ConnectionClosedResponse)response;
            String message = ccr.getMessage();
            if (message == null) {
                throw new LDAPException(ccr.getResultCode(), LDAPMessages.ERR_CONN_CLOSED_WAITING_FOR_ADD_RESPONSE.get(connection.getHostPort(), this.toString()));
            }
            throw new LDAPException(ccr.getResultCode(), LDAPMessages.ERR_CONN_CLOSED_WAITING_FOR_ADD_RESPONSE_WITH_MESSAGE.get(connection.getHostPort(), this.toString(), message));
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
            AddRequest addRequest = referralURL.baseDNProvided() ? new AddRequest(referralURL.getBaseDN(), this.attributes, this.getControls()) : this;
            LDAPConnection referralConn = this.getReferralConnector(connection).getReferralConnection(referralURL, connection);
            try {
                LDAPResult lDAPResult = addRequest.process(referralConn, depth + 1);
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
    public int getLastMessageID() {
        return this.messageID;
    }

    @Override
    @NotNull
    public OperationType getOperationType() {
        return OperationType.ADD;
    }

    @Override
    @NotNull
    public AddRequest duplicate() {
        return this.duplicate(this.getControls());
    }

    @Override
    @NotNull
    public AddRequest duplicate(@Nullable Control[] controls) {
        ArrayList<Attribute> attrs = new ArrayList<Attribute>(this.attributes);
        AddRequest r = new AddRequest(this.dn, attrs, controls);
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
    @NotNull
    public LDIFAddChangeRecord toLDIFChangeRecord() {
        return new LDIFAddChangeRecord(this);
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
        buffer.append("AddRequest(dn='");
        buffer.append(this.dn);
        buffer.append("', attrs={");
        for (int i = 0; i < this.attributes.size(); ++i) {
            if (i > 0) {
                buffer.append(", ");
            }
            buffer.append(this.attributes.get(i));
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
        ArrayList<ToCodeArgHelper> constructorArgs = new ArrayList<ToCodeArgHelper>(this.attributes.size() + 1);
        constructorArgs.add(ToCodeArgHelper.createString(this.dn, "Entry DN"));
        boolean firstAttribute = true;
        for (Attribute a : this.attributes) {
            String comment;
            if (firstAttribute) {
                firstAttribute = false;
                comment = "Entry Attributes";
            } else {
                comment = null;
            }
            constructorArgs.add(ToCodeArgHelper.createAttribute(a, comment));
        }
        ToCodeHelper.generateMethodCall(lineList, indentSpaces, "AddRequest", requestID + "Request", "new AddRequest", constructorArgs);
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
            lineList.add(indent + "  LDAPResult " + requestID + "Result = connection.add(" + requestID + "Request);");
            lineList.add(indent + "  // The add was processed successfully.");
            lineList.add(indent + '}');
            lineList.add(indent + "catch (LDAPException e)");
            lineList.add(indent + '{');
            lineList.add(indent + "  // The add failed.  Maybe the following will " + "help explain why.");
            lineList.add(indent + "  ResultCode resultCode = e.getResultCode();");
            lineList.add(indent + "  String message = e.getMessage();");
            lineList.add(indent + "  String matchedDN = e.getMatchedDN();");
            lineList.add(indent + "  String[] referralURLs = e.getReferralURLs();");
            lineList.add(indent + "  Control[] responseControls = " + "e.getResponseControls();");
            lineList.add(indent + '}');
        }
    }
}

