/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener;

import com.unboundid.ldap.listener.InMemoryExtendedOperationHandler;
import com.unboundid.ldap.listener.InMemoryListenerConfig;
import com.unboundid.ldap.listener.InMemoryPasswordEncoder;
import com.unboundid.ldap.listener.InMemorySASLBindHandler;
import com.unboundid.ldap.listener.LDAPListenerConfig;
import com.unboundid.ldap.listener.LDAPListenerExceptionHandler;
import com.unboundid.ldap.listener.ListenerMessages;
import com.unboundid.ldap.listener.PLAINBindHandler;
import com.unboundid.ldap.listener.PasswordModifyExtendedOperationHandler;
import com.unboundid.ldap.listener.TransactionExtendedOperationHandler;
import com.unboundid.ldap.listener.WhoAmIExtendedOperationHandler;
import com.unboundid.ldap.listener.interceptor.InMemoryOperationInterceptor;
import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.ldap.sdk.ReadOnlyEntry;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.schema.Schema;
import com.unboundid.util.Mutable;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Handler;

@NotExtensible
@Mutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public class InMemoryDirectoryServerConfig {
    private boolean enforceAttributeSyntaxCompliance;
    private boolean enforceSingleStructuralObjectClass;
    private boolean generateOperationalAttributes;
    private boolean includeRequestProcessingInCodeLog;
    @NotNull
    private DN[] baseDNs;
    @Nullable
    private Handler accessLogHandler;
    @Nullable
    private Handler jsonAccessLogHandler;
    @Nullable
    private Handler ldapDebugLogHandler;
    @Nullable
    private InMemoryPasswordEncoder primaryPasswordEncoder;
    private int maxChangeLogEntries;
    private int maxConnections;
    private int maxMessageSizeBytes;
    private int maxSizeLimit;
    @Nullable
    private LDAPListenerExceptionHandler exceptionHandler;
    @NotNull
    private List<Attribute> customRootDSEAttributes;
    @NotNull
    private final List<InMemoryExtendedOperationHandler> extendedOperationHandlers;
    @NotNull
    private final List<InMemoryListenerConfig> listenerConfigs;
    @NotNull
    private final List<InMemoryOperationInterceptor> operationInterceptors;
    @NotNull
    private final List<InMemoryPasswordEncoder> secondaryPasswordEncoders;
    @NotNull
    private final List<InMemorySASLBindHandler> saslBindHandlers;
    @NotNull
    private final List<String> equalityIndexAttributes;
    @NotNull
    private final Map<DN, byte[]> additionalBindCredentials;
    @Nullable
    private ReadOnlyEntry rootDSEEntry;
    @Nullable
    private Schema schema;
    @NotNull
    private final Set<OperationType> allowedOperationTypes;
    @NotNull
    private final Set<OperationType> authenticationRequiredOperationTypes;
    @NotNull
    private final Set<String> referentialIntegrityAttributes;
    @NotNull
    private final Set<String> passwordAttributes;
    @Nullable
    private String codeLogPath;
    @Nullable
    private String vendorName;
    @Nullable
    private String vendorVersion;

    public InMemoryDirectoryServerConfig(@NotNull String ... baseDNs) throws LDAPException {
        this(InMemoryDirectoryServerConfig.parseDNs(Schema.getDefaultStandardSchema(), baseDNs));
    }

    public InMemoryDirectoryServerConfig(@NotNull DN ... baseDNs) throws LDAPException {
        if (baseDNs == null || baseDNs.length == 0) {
            throw new LDAPException(ResultCode.PARAM_ERROR, ListenerMessages.ERR_MEM_DS_CFG_NO_BASE_DNS.get());
        }
        this.baseDNs = baseDNs;
        this.listenerConfigs = new ArrayList<InMemoryListenerConfig>(1);
        this.listenerConfigs.add(InMemoryListenerConfig.createLDAPConfig("default"));
        this.additionalBindCredentials = new LinkedHashMap<DN, byte[]>(StaticUtils.computeMapCapacity(1));
        this.accessLogHandler = null;
        this.jsonAccessLogHandler = null;
        this.ldapDebugLogHandler = null;
        this.enforceAttributeSyntaxCompliance = true;
        this.enforceSingleStructuralObjectClass = true;
        this.generateOperationalAttributes = true;
        this.maxChangeLogEntries = 0;
        this.maxConnections = 0;
        this.maxMessageSizeBytes = LDAPListenerConfig.DEFAULT_MAX_MESSAGE_SIZE_BYTES;
        this.maxSizeLimit = 0;
        this.exceptionHandler = null;
        this.customRootDSEAttributes = Collections.emptyList();
        this.equalityIndexAttributes = new ArrayList<String>(10);
        this.rootDSEEntry = null;
        this.schema = Schema.getDefaultStandardSchema();
        this.allowedOperationTypes = EnumSet.allOf(OperationType.class);
        this.authenticationRequiredOperationTypes = EnumSet.noneOf(OperationType.class);
        this.referentialIntegrityAttributes = new HashSet<String>(0);
        this.vendorName = "Ping Identity Corporation";
        this.vendorVersion = "UnboundID LDAP SDK for Java 6.0.3";
        this.codeLogPath = null;
        this.includeRequestProcessingInCodeLog = false;
        this.operationInterceptors = new ArrayList<InMemoryOperationInterceptor>(5);
        this.extendedOperationHandlers = new ArrayList<InMemoryExtendedOperationHandler>(3);
        this.extendedOperationHandlers.add(new PasswordModifyExtendedOperationHandler());
        this.extendedOperationHandlers.add(new TransactionExtendedOperationHandler());
        this.extendedOperationHandlers.add(new WhoAmIExtendedOperationHandler());
        this.saslBindHandlers = new ArrayList<InMemorySASLBindHandler>(1);
        this.saslBindHandlers.add(new PLAINBindHandler());
        this.passwordAttributes = new LinkedHashSet<String>(StaticUtils.computeMapCapacity(5));
        this.passwordAttributes.add("userPassword");
        this.primaryPasswordEncoder = null;
        this.secondaryPasswordEncoders = new ArrayList<InMemoryPasswordEncoder>(5);
    }

    public InMemoryDirectoryServerConfig(@NotNull InMemoryDirectoryServerConfig cfg) {
        this.baseDNs = new DN[cfg.baseDNs.length];
        System.arraycopy(cfg.baseDNs, 0, this.baseDNs, 0, this.baseDNs.length);
        this.listenerConfigs = new ArrayList<InMemoryListenerConfig>(cfg.listenerConfigs);
        this.operationInterceptors = new ArrayList<InMemoryOperationInterceptor>(cfg.operationInterceptors);
        this.extendedOperationHandlers = new ArrayList<InMemoryExtendedOperationHandler>(cfg.extendedOperationHandlers);
        this.saslBindHandlers = new ArrayList<InMemorySASLBindHandler>(cfg.saslBindHandlers);
        this.additionalBindCredentials = new LinkedHashMap<DN, byte[]>(cfg.additionalBindCredentials);
        this.referentialIntegrityAttributes = new HashSet<String>(cfg.referentialIntegrityAttributes);
        this.allowedOperationTypes = EnumSet.noneOf(OperationType.class);
        this.allowedOperationTypes.addAll(cfg.allowedOperationTypes);
        this.authenticationRequiredOperationTypes = EnumSet.noneOf(OperationType.class);
        this.authenticationRequiredOperationTypes.addAll(cfg.authenticationRequiredOperationTypes);
        this.equalityIndexAttributes = new ArrayList<String>(cfg.equalityIndexAttributes);
        this.enforceAttributeSyntaxCompliance = cfg.enforceAttributeSyntaxCompliance;
        this.enforceSingleStructuralObjectClass = cfg.enforceSingleStructuralObjectClass;
        this.generateOperationalAttributes = cfg.generateOperationalAttributes;
        this.accessLogHandler = cfg.accessLogHandler;
        this.jsonAccessLogHandler = cfg.jsonAccessLogHandler;
        this.ldapDebugLogHandler = cfg.ldapDebugLogHandler;
        this.maxChangeLogEntries = cfg.maxChangeLogEntries;
        this.maxConnections = cfg.maxConnections;
        this.maxMessageSizeBytes = cfg.maxMessageSizeBytes;
        this.maxSizeLimit = cfg.maxSizeLimit;
        this.exceptionHandler = cfg.exceptionHandler;
        this.customRootDSEAttributes = cfg.customRootDSEAttributes;
        this.rootDSEEntry = cfg.rootDSEEntry;
        this.schema = cfg.schema;
        this.vendorName = cfg.vendorName;
        this.vendorVersion = cfg.vendorVersion;
        this.codeLogPath = cfg.codeLogPath;
        this.includeRequestProcessingInCodeLog = cfg.includeRequestProcessingInCodeLog;
        this.primaryPasswordEncoder = cfg.primaryPasswordEncoder;
        this.passwordAttributes = new LinkedHashSet<String>(cfg.passwordAttributes);
        this.secondaryPasswordEncoders = new ArrayList<InMemoryPasswordEncoder>(cfg.secondaryPasswordEncoders);
    }

    @NotNull
    public DN[] getBaseDNs() {
        return this.baseDNs;
    }

    public void setBaseDNs(@NotNull String ... baseDNs) throws LDAPException {
        this.setBaseDNs(InMemoryDirectoryServerConfig.parseDNs(this.schema, baseDNs));
    }

    public void setBaseDNs(@NotNull DN ... baseDNs) throws LDAPException {
        if (baseDNs == null || baseDNs.length == 0) {
            throw new LDAPException(ResultCode.PARAM_ERROR, ListenerMessages.ERR_MEM_DS_CFG_NO_BASE_DNS.get());
        }
        this.baseDNs = baseDNs;
    }

    @NotNull
    public List<InMemoryListenerConfig> getListenerConfigs() {
        return this.listenerConfigs;
    }

    public void setListenerConfigs(@NotNull InMemoryListenerConfig ... listenerConfigs) throws LDAPException {
        this.setListenerConfigs(StaticUtils.toList(listenerConfigs));
    }

    public void setListenerConfigs(@NotNull Collection<InMemoryListenerConfig> listenerConfigs) throws LDAPException {
        if (listenerConfigs == null || listenerConfigs.isEmpty()) {
            throw new LDAPException(ResultCode.PARAM_ERROR, ListenerMessages.ERR_MEM_DS_CFG_NO_LISTENERS.get());
        }
        HashSet<String> listenerNames = new HashSet<String>(StaticUtils.computeMapCapacity(listenerConfigs.size()));
        for (InMemoryListenerConfig c : listenerConfigs) {
            String name = StaticUtils.toLowerCase(c.getListenerName());
            if (listenerNames.contains(name)) {
                throw new LDAPException(ResultCode.PARAM_ERROR, ListenerMessages.ERR_MEM_DS_CFG_CONFLICTING_LISTENER_NAMES.get(name));
            }
            listenerNames.add(name);
        }
        this.listenerConfigs.clear();
        this.listenerConfigs.addAll(listenerConfigs);
    }

    @NotNull
    public Set<OperationType> getAllowedOperationTypes() {
        return this.allowedOperationTypes;
    }

    public void setAllowedOperationTypes(@Nullable OperationType ... operationTypes) {
        this.allowedOperationTypes.clear();
        if (operationTypes != null) {
            this.allowedOperationTypes.addAll(Arrays.asList(operationTypes));
        }
    }

    public void setAllowedOperationTypes(@Nullable Collection<OperationType> operationTypes) {
        this.allowedOperationTypes.clear();
        if (operationTypes != null) {
            this.allowedOperationTypes.addAll(operationTypes);
        }
    }

    @NotNull
    public Set<OperationType> getAuthenticationRequiredOperationTypes() {
        return this.authenticationRequiredOperationTypes;
    }

    public void setAuthenticationRequiredOperationTypes(@Nullable OperationType ... operationTypes) {
        this.authenticationRequiredOperationTypes.clear();
        if (operationTypes != null) {
            this.authenticationRequiredOperationTypes.addAll(Arrays.asList(operationTypes));
        }
    }

    public void setAuthenticationRequiredOperationTypes(@Nullable Collection<OperationType> operationTypes) {
        this.authenticationRequiredOperationTypes.clear();
        if (operationTypes != null) {
            this.authenticationRequiredOperationTypes.addAll(operationTypes);
        }
    }

    @NotNull
    public Map<DN, byte[]> getAdditionalBindCredentials() {
        return this.additionalBindCredentials;
    }

    public void addAdditionalBindCredentials(@NotNull String dn, @NotNull String password) throws LDAPException {
        this.addAdditionalBindCredentials(dn, StaticUtils.getBytes(password));
    }

    public void addAdditionalBindCredentials(@NotNull String dn, @NotNull byte[] password) throws LDAPException {
        if (dn == null) {
            throw new LDAPException(ResultCode.PARAM_ERROR, ListenerMessages.ERR_MEM_DS_CFG_NULL_ADDITIONAL_BIND_DN.get());
        }
        DN parsedDN = new DN(dn, this.schema);
        if (parsedDN.isNullDN()) {
            throw new LDAPException(ResultCode.PARAM_ERROR, ListenerMessages.ERR_MEM_DS_CFG_NULL_ADDITIONAL_BIND_DN.get());
        }
        if (password == null || password.length == 0) {
            throw new LDAPException(ResultCode.PARAM_ERROR, ListenerMessages.ERR_MEM_DS_CFG_NULL_ADDITIONAL_BIND_PW.get());
        }
        this.additionalBindCredentials.put(parsedDN, password);
    }

    @Nullable
    public LDAPListenerExceptionHandler getListenerExceptionHandler() {
        return this.exceptionHandler;
    }

    public void setListenerExceptionHandler(@Nullable LDAPListenerExceptionHandler exceptionHandler) {
        this.exceptionHandler = exceptionHandler;
    }

    @Nullable
    public Schema getSchema() {
        return this.schema;
    }

    public void setSchema(@Nullable Schema schema) {
        this.schema = schema;
    }

    public boolean enforceAttributeSyntaxCompliance() {
        return this.enforceAttributeSyntaxCompliance;
    }

    public void setEnforceAttributeSyntaxCompliance(boolean enforceAttributeSyntaxCompliance) {
        this.enforceAttributeSyntaxCompliance = enforceAttributeSyntaxCompliance;
    }

    public boolean enforceSingleStructuralObjectClass() {
        return this.enforceSingleStructuralObjectClass;
    }

    public void setEnforceSingleStructuralObjectClass(boolean enforceSingleStructuralObjectClass) {
        this.enforceSingleStructuralObjectClass = enforceSingleStructuralObjectClass;
    }

    @Nullable
    public Handler getAccessLogHandler() {
        return this.accessLogHandler;
    }

    public void setAccessLogHandler(@Nullable Handler accessLogHandler) {
        this.accessLogHandler = accessLogHandler;
    }

    @Nullable
    public Handler getJSONAccessLogHandler() {
        return this.jsonAccessLogHandler;
    }

    public void setJSONAccessLogHandler(@Nullable Handler jsonAccessLogHandler) {
        this.jsonAccessLogHandler = jsonAccessLogHandler;
    }

    @Nullable
    public Handler getLDAPDebugLogHandler() {
        return this.ldapDebugLogHandler;
    }

    public void setLDAPDebugLogHandler(@Nullable Handler ldapDebugLogHandler) {
        this.ldapDebugLogHandler = ldapDebugLogHandler;
    }

    @Nullable
    public String getCodeLogPath() {
        return this.codeLogPath;
    }

    public boolean includeRequestProcessingInCodeLog() {
        return this.includeRequestProcessingInCodeLog;
    }

    public void setCodeLogDetails(@Nullable String codeLogPath, boolean includeProcessing) {
        this.codeLogPath = codeLogPath;
        this.includeRequestProcessingInCodeLog = includeProcessing;
    }

    @NotNull
    public List<InMemoryOperationInterceptor> getOperationInterceptors() {
        return this.operationInterceptors;
    }

    public void addInMemoryOperationInterceptor(@NotNull InMemoryOperationInterceptor interceptor) {
        this.operationInterceptors.add(interceptor);
    }

    @NotNull
    public List<InMemoryExtendedOperationHandler> getExtendedOperationHandlers() {
        return this.extendedOperationHandlers;
    }

    public void addExtendedOperationHandler(@NotNull InMemoryExtendedOperationHandler handler) {
        this.extendedOperationHandlers.add(handler);
    }

    @NotNull
    public List<InMemorySASLBindHandler> getSASLBindHandlers() {
        return this.saslBindHandlers;
    }

    public void addSASLBindHandler(@NotNull InMemorySASLBindHandler handler) {
        this.saslBindHandlers.add(handler);
    }

    public boolean generateOperationalAttributes() {
        return this.generateOperationalAttributes;
    }

    public void setGenerateOperationalAttributes(boolean generateOperationalAttributes) {
        this.generateOperationalAttributes = generateOperationalAttributes;
    }

    public int getMaxChangeLogEntries() {
        return this.maxChangeLogEntries;
    }

    public void setMaxChangeLogEntries(int maxChangeLogEntries) {
        this.maxChangeLogEntries = maxChangeLogEntries < 0 ? 0 : maxChangeLogEntries;
    }

    public int getMaxConnections() {
        return this.maxConnections;
    }

    public void setMaxConnections(int maxConnections) {
        this.maxConnections = maxConnections > 0 ? maxConnections : 0;
    }

    public int getMaxMessageSizeBytes() {
        return this.maxMessageSizeBytes;
    }

    public void setMaxMessageSizeBytes(int maxMessageSizeBytes) {
        this.maxMessageSizeBytes = maxMessageSizeBytes > 0 ? maxMessageSizeBytes : Integer.MAX_VALUE;
    }

    public int getMaxSizeLimit() {
        return this.maxSizeLimit;
    }

    public void setMaxSizeLimit(int maxSizeLimit) {
        this.maxSizeLimit = maxSizeLimit > 0 ? maxSizeLimit : 0;
    }

    @NotNull
    public List<String> getEqualityIndexAttributes() {
        return this.equalityIndexAttributes;
    }

    public void setEqualityIndexAttributes(@Nullable String ... equalityIndexAttributes) {
        this.setEqualityIndexAttributes(StaticUtils.toList(equalityIndexAttributes));
    }

    public void setEqualityIndexAttributes(@Nullable Collection<String> equalityIndexAttributes) {
        this.equalityIndexAttributes.clear();
        if (equalityIndexAttributes != null) {
            this.equalityIndexAttributes.addAll(equalityIndexAttributes);
        }
    }

    @NotNull
    public Set<String> getReferentialIntegrityAttributes() {
        return this.referentialIntegrityAttributes;
    }

    public void setReferentialIntegrityAttributes(@Nullable String ... referentialIntegrityAttributes) {
        this.setReferentialIntegrityAttributes(StaticUtils.toList(referentialIntegrityAttributes));
    }

    public void setReferentialIntegrityAttributes(@Nullable Collection<String> referentialIntegrityAttributes) {
        this.referentialIntegrityAttributes.clear();
        if (referentialIntegrityAttributes != null) {
            this.referentialIntegrityAttributes.addAll(referentialIntegrityAttributes);
        }
    }

    @Nullable
    public String getVendorName() {
        return this.vendorName;
    }

    public void setVendorName(@Nullable String vendorName) {
        this.vendorName = vendorName;
    }

    @Nullable
    public String getVendorVersion() {
        return this.vendorVersion;
    }

    public void setVendorVersion(@Nullable String vendorVersion) {
        this.vendorVersion = vendorVersion;
    }

    @Nullable
    public ReadOnlyEntry getRootDSEEntry() {
        return this.rootDSEEntry;
    }

    public void setRootDSEEntry(@Nullable Entry rootDSEEntry) {
        if (rootDSEEntry == null) {
            this.rootDSEEntry = null;
            return;
        }
        Entry e = rootDSEEntry.duplicate();
        e.setDN("");
        this.rootDSEEntry = new ReadOnlyEntry(e);
    }

    @NotNull
    public List<Attribute> getCustomRootDSEAttributes() {
        return this.customRootDSEAttributes;
    }

    public void setCustomRootDSEAttributes(@Nullable List<Attribute> customRootDSEAttributes) {
        this.customRootDSEAttributes = customRootDSEAttributes == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<Attribute>(customRootDSEAttributes));
    }

    @NotNull
    public Set<String> getPasswordAttributes() {
        return Collections.unmodifiableSet(this.passwordAttributes);
    }

    public void setPasswordAttributes(@Nullable String ... passwordAttributes) {
        this.setPasswordAttributes(StaticUtils.toList(passwordAttributes));
    }

    public void setPasswordAttributes(@Nullable Collection<String> passwordAttributes) {
        this.passwordAttributes.clear();
        if (passwordAttributes != null) {
            this.passwordAttributes.addAll(passwordAttributes);
        }
    }

    @Nullable
    public InMemoryPasswordEncoder getPrimaryPasswordEncoder() {
        return this.primaryPasswordEncoder;
    }

    @NotNull
    public List<InMemoryPasswordEncoder> getSecondaryPasswordEncoders() {
        return Collections.unmodifiableList(this.secondaryPasswordEncoders);
    }

    public void setPasswordEncoders(@Nullable InMemoryPasswordEncoder primaryEncoder, @Nullable InMemoryPasswordEncoder ... secondaryEncoders) throws LDAPException {
        this.setPasswordEncoders(primaryEncoder, StaticUtils.toList(secondaryEncoders));
    }

    public void setPasswordEncoders(@Nullable InMemoryPasswordEncoder primaryEncoder, @Nullable Collection<InMemoryPasswordEncoder> secondaryEncoders) throws LDAPException {
        LinkedHashMap<String, InMemoryPasswordEncoder> newEncoderMap = new LinkedHashMap<String, InMemoryPasswordEncoder>(StaticUtils.computeMapCapacity(10));
        if (primaryEncoder != null) {
            newEncoderMap.put(primaryEncoder.getPrefix(), primaryEncoder);
        }
        if (secondaryEncoders != null) {
            for (InMemoryPasswordEncoder encoder : secondaryEncoders) {
                if (newEncoderMap.containsKey(encoder.getPrefix())) {
                    throw new LDAPException(ResultCode.PARAM_ERROR, ListenerMessages.ERR_MEM_DS_CFG_PW_ENCODER_CONFLICT.get(encoder.getPrefix()));
                }
                newEncoderMap.put(encoder.getPrefix(), encoder);
            }
        }
        this.primaryPasswordEncoder = primaryEncoder;
        if (primaryEncoder != null) {
            newEncoderMap.remove(primaryEncoder.getPrefix());
        }
        this.secondaryPasswordEncoders.clear();
        this.secondaryPasswordEncoders.addAll(newEncoderMap.values());
    }

    @Nullable
    private static DN[] parseDNs(@Nullable Schema schema, @Nullable String ... dnStrings) throws LDAPException {
        if (dnStrings == null) {
            return null;
        }
        DN[] dns = new DN[dnStrings.length];
        for (int i = 0; i < dns.length; ++i) {
            dns[i] = new DN(dnStrings[i], schema);
        }
        return dns;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        Iterator<Object> handlerIterator;
        Iterator<String> attrIterator;
        buffer.append("InMemoryDirectoryServerConfig(baseDNs={");
        for (int i = 0; i < this.baseDNs.length; ++i) {
            if (i > 0) {
                buffer.append(", ");
            }
            buffer.append('\'');
            this.baseDNs[i].toString(buffer);
            buffer.append('\'');
        }
        buffer.append('}');
        buffer.append(", listenerConfigs={");
        Iterator<InMemoryListenerConfig> listenerCfgIterator = this.listenerConfigs.iterator();
        while (listenerCfgIterator.hasNext()) {
            listenerCfgIterator.next().toString(buffer);
            if (!listenerCfgIterator.hasNext()) continue;
            buffer.append(", ");
        }
        buffer.append('}');
        buffer.append(", schemaProvided=");
        buffer.append(this.schema != null);
        buffer.append(", enforceAttributeSyntaxCompliance=");
        buffer.append(this.enforceAttributeSyntaxCompliance);
        buffer.append(", enforceSingleStructuralObjectClass=");
        buffer.append(this.enforceSingleStructuralObjectClass);
        if (!this.additionalBindCredentials.isEmpty()) {
            buffer.append(", additionalBindDNs={");
            Iterator<DN> bindDNIterator = this.additionalBindCredentials.keySet().iterator();
            while (bindDNIterator.hasNext()) {
                buffer.append('\'');
                bindDNIterator.next().toString(buffer);
                buffer.append('\'');
                if (!bindDNIterator.hasNext()) continue;
                buffer.append(", ");
            }
            buffer.append('}');
        }
        if (!this.equalityIndexAttributes.isEmpty()) {
            buffer.append(", equalityIndexAttributes={");
            attrIterator = this.equalityIndexAttributes.iterator();
            while (attrIterator.hasNext()) {
                buffer.append('\'');
                buffer.append(attrIterator.next());
                buffer.append('\'');
                if (!attrIterator.hasNext()) continue;
                buffer.append(", ");
            }
            buffer.append('}');
        }
        if (!this.referentialIntegrityAttributes.isEmpty()) {
            buffer.append(", referentialIntegrityAttributes={");
            attrIterator = this.referentialIntegrityAttributes.iterator();
            while (attrIterator.hasNext()) {
                buffer.append('\'');
                buffer.append(attrIterator.next());
                buffer.append('\'');
                if (!attrIterator.hasNext()) continue;
                buffer.append(", ");
            }
            buffer.append('}');
        }
        buffer.append(", generateOperationalAttributes=");
        buffer.append(this.generateOperationalAttributes);
        if (this.maxChangeLogEntries > 0) {
            buffer.append(", maxChangelogEntries=");
            buffer.append(this.maxChangeLogEntries);
        }
        buffer.append(", maxConnections=");
        buffer.append(this.maxConnections);
        buffer.append(", maxMessageSizeBytes=");
        buffer.append(this.maxMessageSizeBytes);
        buffer.append(", maxSizeLimit=");
        buffer.append(this.maxSizeLimit);
        if (!this.extendedOperationHandlers.isEmpty()) {
            buffer.append(", extendedOperationHandlers={");
            handlerIterator = this.extendedOperationHandlers.iterator();
            while (handlerIterator.hasNext()) {
                buffer.append(((InMemoryExtendedOperationHandler)handlerIterator.next()).toString());
                if (!handlerIterator.hasNext()) continue;
                buffer.append(", ");
            }
            buffer.append('}');
        }
        if (!this.saslBindHandlers.isEmpty()) {
            buffer.append(", saslBindHandlers={");
            handlerIterator = this.saslBindHandlers.iterator();
            while (handlerIterator.hasNext()) {
                buffer.append(((InMemorySASLBindHandler)handlerIterator.next()).toString());
                if (!handlerIterator.hasNext()) continue;
                buffer.append(", ");
            }
            buffer.append('}');
        }
        buffer.append(", passwordAttributes={");
        Iterator<String> pwAttrIterator = this.passwordAttributes.iterator();
        while (pwAttrIterator.hasNext()) {
            buffer.append('\'');
            buffer.append(pwAttrIterator.next());
            buffer.append('\'');
            if (!pwAttrIterator.hasNext()) continue;
            buffer.append(", ");
        }
        buffer.append('}');
        if (this.primaryPasswordEncoder == null) {
            buffer.append(", primaryPasswordEncoder=null");
        } else {
            buffer.append(", primaryPasswordEncoderPrefix='");
            buffer.append(this.primaryPasswordEncoder.getPrefix());
            buffer.append('\'');
        }
        buffer.append(", secondaryPasswordEncoderPrefixes={");
        Iterator<InMemoryPasswordEncoder> encoderIterator = this.secondaryPasswordEncoders.iterator();
        while (encoderIterator.hasNext()) {
            buffer.append('\'');
            buffer.append(encoderIterator.next().getPrefix());
            buffer.append('\'');
            if (!encoderIterator.hasNext()) continue;
            buffer.append(", ");
        }
        buffer.append('}');
        if (this.accessLogHandler != null) {
            buffer.append(", accessLogHandlerClass='");
            buffer.append(this.accessLogHandler.getClass().getName());
            buffer.append('\'');
        }
        if (this.jsonAccessLogHandler != null) {
            buffer.append(", jsonAccessLogHandlerClass='");
            buffer.append(this.jsonAccessLogHandler.getClass().getName());
            buffer.append('\'');
        }
        if (this.ldapDebugLogHandler != null) {
            buffer.append(", ldapDebugLogHandlerClass='");
            buffer.append(this.ldapDebugLogHandler.getClass().getName());
            buffer.append('\'');
        }
        if (this.codeLogPath != null) {
            buffer.append(", codeLogPath='");
            buffer.append(this.codeLogPath);
            buffer.append("', includeRequestProcessingInCodeLog=");
            buffer.append(this.includeRequestProcessingInCodeLog);
        }
        if (this.exceptionHandler != null) {
            buffer.append(", listenerExceptionHandlerClass='");
            buffer.append(this.exceptionHandler.getClass().getName());
            buffer.append('\'');
        }
        if (this.vendorName != null) {
            buffer.append(", vendorName='");
            buffer.append(this.vendorName);
            buffer.append('\'');
        }
        if (this.vendorVersion != null) {
            buffer.append(", vendorVersion='");
            buffer.append(this.vendorVersion);
            buffer.append('\'');
        }
        buffer.append(')');
    }
}

