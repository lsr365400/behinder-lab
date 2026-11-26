/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.listener;

import com.unboundid.ldap.listener.InMemoryDirectoryServerConfig;
import com.unboundid.ldap.listener.InMemoryExtendedOperationHandler;
import com.unboundid.ldap.listener.InMemoryListenerConfig;
import com.unboundid.ldap.listener.InMemorySASLBindHandler;
import com.unboundid.ldap.listener.LDAPListenerExceptionHandler;
import com.unboundid.ldap.sdk.DN;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.OperationType;
import com.unboundid.ldap.sdk.schema.Schema;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Handler;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.NOT_THREADSAFE)
public final class ReadOnlyInMemoryDirectoryServerConfig
extends InMemoryDirectoryServerConfig {
    public ReadOnlyInMemoryDirectoryServerConfig(@NotNull InMemoryDirectoryServerConfig config) {
        super(config);
    }

    @Override
    @NotNull
    public DN[] getBaseDNs() {
        DN[] origBaseDNs = super.getBaseDNs();
        DN[] baseDNsCopy = new DN[origBaseDNs.length];
        System.arraycopy(origBaseDNs, 0, baseDNsCopy, 0, baseDNsCopy.length);
        return baseDNsCopy;
    }

    @Override
    public void setBaseDNs(@NotNull String ... baseDNs) throws LDAPException, UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setBaseDNs(@NotNull DN ... baseDNs) throws LDAPException, UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    public List<InMemoryListenerConfig> getListenerConfigs() {
        return Collections.unmodifiableList(super.getListenerConfigs());
    }

    @Override
    public void setListenerConfigs(@NotNull InMemoryListenerConfig ... listenerConfigs) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setListenerConfigs(@NotNull Collection<InMemoryListenerConfig> listenerConfigs) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    public Set<OperationType> getAllowedOperationTypes() {
        return Collections.unmodifiableSet(super.getAllowedOperationTypes());
    }

    @Override
    public void setAllowedOperationTypes(@Nullable OperationType ... operationTypes) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAllowedOperationTypes(@Nullable Collection<OperationType> operationTypes) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    public Set<OperationType> getAuthenticationRequiredOperationTypes() {
        return Collections.unmodifiableSet(super.getAuthenticationRequiredOperationTypes());
    }

    @Override
    public void setAuthenticationRequiredOperationTypes(@Nullable OperationType ... operationTypes) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAuthenticationRequiredOperationTypes(@Nullable Collection<OperationType> operationTypes) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    public Map<DN, byte[]> getAdditionalBindCredentials() {
        return Collections.unmodifiableMap(super.getAdditionalBindCredentials());
    }

    @Override
    public void addAdditionalBindCredentials(@NotNull String dn, @NotNull String password) throws LDAPException, UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addAdditionalBindCredentials(@NotNull String dn, @NotNull byte[] password) throws LDAPException, UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setListenerExceptionHandler(@NotNull LDAPListenerExceptionHandler exceptionHandler) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSchema(@Nullable Schema schema) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setEnforceAttributeSyntaxCompliance(boolean enforceAttributeSyntaxCompliance) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setEnforceSingleStructuralObjectClass(boolean enforceSingleStructuralObjectClass) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAccessLogHandler(@Nullable Handler accessLogHandler) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setLDAPDebugLogHandler(@Nullable Handler ldapDebugLogHandler) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    public List<InMemoryExtendedOperationHandler> getExtendedOperationHandlers() {
        return Collections.unmodifiableList(super.getExtendedOperationHandlers());
    }

    @Override
    public void addExtendedOperationHandler(@NotNull InMemoryExtendedOperationHandler handler) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    public List<InMemorySASLBindHandler> getSASLBindHandlers() {
        return Collections.unmodifiableList(super.getSASLBindHandlers());
    }

    @Override
    public void addSASLBindHandler(@NotNull InMemorySASLBindHandler handler) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setGenerateOperationalAttributes(boolean generateOperationalAttributes) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setMaxChangeLogEntries(int maxChangeLogEntries) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    public List<String> getEqualityIndexAttributes() {
        return Collections.unmodifiableList(super.getEqualityIndexAttributes());
    }

    @Override
    public void setEqualityIndexAttributes(@Nullable String ... equalityIndexAttributes) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setEqualityIndexAttributes(@Nullable Collection<String> equalityIndexAttributes) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    @NotNull
    public Set<String> getReferentialIntegrityAttributes() {
        return Collections.unmodifiableSet(super.getReferentialIntegrityAttributes());
    }

    @Override
    public void setReferentialIntegrityAttributes(@Nullable String ... referentialIntegrityAttributes) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setReferentialIntegrityAttributes(@Nullable Collection<String> referentialIntegrityAttributes) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setVendorName(@Nullable String vendorName) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setVendorVersion(@Nullable String vendorVersion) throws UnsupportedOperationException {
        throw new UnsupportedOperationException();
    }
}

