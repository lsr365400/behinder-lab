/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jarsigner;

import com.sun.jarsigner.ContentSignerParameters;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import jdk.Exported;

@Exported
public abstract class ContentSigner {
    public abstract byte[] generateSignedData(ContentSignerParameters var1, boolean var2, boolean var3) throws NoSuchAlgorithmException, CertificateException, IOException;
}

