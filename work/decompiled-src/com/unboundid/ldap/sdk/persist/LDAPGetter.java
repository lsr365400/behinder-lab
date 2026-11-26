/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.persist;

import com.unboundid.ldap.sdk.persist.DefaultObjectEncoder;
import com.unboundid.ldap.sdk.persist.FilterUsage;
import com.unboundid.ldap.sdk.persist.ObjectEncoder;
import com.unboundid.util.NotNull;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.METHOD})
public @interface LDAPGetter {
    public boolean inAdd() default true;

    public boolean inModify() default true;

    public boolean inRDN() default false;

    @NotNull
    public Class<? extends ObjectEncoder> encoderClass() default DefaultObjectEncoder.class;

    @NotNull
    public FilterUsage filterUsage() default FilterUsage.CONDITIONALLY_ALLOWED;

    @NotNull
    public String attribute() default "";

    @NotNull
    public String[] objectClass() default {};
}

