/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.ldap.sdk.InternalSDKHelper;
import com.unboundid.util.Debug;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.UtilityMessages;
import com.unboundid.util.Validator;
import java.io.File;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class BouncyCastleFIPSHelper {
    @NotNull
    private static final AtomicReference<Provider> BOUNCY_CASTLE_FIPS_PROVIDER = new AtomicReference();
    @NotNull
    private static final AtomicReference<Provider> BOUNCY_CASTLE_JSSE_PROVIDER = new AtomicReference();
    @NotNull
    private static final AtomicReference<Class<?>> BOUNCY_CASTLE_FIPS_PROVIDER_CLASS = new AtomicReference();
    @NotNull
    private static final AtomicReference<Class<?>> BOUNCY_CASTLE_JSSE_PROVIDER_CLASS = new AtomicReference();
    @NotNull
    public static final String BOUNCY_CASTLE_FIPS_PROVIDER_CLASS_NAME = "org.bouncycastle.jcajce.provider.BouncyCastleFipsProvider";
    @NotNull
    public static final String BOUNCY_CASTLE_JSSE_PROVIDER_CLASS_NAME = "org.bouncycastle.jsse.provider.BouncyCastleJsseProvider";
    @NotNull
    public static final String FIPS_PROVIDER_NAME = "BCFIPS";
    @NotNull
    public static final String JSSE_PROVIDER_NAME = "BCJSSE";
    @NotNull
    public static final String FIPS_KEY_STORE_TYPE = "BCFKS";
    @NotNull
    public static final String DEFAULT_KEY_MANAGER_FACTORY_ALGORITHM = "X.509";
    @NotNull
    public static final String DEFAULT_SSL_CONTEXT_PROTOCOL = "DEFAULT";
    @NotNull
    public static final String DEFAULT_TRUST_MANAGER_FACTORY_ALGORITHM = "PKIX";
    @NotNull
    public static final String PROPERTY_ALLOW_RSA_MULTI_USE = "org.bouncycastle.rsa.allow_multi_use";
    @NotNull
    public static final String PROPERTY_APPROVED_ONLY = "org.bouncycastle.fips.approved_only";
    @NotNull
    public static final String PROPERTY_ENABLE_JKS = "org.bouncycastle.jca.enable_jks";
    @NotNull
    public static final String PROPERTY_ENABLE_LOGGING = BouncyCastleFIPSHelper.class.getName() + ".ENABLE_LOGGING";
    @NotNull
    public static final String PROPERTY_LOG_LEVEL = BouncyCastleFIPSHelper.class.getName() + ".LOG_LEVEL";
    @NotNull
    private static final String LOGGER_NAME = "org.bouncycastle";
    @NotNull
    private static final Logger LOGGER = Logger.getLogger("org.bouncycastle");

    private BouncyCastleFIPSHelper() {
    }

    @NotNull
    public static Provider getBouncyCastleFIPSProvider() throws NoSuchProviderException {
        Provider provider = BOUNCY_CASTLE_FIPS_PROVIDER.get();
        if (provider == null) {
            return BouncyCastleFIPSHelper.loadBouncyCastleFIPSProvider(false);
        }
        return provider;
    }

    @NotNull
    static synchronized Provider loadBouncyCastleFIPSProvider(boolean makeDefault) throws NoSuchProviderException {
        Class<?> fipsProviderClass;
        block17: {
            try {
                Provider existingProvider = Security.getProvider(FIPS_PROVIDER_NAME);
                if (existingProvider != null) {
                    BOUNCY_CASTLE_FIPS_PROVIDER.compareAndSet(null, existingProvider);
                    return existingProvider;
                }
            } catch (Exception e) {
                Debug.debugException(e);
            }
            fipsProviderClass = BOUNCY_CASTLE_FIPS_PROVIDER_CLASS.get();
            if (fipsProviderClass == null) {
                try {
                    fipsProviderClass = Class.forName(BOUNCY_CASTLE_FIPS_PROVIDER_CLASS_NAME);
                    BOUNCY_CASTLE_FIPS_PROVIDER_CLASS.set(fipsProviderClass);
                } catch (Exception e) {
                    Debug.debugException(e);
                    boolean shouldThrow = true;
                    try {
                        File instanceRoot = InternalSDKHelper.getPingIdentityServerRoot();
                        if (instanceRoot != null) {
                            File fipsProviderJarFile = null;
                            File fipsJSSEProviderJarFile = null;
                            File resourceDir = new File(instanceRoot, "resource");
                            File bcDir = new File(resourceDir, "bc");
                            File fipsDir = new File(bcDir, "fips");
                            if (fipsDir.exists()) {
                                for (File f : fipsDir.listFiles()) {
                                    String name = f.getName();
                                    if (name.startsWith("bc-fips-") && name.endsWith(".jar")) {
                                        fipsProviderJarFile = f;
                                        continue;
                                    }
                                    if (!name.startsWith("bctls-fips-") || !name.endsWith(".jar")) continue;
                                    fipsJSSEProviderJarFile = f;
                                }
                            }
                            if (fipsProviderJarFile != null && fipsJSSEProviderJarFile != null) {
                                URL[] fileURLs = new URL[]{fipsProviderJarFile.toURI().toURL(), fipsJSSEProviderJarFile.toURI().toURL()};
                                URLClassLoader classLoader = new URLClassLoader(fileURLs, BouncyCastleFIPSHelper.class.getClassLoader());
                                fipsProviderClass = classLoader.loadClass(BOUNCY_CASTLE_FIPS_PROVIDER_CLASS_NAME);
                                BOUNCY_CASTLE_JSSE_PROVIDER_CLASS.set(classLoader.loadClass(BOUNCY_CASTLE_JSSE_PROVIDER_CLASS_NAME));
                                BOUNCY_CASTLE_FIPS_PROVIDER_CLASS.set(fipsProviderClass);
                                shouldThrow = false;
                            }
                        }
                    } catch (Exception e2) {
                        Debug.debugException(e2);
                    }
                    if (!shouldThrow) break block17;
                    throw new NoSuchProviderException(UtilityMessages.ERR_BC_FIPS_HELPER_CANNOT_LOAD_FIPS_PROVIDER_CLASS.get(BOUNCY_CASTLE_FIPS_PROVIDER_CLASS_NAME, StaticUtils.getExceptionMessage(e)));
                }
            }
        }
        try {
            Constructor<?> constructor = fipsProviderClass.getConstructor(String.class);
            Provider provider = (Provider)constructor.newInstance("C:HYBRID;ENABLE{All};");
            if (makeDefault) {
                Security.insertProviderAt(provider, 1);
            } else {
                Security.addProvider(provider);
            }
            BOUNCY_CASTLE_FIPS_PROVIDER.set(provider);
            return provider;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new NoSuchProviderException(UtilityMessages.ERR_BC_FIPS_PROVIDER_CANNOT_INSTANTIATE_FIPS_PROVIDER.get(BOUNCY_CASTLE_FIPS_PROVIDER_CLASS_NAME, StaticUtils.getExceptionMessage(e)));
        }
    }

    @NotNull
    public static Provider getBouncyCastleJSSEProvider() throws NoSuchProviderException {
        Provider provider = BOUNCY_CASTLE_JSSE_PROVIDER.get();
        if (provider == null) {
            return BouncyCastleFIPSHelper.loadBouncyCastleJSSEProvider(false);
        }
        return provider;
    }

    @NotNull
    static synchronized Provider loadBouncyCastleJSSEProvider(boolean makeSecond) throws NoSuchProviderException {
        try {
            Provider existingProvider = Security.getProvider(JSSE_PROVIDER_NAME);
            if (existingProvider != null) {
                BOUNCY_CASTLE_JSSE_PROVIDER.compareAndSet(null, existingProvider);
                return existingProvider;
            }
        } catch (Exception e) {
            Debug.debugException(e);
        }
        Class<?> jsseProviderClass = BOUNCY_CASTLE_JSSE_PROVIDER_CLASS.get();
        if (jsseProviderClass == null) {
            try {
                jsseProviderClass = Class.forName(BOUNCY_CASTLE_JSSE_PROVIDER_CLASS_NAME);
                BOUNCY_CASTLE_JSSE_PROVIDER_CLASS.set(jsseProviderClass);
            } catch (Exception e) {
                Debug.debugException(e);
                throw new NoSuchProviderException(UtilityMessages.ERR_BC_FIPS_HELPER_CANNOT_LOAD_JSSE_PROVIDER_CLASS.get(BOUNCY_CASTLE_JSSE_PROVIDER_CLASS_NAME, StaticUtils.getExceptionMessage(e)));
            }
        }
        try {
            Constructor<?> constructor = jsseProviderClass.getConstructor(String.class);
            Provider provider = (Provider)constructor.newInstance("fips:BCFIPS");
            if (makeSecond) {
                Security.insertProviderAt(provider, 2);
            } else {
                Security.addProvider(provider);
            }
            BOUNCY_CASTLE_JSSE_PROVIDER.set(provider);
            return provider;
        } catch (Exception e) {
            Debug.debugException(e);
            throw new NoSuchProviderException(UtilityMessages.ERR_BC_FIPS_PROVIDER_CANNOT_INSTANTIATE_JSSE_PROVIDER.get(BOUNCY_CASTLE_JSSE_PROVIDER_CLASS_NAME, StaticUtils.getExceptionMessage(e)));
        }
    }

    public static void disableLogging() {
        StaticUtils.setLoggerLevel(LOGGER, Level.OFF);
        LOGGER.setUseParentHandlers(false);
    }

    @NotNull
    public static Logger enableLogging(@Nullable Level level) {
        StaticUtils.setLoggerLevel(LOGGER, level == null ? Level.INFO : level);
        return LOGGER;
    }

    static {
        LOGGER.setUseParentHandlers(false);
        String enabledPropertyValue = StaticUtils.getSystemProperty(PROPERTY_ENABLE_LOGGING);
        if ("true".equalsIgnoreCase(enabledPropertyValue)) {
            Level level = Level.INFO;
            String levelPropertyValue = StaticUtils.getSystemProperty(PROPERTY_LOG_LEVEL);
            if (levelPropertyValue != null) {
                switch (StaticUtils.toUpperCase(levelPropertyValue)) {
                    case "SEVERE": {
                        level = Level.SEVERE;
                        break;
                    }
                    case "WARNING": {
                        level = Level.WARNING;
                        break;
                    }
                    case "INFO": {
                        level = Level.INFO;
                        break;
                    }
                    case "CONFIG": {
                        level = Level.CONFIG;
                        break;
                    }
                    case "FINE": {
                        level = Level.FINE;
                        break;
                    }
                    case "FINER": {
                        level = Level.FINER;
                        break;
                    }
                    case "FINEST": {
                        level = Level.FINEST;
                        break;
                    }
                    case "ALL": {
                        level = Level.ALL;
                        break;
                    }
                    case "OFF": {
                        level = Level.OFF;
                        break;
                    }
                    default: {
                        Validator.violation("Unsupported " + PROPERTY_LOG_LEVEL + " property value '" + levelPropertyValue + "'.");
                    }
                }
            }
            StaticUtils.setLoggerLevel(LOGGER, level);
        } else {
            StaticUtils.setLoggerLevel(LOGGER, Level.OFF);
        }
    }
}

