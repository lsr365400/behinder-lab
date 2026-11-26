/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.ssl;

import com.unboundid.asn1.ASN1OctetString;
import com.unboundid.util.CryptoHelper;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ObjectPair;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.ssl.SSLMessages;
import com.unboundid.util.ssl.cert.AuthorityKeyIdentifierExtension;
import com.unboundid.util.ssl.cert.SubjectKeyIdentifierExtension;
import com.unboundid.util.ssl.cert.X509Certificate;
import com.unboundid.util.ssl.cert.X509CertificateExtension;
import java.io.File;
import java.io.FileInputStream;
import java.io.Serializable;
import java.security.KeyStore;
import java.security.cert.CertificateException;
import java.security.cert.CertificateExpiredException;
import java.security.cert.CertificateNotYetValidException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import javax.net.ssl.X509TrustManager;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class JVMDefaultTrustManager
implements X509TrustManager,
Serializable {
    @NotNull
    private static final AtomicReference<JVMDefaultTrustManager> INSTANCE = new AtomicReference();
    @NotNull
    private static final String PROPERTY_JAVA_HOME = "java.home";
    @NotNull
    static final String[] FILE_EXTENSIONS = new String[]{".jks", ".p12", ".pkcs12", ".pfx"};
    @NotNull
    private static final java.security.cert.X509Certificate[] NO_CERTIFICATES = new java.security.cert.X509Certificate[0];
    private static final long serialVersionUID = -8587938729712485943L;
    @Nullable
    private final CertificateException certificateException;
    @Nullable
    private final File caCertsFile;
    @Nullable
    private final KeyStore keystore;
    @NotNull
    private final Map<ASN1OctetString, java.security.cert.X509Certificate> trustedCertsBySignature;
    @NotNull
    private final Map<ASN1OctetString, X509Certificate> trustedCertsByKeyID;

    JVMDefaultTrustManager(@NotNull String javaHomePropertyName) {
        ObjectPair<KeyStore, File> keystorePair;
        String javaHomePath = StaticUtils.getSystemProperty(javaHomePropertyName);
        if (javaHomePath == null) {
            this.certificateException = new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_NO_JAVA_HOME.get(javaHomePropertyName));
            this.caCertsFile = null;
            this.keystore = null;
            this.trustedCertsBySignature = Collections.emptyMap();
            this.trustedCertsByKeyID = Collections.emptyMap();
            return;
        }
        File javaHomeDirectory = new File(javaHomePath);
        if (!javaHomeDirectory.exists() || !javaHomeDirectory.isDirectory()) {
            this.certificateException = new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_INVALID_JAVA_HOME.get(javaHomePropertyName, javaHomePath));
            this.caCertsFile = null;
            this.keystore = null;
            this.trustedCertsBySignature = Collections.emptyMap();
            this.trustedCertsByKeyID = Collections.emptyMap();
            return;
        }
        try {
            keystorePair = JVMDefaultTrustManager.getJVMDefaultKeyStore(javaHomeDirectory);
        } catch (CertificateException ce) {
            Debug.debugException(ce);
            this.certificateException = ce;
            this.caCertsFile = null;
            this.keystore = null;
            this.trustedCertsBySignature = Collections.emptyMap();
            this.trustedCertsByKeyID = Collections.emptyMap();
            return;
        }
        this.keystore = keystorePair.getFirst();
        this.caCertsFile = keystorePair.getSecond();
        LinkedHashMap<ASN1OctetString, java.security.cert.X509Certificate> certsBySignature = new LinkedHashMap<ASN1OctetString, java.security.cert.X509Certificate>(StaticUtils.computeMapCapacity(50));
        LinkedHashMap<ASN1OctetString, X509Certificate> certsByKeyID = new LinkedHashMap<ASN1OctetString, X509Certificate>(StaticUtils.computeMapCapacity(50));
        try {
            Enumeration<String> aliasEnumeration = this.keystore.aliases();
            while (aliasEnumeration.hasMoreElements()) {
                String alias = aliasEnumeration.nextElement();
                try {
                    java.security.cert.X509Certificate certificate = (java.security.cert.X509Certificate)this.keystore.getCertificate(alias);
                    if (certificate == null) continue;
                    certsBySignature.put(new ASN1OctetString(certificate.getSignature()), certificate);
                    try {
                        X509Certificate c = new X509Certificate(certificate.getEncoded());
                        for (X509CertificateExtension e : c.getExtensions()) {
                            if (!(e instanceof SubjectKeyIdentifierExtension)) continue;
                            SubjectKeyIdentifierExtension skie = (SubjectKeyIdentifierExtension)e;
                            certsByKeyID.put(new ASN1OctetString(skie.getKeyIdentifier().getValue()), c);
                        }
                    } catch (Exception e) {
                        Debug.debugException(e);
                    }
                } catch (Exception e) {
                    Debug.debugException(e);
                }
            }
        } catch (Exception e) {
            Debug.debugException(e);
            this.certificateException = new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_ERROR_ITERATING_THROUGH_CACERTS.get(this.caCertsFile.getAbsolutePath(), StaticUtils.getExceptionMessage(e)), e);
            this.trustedCertsBySignature = Collections.emptyMap();
            this.trustedCertsByKeyID = Collections.emptyMap();
            return;
        }
        this.trustedCertsBySignature = Collections.unmodifiableMap(certsBySignature);
        this.trustedCertsByKeyID = Collections.unmodifiableMap(certsByKeyID);
        this.certificateException = null;
    }

    @NotNull
    public static JVMDefaultTrustManager getInstance() {
        JVMDefaultTrustManager existingInstance = INSTANCE.get();
        if (existingInstance != null) {
            return existingInstance;
        }
        JVMDefaultTrustManager newInstance = new JVMDefaultTrustManager(PROPERTY_JAVA_HOME);
        if (INSTANCE.compareAndSet(null, newInstance)) {
            return newInstance;
        }
        return INSTANCE.get();
    }

    @NotNull
    KeyStore getKeyStore() throws CertificateException {
        if (this.certificateException != null) {
            throw this.certificateException;
        }
        return this.keystore;
    }

    @NotNull
    public File getCACertsFile() throws CertificateException {
        if (this.certificateException != null) {
            throw this.certificateException;
        }
        return this.caCertsFile;
    }

    @NotNull
    public Collection<java.security.cert.X509Certificate> getTrustedIssuerCertificates() throws CertificateException {
        if (this.certificateException != null) {
            throw this.certificateException;
        }
        return this.trustedCertsBySignature.values();
    }

    @Override
    public void checkClientTrusted(@NotNull java.security.cert.X509Certificate[] chain, @NotNull String authType) throws CertificateException {
        this.checkTrusted(chain);
    }

    @Override
    public void checkServerTrusted(@NotNull java.security.cert.X509Certificate[] chain, @NotNull String authType) throws CertificateException {
        this.checkTrusted(chain);
    }

    @Override
    @NotNull
    public java.security.cert.X509Certificate[] getAcceptedIssuers() {
        if (this.certificateException != null) {
            return NO_CERTIFICATES;
        }
        java.security.cert.X509Certificate[] acceptedIssuers = new java.security.cert.X509Certificate[this.trustedCertsBySignature.size()];
        return this.trustedCertsBySignature.values().toArray(acceptedIssuers);
    }

    @NotNull
    private static ObjectPair<KeyStore, File> getJVMDefaultKeyStore(@NotNull File javaHomeDirectory) throws CertificateException {
        File libSecurityCACerts = StaticUtils.constructPath(javaHomeDirectory, "lib", "security", "cacerts");
        File jreLibSecurityCACerts = StaticUtils.constructPath(javaHomeDirectory, "jre", "lib", "security", "cacerts");
        ArrayList<File> tryFirstFiles = new ArrayList<File>(2 * FILE_EXTENSIONS.length + 2);
        tryFirstFiles.add(libSecurityCACerts);
        tryFirstFiles.add(jreLibSecurityCACerts);
        for (String extension : FILE_EXTENSIONS) {
            tryFirstFiles.add(new File(libSecurityCACerts.getAbsolutePath() + extension));
            tryFirstFiles.add(new File(jreLibSecurityCACerts.getAbsolutePath() + extension));
        }
        for (File f : tryFirstFiles) {
            KeyStore keyStore = JVMDefaultTrustManager.loadKeyStore(f);
            if (keyStore == null) continue;
            return new ObjectPair<KeyStore, File>(keyStore, f);
        }
        LinkedHashMap<File, CertificateException> exceptions = new LinkedHashMap<File, CertificateException>(StaticUtils.computeMapCapacity(1));
        ObjectPair<KeyStore, File> keystorePair = JVMDefaultTrustManager.searchForKeyStore(javaHomeDirectory, exceptions);
        if (keystorePair != null) {
            return keystorePair;
        }
        if (exceptions.isEmpty()) {
            throw new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_CACERTS_NOT_FOUND_NO_EXCEPTION.get());
        }
        StringBuilder buffer = new StringBuilder();
        buffer.append(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_CACERTS_NOT_FOUND_WITH_EXCEPTION.get());
        for (Map.Entry<File, CertificateException> e : exceptions.entrySet()) {
            if (buffer.charAt(buffer.length() - 1) != '.') {
                buffer.append('.');
            }
            buffer.append("  ");
            buffer.append(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_LOAD_ERROR.get(e.getKey().getAbsolutePath(), StaticUtils.getExceptionMessage(e.getValue())));
        }
        throw new CertificateException(buffer.toString());
    }

    @Nullable
    private static ObjectPair<KeyStore, File> searchForKeyStore(@NotNull File directory, @NotNull Map<File, CertificateException> exceptions) {
        block4: for (File f : directory.listFiles()) {
            if (f.isDirectory()) {
                ObjectPair<KeyStore, File> p = JVMDefaultTrustManager.searchForKeyStore(f, exceptions);
                if (p == null) continue;
                return p;
            }
            String lowerName = StaticUtils.toLowerCase(f.getName());
            if (lowerName.equals("cacerts")) {
                try {
                    KeyStore keystore = JVMDefaultTrustManager.loadKeyStore(f);
                    return new ObjectPair<KeyStore, File>(keystore, f);
                } catch (CertificateException ce) {
                    Debug.debugException(ce);
                    exceptions.put(f, ce);
                    continue;
                }
            }
            for (String extension : FILE_EXTENSIONS) {
                if (!lowerName.equals("cacerts" + extension)) continue;
                try {
                    KeyStore keystore = JVMDefaultTrustManager.loadKeyStore(f);
                    return new ObjectPair<KeyStore, File>(keystore, f);
                } catch (CertificateException ce) {
                    Debug.debugException(ce);
                    exceptions.put(f, ce);
                    continue block4;
                }
            }
        }
        return null;
    }

    @Nullable
    private static KeyStore loadKeyStore(@NotNull File f) throws CertificateException {
        if (!f.exists() || !f.isFile()) {
            return null;
        }
        CertificateException firstGetInstanceException = null;
        CertificateException firstLoadException = null;
        for (String keyStoreType : new String[]{"JKS", "PKCS12"}) {
            KeyStore keyStore;
            try {
                keyStore = CryptoHelper.getKeyStore(keyStoreType, null, true);
            } catch (Exception e) {
                Debug.debugException(e);
                if (firstGetInstanceException != null) continue;
                firstGetInstanceException = new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_CANNOT_INSTANTIATE_KEYSTORE.get(keyStoreType, StaticUtils.getExceptionMessage(e)), e);
                continue;
            }
            try (FileInputStream inputStream2 = new FileInputStream(f);){
                keyStore.load(inputStream2, null);
            } catch (Exception e) {
                Debug.debugException(e);
                if (firstLoadException != null) continue;
                firstLoadException = new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_CANNOT_ERROR_LOADING_KEYSTORE.get(f.getAbsolutePath(), StaticUtils.getExceptionMessage(e)), e);
                continue;
            }
            return keyStore;
        }
        if (firstLoadException != null) {
            throw firstLoadException;
        }
        throw firstGetInstanceException;
    }

    void checkTrusted(@NotNull java.security.cert.X509Certificate[] chain) throws CertificateException {
        Object[] alternativeChain;
        if (this.certificateException != null) {
            throw this.certificateException;
        }
        if (chain == null || chain.length == 0) {
            throw new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_NO_CERTS_IN_CHAIN.get());
        }
        Object[] chainToValidate = this.getChainToValidate(chain, true);
        if (!Arrays.equals(chainToValidate, chain)) {
            return;
        }
        boolean foundIssuer = false;
        Date currentTime = new Date();
        for (Object cert : chainToValidate) {
            ASN1OctetString signature = new ASN1OctetString(((java.security.cert.X509Certificate)cert).getSignature());
            boolean bl = foundIssuer = this.trustedCertsBySignature.get(signature) != null;
            if (foundIssuer) break;
        }
        if (!foundIssuer) {
            foundIssuer = this.checkIncompleteChain(chain);
        }
        if (!foundIssuer && Arrays.equals(alternativeChain = this.getChainToValidate(chain, false), chain)) {
            throw new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANGER_NO_TRUSTED_ISSUER_FOUND.get(JVMDefaultTrustManager.chainToString(chain)));
        }
    }

    @NotNull
    private java.security.cert.X509Certificate[] getChainToValidate(@NotNull java.security.cert.X509Certificate[] chain, boolean checkChainValidityWindow) throws CertificateException {
        Date currentDate = new Date();
        CertificateException firstException = null;
        if (checkChainValidityWindow) {
            for (int i = 0; i < chain.length; ++i) {
                java.security.cert.X509Certificate cert = chain[i];
                Date notBefore = cert.getNotBefore();
                if (currentDate.before(notBefore)) {
                    if (firstException == null) {
                        firstException = new CertificateNotYetValidException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_CERT_NOT_YET_VALID.get(JVMDefaultTrustManager.chainToString(chain), String.valueOf(cert.getSubjectDN()), String.valueOf(notBefore)));
                    }
                    if (i != 0) break;
                    throw firstException;
                }
                Date notAfter = cert.getNotAfter();
                if (!currentDate.after(notAfter)) continue;
                if (firstException == null) {
                    firstException = new CertificateExpiredException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_CERT_EXPIRED.get(JVMDefaultTrustManager.chainToString(chain), String.valueOf(cert.getSubjectDN()), String.valueOf(notAfter)));
                }
                if (i != 0) break;
                throw firstException;
            }
            if (firstException == null) {
                return chain;
            }
        }
        boolean foundAlternative = false;
        ArrayList<java.security.cert.X509Certificate> alternativeChain = new ArrayList<java.security.cert.X509Certificate>();
        for (java.security.cert.X509Certificate c : chain) {
            alternativeChain.add(c);
            try {
                java.security.cert.X509Certificate issuer = this.findIssuer(c, currentDate);
                if (issuer == null) break;
                foundAlternative = true;
                alternativeChain.add(issuer);
                java.security.cert.X509Certificate prevIssuer = issuer;
                try {
                    java.security.cert.X509Certificate nextIssuer;
                    while ((nextIssuer = this.findIssuer(prevIssuer, currentDate)) != null) {
                        alternativeChain.add(nextIssuer);
                        prevIssuer = nextIssuer;
                    }
                    break;
                } catch (CertificateException e) {
                    foundAlternative = false;
                    break;
                }
            } catch (CertificateException e) {
                Debug.debugException(e);
            }
        }
        if (foundAlternative) {
            return alternativeChain.toArray(NO_CERTIFICATES);
        }
        if (firstException == null) {
            throw new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANGER_NO_TRUSTED_ISSUER_FOUND.get(JVMDefaultTrustManager.chainToString(chain)));
        }
        throw firstException;
    }

    @Nullable
    private java.security.cert.X509Certificate findIssuer(@NotNull java.security.cert.X509Certificate cert, @NotNull Date currentDate) throws CertificateException {
        try {
            X509Certificate c = new X509Certificate(cert.getEncoded());
            if (c.isSelfSigned()) {
                return null;
            }
            for (X509CertificateExtension e : c.getExtensions()) {
                AuthorityKeyIdentifierExtension akie;
                ASN1OctetString authorityKeyID;
                X509Certificate issuer;
                if (!(e instanceof AuthorityKeyIdentifierExtension) || (issuer = this.trustedCertsByKeyID.get(authorityKeyID = new ASN1OctetString((akie = (AuthorityKeyIdentifierExtension)e).getKeyIdentifier().getValue()))) == null || !issuer.isWithinValidityWindow(currentDate)) continue;
                c.verifySignature(issuer);
                return (java.security.cert.X509Certificate)issuer.toCertificate();
            }
        } catch (Exception e) {
            Debug.debugException(e);
        }
        throw new CertificateException(SSLMessages.ERR_JVM_DEFAULT_TRUST_MANAGER_CANNOT_FIND_ISSUER.get(String.valueOf(cert.getSubjectDN())));
    }

    private boolean checkIncompleteChain(@NotNull java.security.cert.X509Certificate[] chain) {
        try {
            X509Certificate c = new X509Certificate(chain[chain.length - 1].getEncoded());
            if (c.isSelfSigned()) {
                return false;
            }
            for (X509CertificateExtension e : c.getExtensions()) {
                AuthorityKeyIdentifierExtension akie;
                ASN1OctetString authorityKeyID;
                X509Certificate issuer;
                if (!(e instanceof AuthorityKeyIdentifierExtension) || (issuer = this.trustedCertsByKeyID.get(authorityKeyID = new ASN1OctetString((akie = (AuthorityKeyIdentifierExtension)e).getKeyIdentifier().getValue()))) == null || !issuer.isWithinValidityWindow()) continue;
                c.verifySignature(issuer);
                return true;
            }
        } catch (Exception e) {
            Debug.debugException(e);
        }
        return false;
    }

    @NotNull
    static String chainToString(@NotNull java.security.cert.X509Certificate[] chain) {
        StringBuilder buffer = new StringBuilder();
        switch (chain.length) {
            case 0: {
                break;
            }
            case 1: {
                buffer.append('\'');
                buffer.append(chain[0].getSubjectDN());
                buffer.append('\'');
                break;
            }
            case 2: {
                buffer.append('\'');
                buffer.append(chain[0].getSubjectDN());
                buffer.append("' and '");
                buffer.append(chain[1].getSubjectDN());
                buffer.append('\'');
                break;
            }
            default: {
                for (int i = 0; i < chain.length; ++i) {
                    if (i > 0) {
                        buffer.append(", ");
                    }
                    if (i == chain.length - 1) {
                        buffer.append("and ");
                    }
                    buffer.append('\'');
                    buffer.append(chain[i].getSubjectDN());
                    buffer.append('\'');
                }
            }
        }
        return buffer.toString();
    }
}

