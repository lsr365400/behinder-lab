/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.examples;

import com.unboundid.ldap.sdk.Filter;
import com.unboundid.ldap.sdk.unboundidds.examples.FilterComparator;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;
import java.util.Arrays;
import java.util.TreeSet;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class GenericFilter
implements Serializable {
    private static final long serialVersionUID = -7875317078624475546L;
    private final int hashCode;
    @NotNull
    private final String filterString;

    public GenericFilter(@NotNull Filter f) {
        StringBuilder b = new StringBuilder();
        b.append('(');
        switch (f.getFilterType()) {
            case -96: 
            case -95: {
                GenericFilter.appendComponents(f, b);
                break;
            }
            case -94: {
                b.append('!');
                b.append(new GenericFilter(f.getNOTComponent()).toString());
                break;
            }
            case -93: {
                b.append(StaticUtils.toLowerCase(f.getAttributeName()));
                b.append("=?");
                break;
            }
            case -92: {
                b.append(StaticUtils.toLowerCase(f.getAttributeName()));
                b.append('=');
                if (f.getRawSubInitialValue() != null) {
                    b.append('?');
                }
                for (int i = 0; i < f.getRawSubAnyValues().length; ++i) {
                    b.append("*?");
                }
                b.append('*');
                if (f.getRawSubFinalValue() == null) break;
                b.append('?');
                break;
            }
            case -91: {
                b.append(StaticUtils.toLowerCase(f.getAttributeName()));
                b.append(">=?");
                break;
            }
            case -90: {
                b.append(StaticUtils.toLowerCase(f.getAttributeName()));
                b.append("<=?");
                break;
            }
            case -121: {
                b.append(StaticUtils.toLowerCase(f.getAttributeName()));
                b.append("=*");
                break;
            }
            case -88: {
                b.append(StaticUtils.toLowerCase(f.getAttributeName()));
                b.append("~=?");
                break;
            }
            case -87: {
                String attrName = StaticUtils.toLowerCase(f.getAttributeName());
                String mrID = StaticUtils.toLowerCase(f.getMatchingRuleID());
                if (attrName != null) {
                    b.append(attrName);
                }
                if (f.getDNAttributes()) {
                    b.append(":dn");
                }
                if (mrID != null) {
                    b.append(':');
                    b.append(mrID);
                }
                b.append(":=?");
            }
        }
        b.append(')');
        this.filterString = b.toString();
        this.hashCode = this.filterString.hashCode();
    }

    private static void appendComponents(@NotNull Filter f, @NotNull StringBuilder b) {
        if (f.getFilterType() == -96) {
            b.append('&');
        } else {
            b.append('|');
        }
        TreeSet<Filter> compSet = new TreeSet<Filter>(FilterComparator.getInstance());
        compSet.addAll(Arrays.asList(f.getComponents()));
        for (Filter fc : compSet) {
            b.append(new GenericFilter(fc).toString());
        }
    }

    public int hashCode() {
        return this.hashCode;
    }

    public boolean equals(@Nullable Object o) {
        if (o == null) {
            return false;
        }
        if (o == this) {
            return true;
        }
        return o instanceof GenericFilter && this.filterString.equals(((GenericFilter)o).filterString);
    }

    @NotNull
    public String toString() {
        return this.filterString;
    }
}

