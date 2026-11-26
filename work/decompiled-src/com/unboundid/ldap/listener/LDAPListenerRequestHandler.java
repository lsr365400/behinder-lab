/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener;

import com.unboundid.ldap.listener.LDAPListenerClientConnection;
import com.unboundid.ldap.protocol.AbandonRequestProtocolOp;
import com.unboundid.ldap.protocol.AddRequestProtocolOp;
import com.unboundid.ldap.protocol.BindRequestProtocolOp;
import com.unboundid.ldap.protocol.CompareRequestProtocolOp;
import com.unboundid.ldap.protocol.DeleteRequestProtocolOp;
import com.unboundid.ldap.protocol.ExtendedRequestProtocolOp;
import com.unboundid.ldap.protocol.LDAPMessage;
import com.unboundid.ldap.protocol.ModifyDNRequestProtocolOp;
import com.unboundid.ldap.protocol.ModifyRequestProtocolOp;
import com.unboundid.ldap.protocol.SearchRequestProtocolOp;
import com.unboundid.ldap.protocol.UnbindRequestProtocolOp;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.util.Extensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.List;

@Extensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_NOT_THREADSAFE)
public abstract class LDAPListenerRequestHandler {
    @NotNull
    public abstract LDAPListenerRequestHandler newInstance(@NotNull LDAPListenerClientConnection var1) throws LDAPException;

    public void closeInstance() {
    }

    public void processAbandonRequest(int messageID, @NotNull AbandonRequestProtocolOp request, @NotNull List<Control> controls) {
    }

    @NotNull
    public abstract LDAPMessage processAddRequest(int var1, @NotNull AddRequestProtocolOp var2, @NotNull List<Control> var3);

    @NotNull
    public abstract LDAPMessage processBindRequest(int var1, @NotNull BindRequestProtocolOp var2, @NotNull List<Control> var3);

    @NotNull
    public abstract LDAPMessage processCompareRequest(int var1, @NotNull CompareRequestProtocolOp var2, @NotNull List<Control> var3);

    @NotNull
    public abstract LDAPMessage processDeleteRequest(int var1, @NotNull DeleteRequestProtocolOp var2, @NotNull List<Control> var3);

    @NotNull
    public abstract LDAPMessage processExtendedRequest(int var1, @NotNull ExtendedRequestProtocolOp var2, @NotNull List<Control> var3);

    @NotNull
    public abstract LDAPMessage processModifyRequest(int var1, @NotNull ModifyRequestProtocolOp var2, @NotNull List<Control> var3);

    @NotNull
    public abstract LDAPMessage processModifyDNRequest(int var1, @NotNull ModifyDNRequestProtocolOp var2, @NotNull List<Control> var3);

    @NotNull
    public abstract LDAPMessage processSearchRequest(int var1, @NotNull SearchRequestProtocolOp var2, @NotNull List<Control> var3);

    public void processUnbindRequest(int messageID, @NotNull UnbindRequestProtocolOp request, @NotNull List<Control> controls) {
    }
}

