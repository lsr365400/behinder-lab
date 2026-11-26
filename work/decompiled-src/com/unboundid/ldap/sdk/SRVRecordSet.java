/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPMessages;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SRVRecord;
import com.unboundid.ldap.sdk.SRVRecordPrioritySet;
import com.unboundid.util.Debug;
import com.unboundid.util.DebugType;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.logging.Level;
import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
final class SRVRecordSet
implements Serializable {
    @NotNull
    private static final String DNS_ATTR_SRV = "SRV";
    @NotNull
    private static final String[] ATTRIBUTE_IDS = new String[]{"SRV"};
    private static final long serialVersionUID = 7075112952759306499L;
    private final int totalRecords;
    @NotNull
    private final List<SRVRecord> allRecords;
    @NotNull
    private final List<SRVRecordPrioritySet> recordSets;
    private final long expirationTime;

    SRVRecordSet(long expirationTime, @NotNull List<SRVRecord> records) {
        this.expirationTime = expirationTime;
        this.allRecords = Collections.unmodifiableList(records);
        this.totalRecords = records.size();
        TreeMap<Long, ArrayList<SRVRecord>> m = new TreeMap<Long, ArrayList<SRVRecord>>();
        for (SRVRecord r : records) {
            Long priority = r.getPriority();
            ArrayList<SRVRecord> l = (ArrayList<SRVRecord>)m.get(priority);
            if (l == null) {
                l = new ArrayList<SRVRecord>(records.size());
                m.put(priority, l);
            }
            l.add(r);
        }
        ArrayList<SRVRecordPrioritySet> l = new ArrayList<SRVRecordPrioritySet>(m.size());
        for (Map.Entry e : m.entrySet()) {
            l.add(new SRVRecordPrioritySet((Long)e.getKey(), (List)e.getValue()));
        }
        this.recordSets = Collections.unmodifiableList(l);
    }

    long getExpirationTime() {
        return this.expirationTime;
    }

    boolean isExpired() {
        return System.currentTimeMillis() >= this.expirationTime;
    }

    @NotNull
    List<SRVRecord> getOrderedRecords() {
        ArrayList<SRVRecord> l = new ArrayList<SRVRecord>(this.totalRecords);
        for (SRVRecordPrioritySet s : this.recordSets) {
            l.addAll(s.getOrderedRecords());
        }
        return l;
    }

    @NotNull
    static SRVRecordSet getRecordSet(@NotNull String name, @NotNull Hashtable<String, String> jndiProperties, long ttlMillis) throws LDAPException {
        ArrayList<String> recordStrings = new ArrayList<String>(10);
        Context context = null;
        try {
            if (Debug.debugEnabled(DebugType.CONNECT)) {
                Debug.debug(Level.INFO, DebugType.CONNECT, "Issuing JNDI query to retrieve DNS SRV record '" + name + "' using properties '" + jndiProperties + "'.");
            }
            context = new InitialDirContext(jndiProperties);
            Attributes recordAttributes = context.getAttributes(name, ATTRIBUTE_IDS);
            context.close();
            Attribute srvAttr = recordAttributes.get(DNS_ATTR_SRV);
            if (srvAttr == null) {
                throw new LDAPException(ResultCode.LOCAL_ERROR, LDAPMessages.ERR_SRV_RECORD_SET_NO_RECORDS.get(name));
            }
            NamingEnumeration<?> values2 = srvAttr.getAll();
            while (values2.hasMore()) {
                Object value = values2.next();
                recordStrings.add(String.valueOf(value));
            }
            values2.close();
        } catch (LDAPException le) {
            Debug.debugException(le);
            throw le;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new LDAPException(ResultCode.LOCAL_ERROR, LDAPMessages.ERR_SRV_RECORD_SET_ERROR_QUERYING_DNS.get(name, StaticUtils.getExceptionMessage(e)), e);
        } finally {
            if (context != null) {
                try {
                    context.close();
                } catch (Exception e) {
                    Debug.debugException(e);
                }
            }
        }
        if (recordStrings.isEmpty()) {
            throw new LDAPException(ResultCode.LOCAL_ERROR, LDAPMessages.ERR_SRV_RECORD_SET_NO_RECORDS.get(name));
        }
        ArrayList<SRVRecord> recordList = new ArrayList<SRVRecord>(recordStrings.size());
        for (String s : recordStrings) {
            SRVRecord r = new SRVRecord(s);
            recordList.add(r);
            if (!Debug.debugEnabled(DebugType.CONNECT)) continue;
            Debug.debug(Level.INFO, DebugType.CONNECT, "Decoded DNS SRV record " + r.toString());
        }
        return new SRVRecordSet(System.currentTimeMillis() + ttlMillis, recordList);
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    private void toString(@NotNull StringBuilder buffer) {
        buffer.append("SRVRecordSet(records={");
        Iterator<SRVRecord> iterator2 = this.allRecords.iterator();
        while (iterator2.hasNext()) {
            buffer.append(iterator2.next().toString());
            if (!iterator2.hasNext()) continue;
            buffer.append(", ");
        }
        buffer.append("})");
    }
}

