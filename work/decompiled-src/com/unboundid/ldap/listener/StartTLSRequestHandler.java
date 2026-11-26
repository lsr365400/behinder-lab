/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener;

import com.unboundid.asn1.ASN1Buffer;
import com.unboundid.ldap.listener.LDAPListenerClientConnection;
import com.unboundid.ldap.listener.LDAPListenerRequestHandler;
import com.unboundid.ldap.listener.ListenerMessages;
import com.unboundid.ldap.protocol.AbandonRequestProtocolOp;
import com.unboundid.ldap.protocol.AddRequestProtocolOp;
import com.unboundid.ldap.protocol.BindRequestProtocolOp;
import com.unboundid.ldap.protocol.CompareRequestProtocolOp;
import com.unboundid.ldap.protocol.DeleteRequestProtocolOp;
import com.unboundid.ldap.protocol.ExtendedRequestProtocolOp;
import com.unboundid.ldap.protocol.ExtendedResponseProtocolOp;
import com.unboundid.ldap.protocol.LDAPMessage;
import com.unboundid.ldap.protocol.ModifyDNRequestProtocolOp;
import com.unboundid.ldap.protocol.ModifyRequestProtocolOp;
import com.unboundid.ldap.protocol.ProtocolOp;
import com.unboundid.ldap.protocol.SearchRequestProtocolOp;
import com.unboundid.ldap.protocol.UnbindRequestProtocolOp;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.ExtendedRequest;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.extensions.StartTLSExtendedRequest;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.OutputStream;
import java.util.List;
import javax.net.ssl.SSLSocketFactory;

@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class StartTLSRequestHandler
extends LDAPListenerRequestHandler {
    private final boolean requestClientCertificate;
    private final boolean requireClientCertificate;
    @Nullable
    private final LDAPListenerClientConnection connection;
    @NotNull
    private final LDAPListenerRequestHandler requestHandler;
    @NotNull
    private final SSLSocketFactory sslSocketFactory;

    public StartTLSRequestHandler(@NotNull SSLSocketFactory sslSocketFactory, @NotNull LDAPListenerRequestHandler requestHandler) {
        this(sslSocketFactory, requestHandler, false, false);
    }

    public StartTLSRequestHandler(@NotNull SSLSocketFactory sslSocketFactory, @NotNull LDAPListenerRequestHandler requestHandler, boolean requestClientCertificate, boolean requireClientCertificate) {
        this.sslSocketFactory = sslSocketFactory;
        this.requestHandler = requestHandler;
        this.requestClientCertificate = requestClientCertificate;
        this.requireClientCertificate = requireClientCertificate;
        this.connection = null;
    }

    private StartTLSRequestHandler(@NotNull SSLSocketFactory sslSocketFactory, @NotNull LDAPListenerRequestHandler requestHandler, @NotNull LDAPListenerClientConnection connection, boolean requestClientCertificate, boolean requireClientCertificate) {
        this.sslSocketFactory = sslSocketFactory;
        this.requestHandler = requestHandler;
        this.connection = connection;
        this.requestClientCertificate = requestClientCertificate;
        this.requireClientCertificate = requireClientCertificate;
    }

    @Override
    @NotNull
    public StartTLSRequestHandler newInstance(@NotNull LDAPListenerClientConnection connection) throws LDAPException {
        return new StartTLSRequestHandler(this.sslSocketFactory, this.requestHandler.newInstance(connection), connection, this.requestClientCertificate, this.requireClientCertificate);
    }

    @Override
    public void closeInstance() {
        this.requestHandler.closeInstance();
    }

    @Override
    public void processAbandonRequest(int messageID, @NotNull AbandonRequestProtocolOp request, @NotNull List<Control> controls) {
        this.requestHandler.processAbandonRequest(messageID, request, controls);
    }

    @Override
    @NotNull
    public LDAPMessage processAddRequest(int messageID, @NotNull AddRequestProtocolOp request, @NotNull List<Control> controls) {
        return this.requestHandler.processAddRequest(messageID, request, controls);
    }

    @Override
    @NotNull
    public LDAPMessage processBindRequest(int messageID, @NotNull BindRequestProtocolOp request, @NotNull List<Control> controls) {
        return this.requestHandler.processBindRequest(messageID, request, controls);
    }

    @Override
    @NotNull
    public LDAPMessage processCompareRequest(int messageID, @NotNull CompareRequestProtocolOp request, @NotNull List<Control> controls) {
        return this.requestHandler.processCompareRequest(messageID, request, controls);
    }

    @Override
    @NotNull
    public LDAPMessage processDeleteRequest(int messageID, @NotNull DeleteRequestProtocolOp request, @NotNull List<Control> controls) {
        return this.requestHandler.processDeleteRequest(messageID, request, controls);
    }

    @Override
    @NotNull
    public LDAPMessage processExtendedRequest(int messageID, @NotNull ExtendedRequestProtocolOp request, @NotNull List<Control> controls) {
        if (request.getOID().equals("1.3.6.1.4.1.1466.20037")) {
            try {
                StartTLSExtendedRequest startTLSRequest = new StartTLSExtendedRequest(new ExtendedRequest(request.getOID(), request.getValue()));
                OutputStream clearOutputStream = this.connection.convertToTLS(this.sslSocketFactory, this.requestClientCertificate, this.requireClientCertificate);
                LDAPMessage responseMessage = new LDAPMessage(messageID, (ProtocolOp)new ExtendedResponseProtocolOp(0, null, null, null, null, null), new Control[0]);
                ASN1Buffer buffer = new ASN1Buffer();
                responseMessage.writeTo(buffer);
                try {
                    buffer.writeTo(clearOutputStream);
                    clearOutputStream.flush();
                } catch (Exception e) {
                    Debug.debugException(e);
                    LDAPException le = new LDAPException(ResultCode.LOCAL_ERROR, ListenerMessages.ERR_START_TLS_REQUEST_HANDLER_WRITE_RESPONSE_FAILURE.get(StaticUtils.getExceptionMessage(e)), e);
                    this.connection.close(le);
                    throw le;
                }
                return responseMessage;
            } catch (LDAPException le) {
                Debug.debugException(le);
                return new LDAPMessage(messageID, (ProtocolOp)new ExtendedResponseProtocolOp(le.getResultCode().intValue(), le.getMatchedDN(), le.getDiagnosticMessage(), StaticUtils.toList(le.getReferralURLs()), null, null), le.getResponseControls());
            }
        }
        return this.requestHandler.processExtendedRequest(messageID, request, controls);
    }

    @Override
    @NotNull
    public LDAPMessage processModifyRequest(int messageID, @NotNull ModifyRequestProtocolOp request, @NotNull List<Control> controls) {
        return this.requestHandler.processModifyRequest(messageID, request, controls);
    }

    @Override
    @NotNull
    public LDAPMessage processModifyDNRequest(int messageID, @NotNull ModifyDNRequestProtocolOp request, @NotNull List<Control> controls) {
        return this.requestHandler.processModifyDNRequest(messageID, request, controls);
    }

    @Override
    @NotNull
    public LDAPMessage processSearchRequest(int messageID, @NotNull SearchRequestProtocolOp request, @NotNull List<Control> controls) {
        return this.requestHandler.processSearchRequest(messageID, request, controls);
    }

    @Override
    public void processUnbindRequest(int messageID, @NotNull UnbindRequestProtocolOp request, @NotNull List<Control> controls) {
        this.requestHandler.processUnbindRequest(messageID, request, controls);
    }
}

