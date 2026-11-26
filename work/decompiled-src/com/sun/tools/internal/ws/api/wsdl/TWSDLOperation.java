/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.api.wsdl;

import com.sun.codemodel.internal.JClass;
import com.sun.tools.internal.ws.api.wsdl.TWSDLExtensible;
import java.util.Map;

public interface TWSDLOperation
extends TWSDLExtensible {
    public Map<String, JClass> getFaults();
}

