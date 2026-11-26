/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.ssl.cert;

import com.unboundid.asn1.ASN1Element;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.util.Debug;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.OID;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.ssl.cert.CertException;
import com.unboundid.util.ssl.cert.CertMessages;
import com.unboundid.util.ssl.cert.GeneralNames;
import com.unboundid.util.ssl.cert.IssuerAlternativeNameExtension;
import com.unboundid.util.ssl.cert.SubjectAlternativeNameExtension;
import com.unboundid.util.ssl.cert.X509CertificateExtension;
import java.net.InetAddress;
import java.util.Iterator;
import java.util.List;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public abstract class GeneralAlternativeNameExtension
extends X509CertificateExtension {
    private static final long serialVersionUID = -1076071031835517176L;
    @NotNull
    private final GeneralNames generalNames;

    protected GeneralAlternativeNameExtension(@NotNull OID oid, boolean isCritical, @NotNull GeneralNames generalNames) throws CertException {
        super(oid, isCritical, generalNames.encode().encode());
        this.generalNames = generalNames;
    }

    protected GeneralAlternativeNameExtension(@NotNull X509CertificateExtension extension) throws CertException {
        super(extension);
        try {
            this.generalNames = new GeneralNames(ASN1Element.decode(extension.getValue()));
        } catch (Exception e) {
            Debug.debugException(e);
            String name = extension.getOID().equals(SubjectAlternativeNameExtension.SUBJECT_ALTERNATIVE_NAME_OID) ? CertMessages.INFO_SUBJECT_ALT_NAME_EXTENSION_NAME.get() : (extension.getOID().equals(IssuerAlternativeNameExtension.ISSUER_ALTERNATIVE_NAME_OID) ? CertMessages.INFO_ISSUER_ALT_NAME_EXTENSION_NAME.get() : extension.getOID().toString());
            throw new CertException(CertMessages.ERR_GENERAL_ALT_NAME_EXTENSION_CANNOT_PARSE.get(String.valueOf(extension), name, StaticUtils.getExceptionMessage(e)), e);
        }
    }

    @NotNull
    public final GeneralNames getGeneralNames() {
        return this.generalNames;
    }

    @NotNull
    public final List<ObjectPair<OID, ASN1Element>> getOtherNames() {
        return this.generalNames.getOtherNames();
    }

    @NotNull
    public final List<String> getRFC822Names() {
        return this.generalNames.getRFC822Names();
    }

    @NotNull
    public final List<String> getDNSNames() {
        return this.generalNames.getDNSNames();
    }

    @NotNull
    public final List<ASN1Element> getX400Addresses() {
        return this.generalNames.getX400Addresses();
    }

    @NotNull
    public final List<DN> getDirectoryNames() {
        return this.generalNames.getDirectoryNames();
    }

    @NotNull
    public final List<ASN1Element> getEDIPartyNames() {
        return this.generalNames.getEDIPartyNames();
    }

    @NotNull
    public final List<String> getUniformResourceIdentifiers() {
        return this.generalNames.getUniformResourceIdentifiers();
    }

    @NotNull
    public final List<InetAddress> getIPAddresses() {
        return this.generalNames.getIPAddresses();
    }

    @NotNull
    public final List<OID> getRegisteredIDs() {
        return this.generalNames.getRegisteredIDs();
    }

    protected void toString(@NotNull String extensionName, @NotNull StringBuilder buffer) {
        Iterator<Object> iterator2;
        buffer.append(extensionName);
        buffer.append("(oid='");
        buffer.append(this.getOID());
        buffer.append("', isCritical=");
        buffer.append(this.isCritical());
        if (!this.getDNSNames().isEmpty()) {
            buffer.append(", dnsNames={");
            iterator2 = this.getDNSNames().iterator();
            while (iterator2.hasNext()) {
                buffer.append('\'');
                buffer.append((String)iterator2.next());
                buffer.append('\'');
                if (!iterator2.hasNext()) continue;
                buffer.append(',');
            }
            buffer.append('}');
        }
        if (!this.getIPAddresses().isEmpty()) {
            buffer.append(", ipAddresses={");
            iterator2 = this.getIPAddresses().iterator();
            while (iterator2.hasNext()) {
                buffer.append('\'');
                buffer.append(((InetAddress)iterator2.next()).getHostAddress());
                buffer.append('\'');
                if (!iterator2.hasNext()) continue;
                buffer.append(',');
            }
            buffer.append('}');
        }
        if (!this.getRFC822Names().isEmpty()) {
            buffer.append(", rfc822Names={");
            iterator2 = this.getRFC822Names().iterator();
            while (iterator2.hasNext()) {
                buffer.append('\'');
                buffer.append((String)iterator2.next());
                buffer.append('\'');
                if (!iterator2.hasNext()) continue;
                buffer.append(',');
            }
            buffer.append('}');
        }
        if (!this.getDirectoryNames().isEmpty()) {
            buffer.append(", directoryNames={");
            iterator2 = this.getDirectoryNames().iterator();
            while (iterator2.hasNext()) {
                buffer.append('\'');
                buffer.append(iterator2.next());
                buffer.append('\'');
                if (!iterator2.hasNext()) continue;
                buffer.append(',');
            }
            buffer.append('}');
        }
        if (!this.getUniformResourceIdentifiers().isEmpty()) {
            buffer.append(", uniformResourceIdentifiers={");
            iterator2 = this.getUniformResourceIdentifiers().iterator();
            while (iterator2.hasNext()) {
                buffer.append('\'');
                buffer.append((String)iterator2.next());
                buffer.append('\'');
                if (!iterator2.hasNext()) continue;
                buffer.append(',');
            }
            buffer.append('}');
        }
        if (!this.getRegisteredIDs().isEmpty()) {
            buffer.append(", registeredIDs={");
            iterator2 = this.getRegisteredIDs().iterator();
            while (iterator2.hasNext()) {
                buffer.append('\'');
                buffer.append(iterator2.next());
                buffer.append('\'');
                if (!iterator2.hasNext()) continue;
                buffer.append(',');
            }
            buffer.append('}');
        }
        if (!this.getOtherNames().isEmpty()) {
            buffer.append(", otherNameCount=");
            buffer.append(this.getOtherNames().size());
        }
        if (!this.getX400Addresses().isEmpty()) {
            buffer.append(", x400AddressCount=");
            buffer.append(this.getX400Addresses().size());
        }
        if (!this.getEDIPartyNames().isEmpty()) {
            buffer.append(", ediPartyNameCount=");
            buffer.append(this.getEDIPartyNames().size());
        }
        buffer.append(')');
    }
}

