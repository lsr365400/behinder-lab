/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.transformations;

import com.unboundid.ldap.sdk.Attribute;
import com.unboundid.ldap.sdk.Entry;
import com.unboundid.ldap.sdk.schema.AttributeTypeDefinition;
import com.unboundid.ldap.sdk.schema.Schema;
import com.unboundid.ldap.sdk.transformations.EntryTransformation;
import com.unboundid.util.Debug;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ReplaceAttributeTransformation
implements EntryTransformation {
    @Nullable
    private final Schema schema;
    @NotNull
    private final Map<String, Attribute> attributes;

    public ReplaceAttributeTransformation(@Nullable Schema schema, @NotNull String attributeName, @NotNull String ... newValues) {
        this(schema, new Attribute(attributeName, schema, newValues));
    }

    public ReplaceAttributeTransformation(@Nullable Schema schema, @NotNull String attributeName, @NotNull Collection<String> newValues) {
        this(schema, new Attribute(attributeName, schema, newValues));
    }

    public ReplaceAttributeTransformation(@Nullable Schema schema, @NotNull Attribute ... attributes) {
        this(schema, StaticUtils.toList(attributes));
    }

    public ReplaceAttributeTransformation(@Nullable Schema schema, @NotNull Collection<Attribute> attributes) {
        Schema s = schema;
        if (s == null) {
            try {
                s = Schema.getDefaultStandardSchema();
            } catch (Exception e) {
                Debug.debugException(e);
            }
        }
        this.schema = s;
        HashMap<String, Attribute> attrMap = new HashMap<String, Attribute>(StaticUtils.computeMapCapacity(10));
        for (Attribute a : attributes) {
            AttributeTypeDefinition at;
            String baseName = StaticUtils.toLowerCase(a.getBaseName());
            attrMap.put(baseName, a);
            if (s == null || (at = s.getAttributeType(baseName)) == null) continue;
            attrMap.put(StaticUtils.toLowerCase(at.getOID()), new Attribute(at.getOID(), s, a.getValues()));
            for (String name : at.getNames()) {
                String lowerName = StaticUtils.toLowerCase(name);
                if (attrMap.containsKey(lowerName)) continue;
                attrMap.put(lowerName, new Attribute(name, s, a.getValues()));
            }
        }
        this.attributes = Collections.unmodifiableMap(attrMap);
    }

    @Override
    @Nullable
    public Entry transformEntry(@NotNull Entry e) {
        if (e == null) {
            return null;
        }
        boolean hasAttributeToReplace = false;
        Collection<Attribute> originalAttributes = e.getAttributes();
        for (Attribute a : originalAttributes) {
            if (!this.attributes.containsKey(StaticUtils.toLowerCase(a.getBaseName()))) continue;
            hasAttributeToReplace = true;
            break;
        }
        if (!hasAttributeToReplace) {
            return e;
        }
        ArrayList<Attribute> newAttributes = new ArrayList<Attribute>(originalAttributes.size());
        for (Attribute a : originalAttributes) {
            Attribute replacement = this.attributes.get(StaticUtils.toLowerCase(a.getBaseName()));
            if (replacement == null) {
                newAttributes.add(a);
                continue;
            }
            if (a.hasOptions()) {
                newAttributes.add(new Attribute(a.getName(), this.schema, replacement.getRawValues()));
                continue;
            }
            newAttributes.add(replacement);
        }
        return new Entry(e.getDN(), this.schema, newAttributes);
    }

    @Override
    @Nullable
    public Entry translate(@NotNull Entry original, long firstLineNumber) {
        return this.transformEntry(original);
    }

    @Override
    @Nullable
    public Entry translateEntryToWrite(@NotNull Entry original) {
        return this.transformEntry(original);
    }
}

