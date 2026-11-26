/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.prism.shader;

import com.sun.prism.ps.Shader;
import com.sun.prism.ps.ShaderFactory;
import java.io.InputStream;
import java.util.HashMap;

public class Texture_LinearGradient_REFLECT_AlphaTest_Loader {
    private Texture_LinearGradient_REFLECT_AlphaTest_Loader() {
    }

    public static Shader loadShader(ShaderFactory shaderFactory, InputStream inputStream2) {
        HashMap<String, Integer> hashMap = new HashMap<String, Integer>();
        hashMap.put("maskInput", 0);
        hashMap.put("colors", 1);
        HashMap<String, Integer> hashMap2 = new HashMap<String, Integer>();
        hashMap2.put("perspVec", 14);
        hashMap2.put("gradParams", 13);
        hashMap2.put("offset", 12);
        hashMap2.put("fractions", 0);
        return shaderFactory.createShader(inputStream2, hashMap, hashMap2, 0, true, true);
    }
}

