/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.listener.IntermediateResponseTransformer;
import com.unboundid.ldap.listener.LDAPListenerClientConnection;
import com.unboundid.ldap.listener.LDAPListenerRequestHandler;
import com.unboundid.ldap.listener.SearchEntryTransformer;
import com.unboundid.ldap.listener.SearchReferenceTransformer;
import com.unboundid.ldap.protocol.AbandonRequestProtocolOp;
import com.unboundid.ldap.protocol.AddRequestProtocolOp;
import com.unboundid.ldap.protocol.AddResponseProtocolOp;
import com.unboundid.ldap.protocol.BindRequestProtocolOp;
import com.unboundid.ldap.protocol.BindResponseProtocolOp;
import com.unboundid.ldap.protocol.CompareRequestProtocolOp;
import com.unboundid.ldap.protocol.CompareResponseProtocolOp;
import com.unboundid.ldap.protocol.DeleteRequestProtocolOp;
import com.unboundid.ldap.protocol.DeleteResponseProtocolOp;
import com.unboundid.ldap.protocol.ExtendedRequestProtocolOp;
import com.unboundid.ldap.protocol.ExtendedResponseProtocolOp;
import com.unboundid.ldap.protocol.IntermediateResponseProtocolOp;
import com.unboundid.ldap.protocol.LDAPMessage;
import com.unboundid.ldap.protocol.ModifyDNRequestProtocolOp;
import com.unboundid.ldap.protocol.ModifyDNResponseProtocolOp;
import com.unboundid.ldap.protocol.ModifyRequestProtocolOp;
import com.unboundid.ldap.protocol.ModifyResponseProtocolOp;
import com.unboundid.ldap.protocol.SearchRequestProtocolOp;
import com.unboundid.ldap.protocol.SearchResultDoneProtocolOp;
import com.unboundid.ldap.protocol.SearchResultEntryProtocolOp;
import com.unboundid.ldap.protocol.SearchResultReferenceProtocolOp;
import com.unboundid.ldap.protocol.UnbindRequestProtocolOp;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldif.LDIFModifyChangeRecord;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class LDAPDebuggerRequestHandler
extends LDAPListenerRequestHandler
implements IntermediateResponseTransformer,
SearchEntryTransformer,
SearchReferenceTransformer {
    @NotNull
    private static final ThreadLocal<StringBuilder> BUFFERS = new ThreadLocal();
    @NotNull
    private final Handler logHandler;
    @NotNull
    private final LDAPListenerRequestHandler requestHandler;
    @Nullable
    private final String headerString;

    public LDAPDebuggerRequestHandler(@NotNull Handler logHandler, @NotNull LDAPListenerRequestHandler requestHandler) {
        Validator.ensureNotNull(logHandler, requestHandler);
        this.logHandler = logHandler;
        this.requestHandler = requestHandler;
        this.headerString = null;
    }

    private LDAPDebuggerRequestHandler(@NotNull Handler logHandler, @NotNull LDAPListenerRequestHandler requestHandler, @NotNull String headerString) {
        Validator.ensureNotNull(logHandler, requestHandler);
        this.logHandler = logHandler;
        this.requestHandler = requestHandler;
        this.headerString = headerString;
    }

    @Override
    @NotNull
    public LDAPDebuggerRequestHandler newInstance(@NotNull LDAPListenerClientConnection connection) throws LDAPException {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        Socket s = connection.getSocket();
        b.append("conn=");
        b.append(connection.getConnectionID());
        b.append(" from=\"");
        b.append(s.getInetAddress().getHostAddress());
        b.append(':');
        b.append(s.getPort());
        b.append("\" to=\"");
        b.append(s.getLocalAddress().getHostAddress());
        b.append(':');
        b.append(s.getLocalPort());
        b.append('\"');
        b.append(StaticUtils.EOL);
        String header = b.toString();
        LDAPDebuggerRequestHandler h = new LDAPDebuggerRequestHandler(this.logHandler, this.requestHandler.newInstance(connection), header);
        connection.addIntermediateResponseTransformer(h);
        connection.addSearchEntryTransformer(h);
        connection.addSearchReferenceTransformer(h);
        this.logHandler.publish(new LogRecord(Level.INFO, "CONNECT " + header));
        this.logHandler.flush();
        return h;
    }

    @Override
    public void closeInstance() {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        b.append("DISCONNECT ");
        b.append(this.headerString);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        this.requestHandler.closeInstance();
    }

    @Override
    public void processAbandonRequest(int messageID, @NotNull AbandonRequestProtocolOp request, @NotNull List<Control> controls) {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Abandon Request Protocol Op:").append(StaticUtils.EOL);
        b.append("          ID to Abandon:  ").append(request.getIDToAbandon()).append(StaticUtils.EOL);
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        this.requestHandler.processAbandonRequest(messageID, request, controls);
    }

    @Override
    @NotNull
    public LDAPMessage processAddRequest(int messageID, @NotNull AddRequestProtocolOp request, @NotNull List<Control> controls) {
        String[] ldifLines;
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Add Request Protocol Op:").append(StaticUtils.EOL);
        Entry e = new Entry(request.getDN(), request.getAttributes());
        for (String line : ldifLines = e.toLDIF(80)) {
            b.append("          ").append(line).append(StaticUtils.EOL);
        }
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        LDAPMessage responseMessage = this.requestHandler.processAddRequest(messageID, request, controls);
        b.setLength(0);
        this.appendHeader(b, responseMessage.getMessageID());
        b.append("     Add Response Protocol Op:").append(StaticUtils.EOL);
        AddResponseProtocolOp protocolOp = responseMessage.getAddResponseProtocolOp();
        LDAPDebuggerRequestHandler.appendResponse(b, protocolOp.getResultCode(), protocolOp.getDiagnosticMessage(), protocolOp.getMatchedDN(), protocolOp.getReferralURLs());
        LDAPDebuggerRequestHandler.appendControls(b, responseMessage.getControls());
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return responseMessage;
    }

    @Override
    @NotNull
    public LDAPMessage processBindRequest(int messageID, @NotNull BindRequestProtocolOp request, @NotNull List<Control> controls) {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Bind Request Protocol Op:").append(StaticUtils.EOL);
        b.append("          LDAP Version:  ").append(request.getVersion()).append(StaticUtils.EOL);
        b.append("          Bind DN:  ").append(request.getBindDN()).append(StaticUtils.EOL);
        switch (request.getCredentialsType()) {
            case -128: {
                b.append("          Credentials Type:  SIMPLE").append(StaticUtils.EOL);
                b.append("               Password:  ").append(request.getSimplePassword()).append(StaticUtils.EOL);
                break;
            }
            case -93: {
                b.append("          Credentials Type:  SASL").append(StaticUtils.EOL);
                b.append("               Mechanism:  ").append(request.getSASLMechanism()).append(StaticUtils.EOL);
                ASN1OctetString saslCredentials = request.getSASLCredentials();
                if (saslCredentials == null) break;
                b.append("               Encoded Credentials:");
                b.append(StaticUtils.EOL);
                StaticUtils.toHexPlusASCII(saslCredentials.getValue(), 20, b);
            }
        }
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        LDAPMessage responseMessage = this.requestHandler.processBindRequest(messageID, request, controls);
        b.setLength(0);
        this.appendHeader(b, responseMessage.getMessageID());
        b.append("     Bind Response Protocol Op:").append(StaticUtils.EOL);
        BindResponseProtocolOp protocolOp = responseMessage.getBindResponseProtocolOp();
        LDAPDebuggerRequestHandler.appendResponse(b, protocolOp.getResultCode(), protocolOp.getDiagnosticMessage(), protocolOp.getMatchedDN(), protocolOp.getReferralURLs());
        ASN1OctetString serverSASLCredentials = protocolOp.getServerSASLCredentials();
        if (serverSASLCredentials != null) {
            b.append("               Encoded Server SASL Credentials:");
            b.append(StaticUtils.EOL);
            StaticUtils.toHexPlusASCII(serverSASLCredentials.getValue(), 20, b);
        }
        LDAPDebuggerRequestHandler.appendControls(b, responseMessage.getControls());
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return responseMessage;
    }

    @Override
    @NotNull
    public LDAPMessage processCompareRequest(int messageID, @NotNull CompareRequestProtocolOp request, @NotNull List<Control> controls) {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Compare Request Protocol Op:").append(StaticUtils.EOL);
        b.append("          DN:  ").append(request.getDN()).append(StaticUtils.EOL);
        b.append("          Attribute Type:  ").append(request.getAttributeName()).append(StaticUtils.EOL);
        b.append("          Assertion Value:  ").append(request.getAssertionValue().stringValue()).append(StaticUtils.EOL);
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        LDAPMessage responseMessage = this.requestHandler.processCompareRequest(messageID, request, controls);
        b.setLength(0);
        this.appendHeader(b, responseMessage.getMessageID());
        b.append("     Compare Response Protocol Op:").append(StaticUtils.EOL);
        CompareResponseProtocolOp protocolOp = responseMessage.getCompareResponseProtocolOp();
        LDAPDebuggerRequestHandler.appendResponse(b, protocolOp.getResultCode(), protocolOp.getDiagnosticMessage(), protocolOp.getMatchedDN(), protocolOp.getReferralURLs());
        LDAPDebuggerRequestHandler.appendControls(b, responseMessage.getControls());
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return responseMessage;
    }

    @Override
    @NotNull
    public LDAPMessage processDeleteRequest(int messageID, @NotNull DeleteRequestProtocolOp request, @NotNull List<Control> controls) {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Delete Request Protocol Op:").append(StaticUtils.EOL);
        b.append("          DN:  ").append(request.getDN()).append(StaticUtils.EOL);
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        LDAPMessage responseMessage = this.requestHandler.processDeleteRequest(messageID, request, controls);
        b.setLength(0);
        this.appendHeader(b, responseMessage.getMessageID());
        b.append("     Delete Response Protocol Op:").append(StaticUtils.EOL);
        DeleteResponseProtocolOp protocolOp = responseMessage.getDeleteResponseProtocolOp();
        LDAPDebuggerRequestHandler.appendResponse(b, protocolOp.getResultCode(), protocolOp.getDiagnosticMessage(), protocolOp.getMatchedDN(), protocolOp.getReferralURLs());
        LDAPDebuggerRequestHandler.appendControls(b, responseMessage.getControls());
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return responseMessage;
    }

    @Override
    @NotNull
    public LDAPMessage processExtendedRequest(int messageID, @NotNull ExtendedRequestProtocolOp request, @NotNull List<Control> controls) {
        ASN1OctetString responseValue;
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Extended Request Protocol Op:").append(StaticUtils.EOL);
        b.append("          Request OID:  ").append(request.getOID()).append(StaticUtils.EOL);
        ASN1OctetString requestValue = request.getValue();
        if (requestValue != null) {
            b.append("          Encoded Request Value:");
            b.append(StaticUtils.EOL);
            StaticUtils.toHexPlusASCII(requestValue.getValue(), 15, b);
        }
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        LDAPMessage responseMessage = this.requestHandler.processExtendedRequest(messageID, request, controls);
        b.setLength(0);
        this.appendHeader(b, responseMessage.getMessageID());
        b.append("     Extended Response Protocol Op:").append(StaticUtils.EOL);
        ExtendedResponseProtocolOp protocolOp = responseMessage.getExtendedResponseProtocolOp();
        LDAPDebuggerRequestHandler.appendResponse(b, protocolOp.getResultCode(), protocolOp.getDiagnosticMessage(), protocolOp.getMatchedDN(), protocolOp.getReferralURLs());
        String responseOID = protocolOp.getResponseOID();
        if (responseOID != null) {
            b.append("          Response OID:  ").append(responseOID).append(StaticUtils.EOL);
        }
        if ((responseValue = protocolOp.getResponseValue()) != null) {
            b.append("          Encoded Response Value:");
            b.append(StaticUtils.EOL);
            StaticUtils.toHexPlusASCII(responseValue.getValue(), 15, b);
        }
        LDAPDebuggerRequestHandler.appendControls(b, responseMessage.getControls());
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return responseMessage;
    }

    @Override
    @NotNull
    public LDAPMessage processModifyRequest(int messageID, @NotNull ModifyRequestProtocolOp request, @NotNull List<Control> controls) {
        String[] ldifLines;
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Modify Request Protocol Op:").append(StaticUtils.EOL);
        LDIFModifyChangeRecord changeRecord = new LDIFModifyChangeRecord(request.getDN(), request.getModifications());
        for (String line : ldifLines = changeRecord.toLDIF(80)) {
            b.append("          ").append(line).append(StaticUtils.EOL);
        }
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        LDAPMessage responseMessage = this.requestHandler.processModifyRequest(messageID, request, controls);
        b.setLength(0);
        this.appendHeader(b, responseMessage.getMessageID());
        b.append("     Modify Response Protocol Op:").append(StaticUtils.EOL);
        ModifyResponseProtocolOp protocolOp = responseMessage.getModifyResponseProtocolOp();
        LDAPDebuggerRequestHandler.appendResponse(b, protocolOp.getResultCode(), protocolOp.getDiagnosticMessage(), protocolOp.getMatchedDN(), protocolOp.getReferralURLs());
        LDAPDebuggerRequestHandler.appendControls(b, responseMessage.getControls());
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return responseMessage;
    }

    @Override
    @NotNull
    public LDAPMessage processModifyDNRequest(int messageID, @NotNull ModifyDNRequestProtocolOp request, @NotNull List<Control> controls) {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Modify DN Request Protocol Op:").append(StaticUtils.EOL);
        b.append("          DN:  ").append(request.getDN()).append(StaticUtils.EOL);
        b.append("          New RDN:  ").append(request.getNewRDN()).append(StaticUtils.EOL);
        b.append("          Delete Old RDN:  ").append(request.deleteOldRDN()).append(StaticUtils.EOL);
        String newSuperior = request.getNewSuperiorDN();
        if (newSuperior != null) {
            b.append("          New Superior DN:  ").append(newSuperior).append(StaticUtils.EOL);
        }
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        LDAPMessage responseMessage = this.requestHandler.processModifyDNRequest(messageID, request, controls);
        b.setLength(0);
        this.appendHeader(b, responseMessage.getMessageID());
        b.append("     Modify DN Response Protocol Op:").append(StaticUtils.EOL);
        ModifyDNResponseProtocolOp protocolOp = responseMessage.getModifyDNResponseProtocolOp();
        LDAPDebuggerRequestHandler.appendResponse(b, protocolOp.getResultCode(), protocolOp.getDiagnosticMessage(), protocolOp.getMatchedDN(), protocolOp.getReferralURLs());
        LDAPDebuggerRequestHandler.appendControls(b, responseMessage.getControls());
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return responseMessage;
    }

    @Override
    @NotNull
    public LDAPMessage processSearchRequest(int messageID, @NotNull SearchRequestProtocolOp request, @NotNull List<Control> controls) {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Search Request Protocol Op:").append(StaticUtils.EOL);
        b.append("          Base DN:  ").append(request.getBaseDN()).append(StaticUtils.EOL);
        b.append("          Scope:  ").append(request.getScope()).append(StaticUtils.EOL);
        b.append("          Dereference Policy:  ").append(request.getDerefPolicy()).append(StaticUtils.EOL);
        b.append("          Size Limit:  ").append(request.getSizeLimit()).append(StaticUtils.EOL);
        b.append("          Time Limit:  ").append(request.getSizeLimit()).append(StaticUtils.EOL);
        b.append("          Types Only:  ").append(request.typesOnly()).append(StaticUtils.EOL);
        b.append("          Filter:  ");
        request.getFilter().toString(b);
        b.append(StaticUtils.EOL);
        List<String> attributes = request.getAttributes();
        if (!attributes.isEmpty()) {
            b.append("          Requested Attributes:").append(StaticUtils.EOL);
            for (String attr : attributes) {
                b.append("               ").append(attr).append(StaticUtils.EOL);
            }
        }
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        LDAPMessage responseMessage = this.requestHandler.processSearchRequest(messageID, request, controls);
        b.setLength(0);
        this.appendHeader(b, responseMessage.getMessageID());
        b.append("     Search Result Done Protocol Op:").append(StaticUtils.EOL);
        SearchResultDoneProtocolOp protocolOp = responseMessage.getSearchResultDoneProtocolOp();
        LDAPDebuggerRequestHandler.appendResponse(b, protocolOp.getResultCode(), protocolOp.getDiagnosticMessage(), protocolOp.getMatchedDN(), protocolOp.getReferralURLs());
        LDAPDebuggerRequestHandler.appendControls(b, responseMessage.getControls());
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return responseMessage;
    }

    @Override
    public void processUnbindRequest(int messageID, @NotNull UnbindRequestProtocolOp request, @NotNull List<Control> controls) {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Unbind Request Protocol Op:").append(StaticUtils.EOL);
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        this.requestHandler.processUnbindRequest(messageID, request, controls);
    }

    @NotNull
    private static StringBuilder getBuffer() {
        StringBuilder b = BUFFERS.get();
        if (b == null) {
            b = new StringBuilder();
            BUFFERS.set(b);
        } else {
            b.setLength(0);
        }
        return b;
    }

    private void appendHeader(@NotNull StringBuilder b, int messageID) {
        b.append(this.headerString);
        b.append("LDAP Message:").append(StaticUtils.EOL);
        b.append("     Message ID:  ").append(messageID).append(StaticUtils.EOL);
    }

    private static void appendResponse(@NotNull StringBuilder b, int resultCode, @Nullable String diagnosticMessage, @Nullable String matchedDN, @NotNull List<String> referralURLs) {
        b.append("          Result Code:  ").append(ResultCode.valueOf(resultCode)).append(StaticUtils.EOL);
        if (diagnosticMessage != null) {
            b.append("          Diagnostic Message:  ").append(diagnosticMessage).append(StaticUtils.EOL);
        }
        if (matchedDN != null) {
            b.append("          Matched DN:  ").append(matchedDN).append(StaticUtils.EOL);
        }
        if (!referralURLs.isEmpty()) {
            b.append("          Referral URLs:").append(StaticUtils.EOL);
            for (String url : referralURLs) {
                b.append("               ").append(url).append(StaticUtils.EOL);
            }
        }
    }

    private static void appendControls(@NotNull StringBuilder b, @NotNull List<Control> controls) {
        if (!controls.isEmpty()) {
            b.append("     Controls:").append(StaticUtils.EOL);
            int index = 1;
            for (Control c : controls) {
                b.append("          Control ");
                b.append(index++);
                b.append(StaticUtils.EOL);
                b.append("               OID:  ");
                b.append(c.getOID());
                b.append(StaticUtils.EOL);
                b.append("               Is Critical:  ");
                b.append(c.isCritical());
                b.append(StaticUtils.EOL);
                ASN1OctetString value = c.getValue();
                if (value != null && value.getValueLength() > 0) {
                    b.append("               Encoded Value:");
                    b.append(StaticUtils.EOL);
                    StaticUtils.toHexPlusASCII(value.getValue(), 20, b);
                }
                if (c.getClass().getName().equals(Control.class.getName())) continue;
                b.append("               String Representation:  ");
                c.toString(b);
                b.append(StaticUtils.EOL);
            }
        }
    }

    private static void appendControls(@NotNull StringBuilder b, @NotNull Control[] controls) {
        LDAPDebuggerRequestHandler.appendControls(b, Arrays.asList(controls));
    }

    @Override
    @NotNull
    public ObjectPair<IntermediateResponseProtocolOp, Control[]> transformIntermediateResponse(int messageID, @NotNull IntermediateResponseProtocolOp response, @NotNull Control[] controls) {
        ASN1OctetString value;
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Intermediate Response Protocol Op:").append(StaticUtils.EOL);
        String oid = response.getOID();
        if (oid != null) {
            b.append("          OID:  ").append(oid).append(StaticUtils.EOL);
        }
        if ((value = response.getValue()) != null) {
            b.append("          Encoded Value:");
            b.append(StaticUtils.EOL);
            StaticUtils.toHexPlusASCII(value.getValue(), 15, b);
        }
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return new ObjectPair<IntermediateResponseProtocolOp, Control[]>(response, controls);
    }

    @Override
    @NotNull
    public ObjectPair<SearchResultEntryProtocolOp, Control[]> transformEntry(int messageID, @NotNull SearchResultEntryProtocolOp entry, @NotNull Control[] controls) {
        String[] ldifLines;
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Search Result Entry Protocol Op:").append(StaticUtils.EOL);
        Entry e = new Entry(entry.getDN(), entry.getAttributes());
        for (String line : ldifLines = e.toLDIF(80)) {
            b.append("          ").append(line).append(StaticUtils.EOL);
        }
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return new ObjectPair<SearchResultEntryProtocolOp, Control[]>(entry, controls);
    }

    @Override
    @NotNull
    public ObjectPair<SearchResultReferenceProtocolOp, Control[]> transformReference(int messageID, @NotNull SearchResultReferenceProtocolOp reference, @NotNull Control[] controls) {
        StringBuilder b = LDAPDebuggerRequestHandler.getBuffer();
        this.appendHeader(b, messageID);
        b.append("     Search Result Reference Protocol Op:").append(StaticUtils.EOL);
        b.append("          Referral URLs:").append(StaticUtils.EOL);
        for (String url : reference.getReferralURLs()) {
            b.append("               ").append(url).append(StaticUtils.EOL);
        }
        LDAPDebuggerRequestHandler.appendControls(b, controls);
        this.logHandler.publish(new LogRecord(Level.INFO, b.toString()));
        this.logHandler.flush();
        return new ObjectPair<SearchResultReferenceProtocolOp, Control[]>(reference, controls);
    }
}

