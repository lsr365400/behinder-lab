/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.security.tools.jarsigner;

import com.sun.jarsigner.ContentSignerParameters;
import java.net.URI;
import java.security.cert.X509Certificate;
import java.util.zip.ZipFile;

class JarSignerParameters
implements ContentSignerParameters {
    private String[] args;
    private URI tsa;
    private X509Certificate tsaCertificate;
    private byte[] signature;
    private String signatureAlgorithm;
    private X509Certificate[] signerCertificateChain;
    private byte[] content;
    private ZipFile source;
    private String tSAPolicyID;
    private String tSADigestAlg;

    JarSignerParameters(String[] stringArray, URI uRI, X509Certificate x509Certificate, String string, String string2, byte[] byArray, String string3, X509Certificate[] x509CertificateArray, byte[] byArray2, ZipFile zipFile) {
        if (byArray == null || string3 == null || x509CertificateArray == null || string2 == null) {
            throw new NullPointerException();
        }
        this.args = stringArray;
        this.tsa = uRI;
        this.tsaCertificate = x509Certificate;
        this.tSAPolicyID = string;
        this.tSADigestAlg = string2;
        this.signature = byArray;
        this.signatureAlgorithm = string3;
        this.signerCertificateChain = x509CertificateArray;
        this.content = byArray2;
        this.source = zipFile;
    }

    @Override
    public String[] getCommandLine() {
        return this.args;
    }

    @Override
    public URI getTimestampingAuthority() {
        return this.tsa;
    }

    @Override
    public X509Certificate getTimestampingAuthorityCertificate() {
        return this.tsaCertificate;
    }

    @Override
    public String getTSAPolicyID() {
        return this.tSAPolicyID;
    }

    public String getTSADigestAlg() {
        return this.tSADigestAlg;
    }

    @Override
    public byte[] getSignature() {
        return this.signature;
    }

    @Override
    public String getSignatureAlgorithm() {
        return this.signatureAlgorithm;
    }

    @Override
    public X509Certificate[] getSignerCertificateChain() {
        return this.signerCertificateChain;
    }

    @Override
    public byte[] getContent() {
        return this.content;
    }

    @Override
    public ZipFile getSource() {
        return this.source;
    }
}

