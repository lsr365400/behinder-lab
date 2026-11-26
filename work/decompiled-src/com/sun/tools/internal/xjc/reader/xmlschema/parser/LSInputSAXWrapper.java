/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.parser;

import java.io.InputStream;
import java.io.Reader;
import org.w3c.dom.ls.LSInput;
import org.xml.sax.InputSource;

public class LSInputSAXWrapper
implements LSInput {
    private InputSource core;

    public LSInputSAXWrapper(InputSource inputSource) {
        assert (inputSource != null);
        this.core = inputSource;
    }

    @Override
    public Reader getCharacterStream() {
        return this.core.getCharacterStream();
    }

    @Override
    public void setCharacterStream(Reader characterStream) {
        this.core.setCharacterStream(characterStream);
    }

    @Override
    public InputStream getByteStream() {
        return this.core.getByteStream();
    }

    @Override
    public void setByteStream(InputStream byteStream) {
        this.core.setByteStream(byteStream);
    }

    @Override
    public String getStringData() {
        return null;
    }

    @Override
    public void setStringData(String stringData) {
    }

    @Override
    public String getSystemId() {
        return this.core.getSystemId();
    }

    @Override
    public void setSystemId(String systemId) {
        this.core.setSystemId(systemId);
    }

    @Override
    public String getPublicId() {
        return this.core.getPublicId();
    }

    @Override
    public void setPublicId(String publicId) {
        this.core.setPublicId(publicId);
    }

    @Override
    public String getBaseURI() {
        return null;
    }

    @Override
    public void setBaseURI(String baseURI) {
    }

    @Override
    public String getEncoding() {
        return this.core.getEncoding();
    }

    @Override
    public void setEncoding(String encoding) {
        this.core.setEncoding(encoding);
    }

    @Override
    public boolean getCertifiedText() {
        return true;
    }

    @Override
    public void setCertifiedText(boolean certifiedText) {
    }
}

