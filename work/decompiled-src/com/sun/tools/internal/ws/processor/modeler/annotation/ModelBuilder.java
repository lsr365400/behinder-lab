/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.modeler.annotation;

import com.sun.tools.internal.ws.processor.modeler.ModelerException;
import com.sun.tools.internal.ws.wscompile.WsgenOptions;
import java.io.File;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.Name;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;

public interface ModelBuilder {
    public ProcessingEnvironment getProcessingEnvironment();

    public String getOperationName(Name var1);

    public TypeMirror getHolderValueType(TypeMirror var1);

    public boolean checkAndSetProcessed(TypeElement var1);

    public boolean isServiceException(TypeMirror var1);

    public boolean isRemote(TypeElement var1);

    public boolean canOverWriteClass(String var1);

    public WsgenOptions getOptions();

    public File getSourceDir();

    public void log(String var1);

    public void processWarning(String var1);

    public void processError(String var1);

    public void processError(String var1, Element var2) throws ModelerException;
}

