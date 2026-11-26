/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.file;

import com.sun.tools.javac.file.JavacFileManager;
import com.sun.tools.javac.util.BaseFileManager;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.CharsetDecoder;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.NestingKind;
import javax.tools.FileObject;
import javax.tools.JavaFileObject;

public abstract class BaseFileObject
implements JavaFileObject {
    protected final JavacFileManager fileManager;

    protected BaseFileObject(JavacFileManager javacFileManager) {
        this.fileManager = javacFileManager;
    }

    public abstract String getShortName();

    public String toString() {
        return this.getClass().getSimpleName() + "[" + this.getName() + "]";
    }

    @Override
    public NestingKind getNestingKind() {
        return null;
    }

    @Override
    public Modifier getAccessLevel() {
        return null;
    }

    @Override
    public Reader openReader(boolean bl) throws IOException {
        return new InputStreamReader(this.openInputStream(), this.getDecoder(bl));
    }

    protected CharsetDecoder getDecoder(boolean bl) {
        throw new UnsupportedOperationException();
    }

    protected abstract String inferBinaryName(Iterable<? extends File> var1);

    protected static JavaFileObject.Kind getKind(String string) {
        return BaseFileManager.getKind(string);
    }

    protected static String removeExtension(String string) {
        int n = string.lastIndexOf(".");
        return n == -1 ? string : string.substring(0, n);
    }

    protected static URI createJarUri(File file, String string) {
        URI uRI = file.toURI().normalize();
        String string2 = string.startsWith("/") ? "!" : "!/";
        try {
            return new URI("jar:" + uRI + string2 + string);
        } catch (URISyntaxException uRISyntaxException) {
            throw new CannotCreateUriError(uRI + string2 + string, uRISyntaxException);
        }
    }

    public static String getSimpleName(FileObject fileObject) {
        URI uRI = fileObject.toUri();
        String string = uRI.getSchemeSpecificPart();
        return string.substring(string.lastIndexOf("/") + 1);
    }

    public abstract boolean equals(Object var1);

    public abstract int hashCode();

    protected static class CannotCreateUriError
    extends Error {
        private static final long serialVersionUID = 9101708840997613546L;

        public CannotCreateUriError(String string, Throwable throwable) {
            super(string, throwable);
        }
    }
}

