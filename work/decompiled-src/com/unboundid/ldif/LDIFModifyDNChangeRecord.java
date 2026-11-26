/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldif;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.ldap.sdk.ChangeType;
import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPInterface;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.ModifyDNRequest;
import com.unboundid.ldap.sdk.RDN;
import com.unboundid.ldif.LDIFChangeRecord;
import com.unboundid.ldif.LDIFWriter;
import com.unboundid.util.ByteStringBuffer;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class LDIFModifyDNChangeRecord
extends LDIFChangeRecord {
    private static final long serialVersionUID = 5804442145450388071L;
    private final boolean deleteOldRDN;
    @Nullable
    private volatile DN parsedNewSuperiorDN;
    @Nullable
    private volatile RDN parsedNewRDN;
    @NotNull
    private final String newRDN;
    @Nullable
    private final String newSuperiorDN;

    public LDIFModifyDNChangeRecord(@NotNull String dn, @NotNull String newRDN, boolean deleteOldRDN, @Nullable String newSuperiorDN) {
        this(dn, newRDN, deleteOldRDN, newSuperiorDN, null);
    }

    public LDIFModifyDNChangeRecord(@NotNull String dn, @NotNull String newRDN, boolean deleteOldRDN, @Nullable String newSuperiorDN, @Nullable List<Control> controls) {
        super(dn, controls);
        Validator.ensureNotNull(newRDN);
        this.newRDN = newRDN;
        this.deleteOldRDN = deleteOldRDN;
        this.newSuperiorDN = newSuperiorDN;
        this.parsedNewRDN = null;
        this.parsedNewSuperiorDN = null;
    }

    public LDIFModifyDNChangeRecord(@NotNull ModifyDNRequest modifyDNRequest) {
        super(modifyDNRequest.getDN(), modifyDNRequest.getControlList());
        this.newRDN = modifyDNRequest.getNewRDN();
        this.deleteOldRDN = modifyDNRequest.deleteOldRDN();
        this.newSuperiorDN = modifyDNRequest.getNewSuperiorDN();
        this.parsedNewRDN = null;
        this.parsedNewSuperiorDN = null;
    }

    @NotNull
    public String getNewRDN() {
        return this.newRDN;
    }

    @NotNull
    public RDN getParsedNewRDN() throws LDAPException {
        if (this.parsedNewRDN == null) {
            this.parsedNewRDN = new RDN(this.newRDN);
        }
        return this.parsedNewRDN;
    }

    public boolean deleteOldRDN() {
        return this.deleteOldRDN;
    }

    @Nullable
    public String getNewSuperiorDN() {
        return this.newSuperiorDN;
    }

    @Nullable
    public DN getParsedNewSuperiorDN() throws LDAPException {
        if (this.parsedNewSuperiorDN == null && this.newSuperiorDN != null) {
            this.parsedNewSuperiorDN = new DN(this.newSuperiorDN);
        }
        return this.parsedNewSuperiorDN;
    }

    @NotNull
    public DN getNewDN() throws LDAPException {
        if (this.newSuperiorDN == null) {
            DN parentDN = this.getParsedDN().getParent();
            if (parentDN == null) {
                return new DN(this.getParsedNewRDN());
            }
            return new DN(this.getParsedNewRDN(), parentDN);
        }
        return new DN(this.getParsedNewRDN(), this.getParsedNewSuperiorDN());
    }

    @NotNull
    public ModifyDNRequest toModifyDNRequest() {
        return this.toModifyDNRequest(true);
    }

    @NotNull
    public ModifyDNRequest toModifyDNRequest(boolean includeControls) {
        ModifyDNRequest modifyDNRequest = new ModifyDNRequest(this.getDN(), this.newRDN, this.deleteOldRDN, this.newSuperiorDN);
        if (includeControls) {
            modifyDNRequest.setControls(this.getControls());
        }
        return modifyDNRequest;
    }

    @Override
    @NotNull
    public ChangeType getChangeType() {
        return ChangeType.MODIFY_DN;
    }

    @Override
    @NotNull
    public LDIFModifyDNChangeRecord duplicate(@Nullable Control ... controls) {
        return new LDIFModifyDNChangeRecord(this.getDN(), this.newRDN, this.deleteOldRDN, this.newSuperiorDN, StaticUtils.toList(controls));
    }

    @Override
    @NotNull
    public LDAPResult processChange(@NotNull LDAPInterface connection, boolean includeControls) throws LDAPException {
        return connection.modifyDN(this.toModifyDNRequest(includeControls));
    }

    @Override
    @NotNull
    public String[] toLDIF(int wrapColumn) {
        List<String> ldifLines = new ArrayList<String>(10);
        LDIFModifyDNChangeRecord.encodeNameAndValue("dn", new ASN1OctetString(this.getDN()), ldifLines);
        for (Control c : this.getControls()) {
            LDIFModifyDNChangeRecord.encodeNameAndValue("control", LDIFModifyDNChangeRecord.encodeControlString(c), ldifLines);
        }
        ldifLines.add("changetype: moddn");
        LDIFModifyDNChangeRecord.encodeNameAndValue("newrdn", new ASN1OctetString(this.newRDN), ldifLines);
        ldifLines.add("deleteoldrdn: " + (this.deleteOldRDN ? "1" : "0"));
        if (this.newSuperiorDN != null) {
            LDIFModifyDNChangeRecord.encodeNameAndValue("newsuperior", new ASN1OctetString(this.newSuperiorDN), ldifLines);
        }
        if (wrapColumn > 2) {
            ldifLines = LDIFWriter.wrapLines(wrapColumn, ldifLines);
        }
        String[] ldifArray = new String[ldifLines.size()];
        ldifLines.toArray(ldifArray);
        return ldifArray;
    }

    @Override
    public void toLDIF(@NotNull ByteStringBuffer buffer, int wrapColumn) {
        LDIFWriter.encodeNameAndValue("dn", new ASN1OctetString(this.getDN()), buffer, wrapColumn);
        buffer.append(StaticUtils.EOL_BYTES);
        for (Control c : this.getControls()) {
            LDIFWriter.encodeNameAndValue("control", LDIFModifyDNChangeRecord.encodeControlString(c), buffer, wrapColumn);
            buffer.append(StaticUtils.EOL_BYTES);
        }
        LDIFWriter.encodeNameAndValue("changetype", new ASN1OctetString("moddn"), buffer, wrapColumn);
        buffer.append(StaticUtils.EOL_BYTES);
        LDIFWriter.encodeNameAndValue("newrdn", new ASN1OctetString(this.newRDN), buffer, wrapColumn);
        buffer.append(StaticUtils.EOL_BYTES);
        if (this.deleteOldRDN) {
            LDIFWriter.encodeNameAndValue("deleteoldrdn", new ASN1OctetString("1"), buffer, wrapColumn);
        } else {
            LDIFWriter.encodeNameAndValue("deleteoldrdn", new ASN1OctetString("0"), buffer, wrapColumn);
        }
        buffer.append(StaticUtils.EOL_BYTES);
        if (this.newSuperiorDN != null) {
            LDIFWriter.encodeNameAndValue("newsuperior", new ASN1OctetString(this.newSuperiorDN), buffer, wrapColumn);
            buffer.append(StaticUtils.EOL_BYTES);
        }
    }

    @Override
    public void toLDIFString(@NotNull StringBuilder buffer, int wrapColumn) {
        LDIFWriter.encodeNameAndValue("dn", new ASN1OctetString(this.getDN()), buffer, wrapColumn);
        buffer.append(StaticUtils.EOL);
        for (Control c : this.getControls()) {
            LDIFWriter.encodeNameAndValue("control", LDIFModifyDNChangeRecord.encodeControlString(c), buffer, wrapColumn);
            buffer.append(StaticUtils.EOL);
        }
        LDIFWriter.encodeNameAndValue("changetype", new ASN1OctetString("moddn"), buffer, wrapColumn);
        buffer.append(StaticUtils.EOL);
        LDIFWriter.encodeNameAndValue("newrdn", new ASN1OctetString(this.newRDN), buffer, wrapColumn);
        buffer.append(StaticUtils.EOL);
        if (this.deleteOldRDN) {
            LDIFWriter.encodeNameAndValue("deleteoldrdn", new ASN1OctetString("1"), buffer, wrapColumn);
        } else {
            LDIFWriter.encodeNameAndValue("deleteoldrdn", new ASN1OctetString("0"), buffer, wrapColumn);
        }
        buffer.append(StaticUtils.EOL);
        if (this.newSuperiorDN != null) {
            LDIFWriter.encodeNameAndValue("newsuperior", new ASN1OctetString(this.newSuperiorDN), buffer, wrapColumn);
            buffer.append(StaticUtils.EOL);
        }
    }

    @Override
    public int hashCode() {
        int hashCode;
        block4: {
            try {
                hashCode = this.getParsedDN().hashCode() + this.getParsedNewRDN().hashCode();
                if (this.newSuperiorDN != null) {
                    hashCode += this.getParsedNewSuperiorDN().hashCode();
                }
            } catch (Exception e) {
                Debug.debugException(e);
                hashCode = StaticUtils.toLowerCase(this.getDN()).hashCode() + StaticUtils.toLowerCase(this.newRDN).hashCode();
                if (this.newSuperiorDN == null) break block4;
                hashCode += StaticUtils.toLowerCase(this.newSuperiorDN).hashCode();
            }
        }
        if (this.deleteOldRDN) {
            ++hashCode;
        }
        return hashCode;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        LDIFModifyDNChangeRecord r;
        block19: {
            block18: {
                block17: {
                    HashSet<Control> c2;
                    if (o == null) {
                        return false;
                    }
                    if (o == this) {
                        return true;
                    }
                    if (!(o instanceof LDIFModifyDNChangeRecord)) {
                        return false;
                    }
                    r = (LDIFModifyDNChangeRecord)o;
                    HashSet<Control> c1 = new HashSet<Control>(this.getControls());
                    if (!c1.equals(c2 = new HashSet<Control>(r.getControls()))) {
                        return false;
                    }
                    try {
                        if (!this.getParsedDN().equals(r.getParsedDN())) {
                            return false;
                        }
                    } catch (Exception e) {
                        Debug.debugException(e);
                        if (StaticUtils.toLowerCase(this.getDN()).equals(StaticUtils.toLowerCase(r.getDN()))) break block17;
                        return false;
                    }
                }
                try {
                    if (!this.getParsedNewRDN().equals(r.getParsedNewRDN())) {
                        return false;
                    }
                } catch (Exception e) {
                    Debug.debugException(e);
                    if (StaticUtils.toLowerCase(this.newRDN).equals(StaticUtils.toLowerCase(r.newRDN))) break block18;
                    return false;
                }
            }
            if (this.newSuperiorDN == null) {
                if (r.newSuperiorDN != null) {
                    return false;
                }
            } else {
                if (r.newSuperiorDN == null) {
                    return false;
                }
                try {
                    if (!this.getParsedNewSuperiorDN().equals(r.getParsedNewSuperiorDN())) {
                        return false;
                    }
                } catch (Exception e) {
                    Debug.debugException(e);
                    if (StaticUtils.toLowerCase(this.newSuperiorDN).equals(StaticUtils.toLowerCase(r.newSuperiorDN))) break block19;
                    return false;
                }
            }
        }
        return this.deleteOldRDN == r.deleteOldRDN;
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        List<Control> controls;
        buffer.append("LDIFModifyDNChangeRecord(dn='");
        buffer.append(this.getDN());
        buffer.append("', newRDN='");
        buffer.append(this.newRDN);
        buffer.append("', deleteOldRDN=");
        buffer.append(this.deleteOldRDN);
        if (this.newSuperiorDN != null) {
            buffer.append(", newSuperiorDN='");
            buffer.append(this.newSuperiorDN);
            buffer.append('\'');
        }
        if (!(controls = this.getControls()).isEmpty()) {
            buffer.append(", controls={");
            Iterator<Control> iterator2 = controls.iterator();
            while (iterator2.hasNext()) {
                iterator2.next().toString(buffer);
                if (!iterator2.hasNext()) continue;
                buffer.append(',');
            }
            buffer.append('}');
        }
        buffer.append(')');
    }
}

