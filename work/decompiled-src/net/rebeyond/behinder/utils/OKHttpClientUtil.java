/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.utils;

import java.io.IOException;
import java.net.Proxy;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.rebeyond.behinder.ui.controller.MainController;
import net.rebeyond.behinder.utils.SSLSocketClient;
import net.rebeyond.behinder.utils.Utils;
import okhttp3.ConnectionPool;
import okhttp3.ConnectionSpec;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.Headers;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.TlsVersion;
import okhttp3.internal.http.RealResponseBody;
import okio.GzipSource;
import okio.Okio;

public class OKHttpClientUtil {
    private static ConcurrentHashMap<String, Set<Cookie>> cookieStore = new ConcurrentHashMap();
    private static ConnectionSpec spec = new ConnectionSpec.Builder(ConnectionSpec.MODERN_TLS).tlsVersions(TlsVersion.TLS_1_0, TlsVersion.TLS_1_1, TlsVersion.TLS_1_2, TlsVersion.TLS_1_3).build();
    private static OkHttpClient client = new OkHttpClient().newBuilder().connectTimeout(10L, TimeUnit.SECONDS).sslSocketFactory(SSLSocketClient.getSSLSocketFactory(), SSLSocketClient.getX509TrustManager()).hostnameVerifier(SSLSocketClient.getHostnameVerifier()).connectionSpecs(Arrays.asList(ConnectionSpec.MODERN_TLS, ConnectionSpec.COMPATIBLE_TLS, ConnectionSpec.CLEARTEXT, spec)).readTimeout(60L, TimeUnit.SECONDS).proxy((Proxy)MainController.currentProxy.get("proxy")).connectionPool(new ConnectionPool(100, 30L, TimeUnit.SECONDS)).cookieJar(new CookieJar(){

        @Override
        public void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
            Set oldCookieSet = (Set)cookieStore.get(url.host() + url.port());
            if (oldCookieSet == null) {
                cookieStore.put(url.host() + url.port(), new HashSet<Cookie>(cookies));
            } else {
                oldCookieSet.addAll(cookies);
            }
        }

        @Override
        public List<Cookie> loadForRequest(HttpUrl url) {
            Set cookieSet = (Set)cookieStore.get(url.host() + url.port());
            return cookieSet != null ? new ArrayList<Cookie>(cookieSet) : new ArrayList();
        }
    }).build();

    public static Map<String, Object> post(String url, Map<String, String> headers, byte[] requestBody) throws IOException {
        HashMap<String, Object> result = new HashMap<String, Object>();
        URL httpUrl = new URL(url);
        String host = httpUrl.getHost();
        int port = Utils.getUrlPort(httpUrl);
        RequestBody body = RequestBody.create(requestBody);
        Request.Builder builder = new Request.Builder().url(url).post(body);
        headers.put("Content-Length", body.contentLength() + "");
        Object[] headerKeys = headers.keySet().toArray(new String[0]);
        Arrays.sort(headerKeys);
        for (Object key : headerKeys) {
            try {
                String value = headers.get(key);
                builder.addHeader((String)key, value);
                if (!((String)key).toLowerCase().equals("cookie")) continue;
                if (value.indexOf("=") < 0) {
                    value = "=" + value;
                }
                String cookieKey = value.substring(0, value.indexOf("="));
                String cookieValue = value.substring(value.indexOf("=") + 1);
                Cookie cookie = new Cookie.Builder().domain(httpUrl.getHost()).name(cookieKey).value(cookieValue).build();
                Set<Cookie> cookieSet = cookieStore.get(host + port);
                if (cookieSet == null) {
                    cookieSet = new HashSet<Cookie>();
                }
                cookieSet.add(cookie);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        Request request = builder.build();
        Response response = client.newCall(request).execute();
        try {
            HashMap<String, String> responseHeader = new HashMap<String, String>();
            Headers resheaders = response.headers();
            for (String header : resheaders.names()) {
                responseHeader.put(header, resheaders.get(header));
            }
            result.put("data", response.body().bytes());
            responseHeader.put("status", response.code() + "");
            result.put("header", responseHeader);
            HashMap<String, Object> hashMap = result;
            if (response != null) {
                response.close();
            }
            return hashMap;
        } catch (Throwable throwable) {
            if (response != null) {
                try {
                    response.close();
                } catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
            }
            throw throwable;
        }
    }

    public static void setProxy(Proxy proxy) {
        client = client.newBuilder().proxy(proxy).build();
    }

    public static void clearSession(String url) {
        try {
            URL httpUrl = new URL(url);
            String host = httpUrl.getHost();
            int port = Utils.getUrlPort(httpUrl);
            cookieStore.remove(host + port);
        } catch (Exception exception) {
            // empty catch block
        }
    }

    private static class UnzippingInterceptor
    implements Interceptor {
        private UnzippingInterceptor() {
        }

        @Override
        public Response intercept(Interceptor.Chain chain) throws IOException {
            Response response = chain.proceed(chain.request());
            return this.unzip(response);
        }

        private Response unzip(Response response) throws IOException {
            if (response.body() == null) {
                return response;
            }
            String contentEncoding = response.headers().get("Content-Encoding");
            if (contentEncoding != null && contentEncoding.equals("gzip")) {
                Long contentLength = response.body().contentLength();
                GzipSource responseBody = new GzipSource(response.body().source());
                Headers strippedHeaders = response.headers().newBuilder().removeAll("Content-Encoding").removeAll("Content-Length").build();
                return response.newBuilder().headers(strippedHeaders).body(new RealResponseBody(response.body().contentType().toString(), -1L, Okio.buffer(responseBody))).build();
            }
            return response;
        }
    }
}

