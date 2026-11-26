/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jarsigner;

import java.net.URI;
import java.security.cert.X509Certificate;
import java.util.zip.ZipFile;
import jdk.Exported;

@Exported
public interface ContentSignerParameters {
    public String[] getCommandLine();

    public URI getTimestampingAuthority();

    public X509Certificate getTimestampingAuthorityCertificate();

    default public String getTSAPolicyID() {
        return null;
    }

    public byte[] getSignature();

    public String getSignatureAlgorithm();

    public X509Certificate[] getSignerCertificateChain();

    public byte[] getContent();

    public ZipFile getSource();
}

