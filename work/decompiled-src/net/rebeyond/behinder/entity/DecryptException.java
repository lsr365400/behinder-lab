/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.entity;

public class DecryptException
extends Exception {
    private String statusCode;
    private String responseBody;

    public DecryptException(String statusCode, String responseBody) {
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    @Override
    public String getMessage() {
        return "\u89e3\u5bc6\u9519\u8bef\uff0cHTTP\u54cd\u5e94\u503c\u4e3a\uff1a" + this.statusCode;
    }

    public String getResponseBody() {
        return this.responseBody;
    }
}

