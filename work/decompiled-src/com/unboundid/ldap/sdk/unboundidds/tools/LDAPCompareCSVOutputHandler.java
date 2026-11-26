/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.tools;

import com.unboundid.ldap.sdk.CompareRequest;
import com.unboundid.ldap.sdk.LDAPResult;
import com.unboundid.ldap.sdk.unboundidds.tools.LDAPCompareOutputHandler;
import com.unboundid.ldap.sdk.unboundidds.tools.ToolMessages;
import com.unboundid.util.ColumnFormatter;
import com.unboundid.util.FormattableColumn;
import com.unboundid.util.HorizontalAlignment;
import com.unboundid.util.NotNull;
import com.unboundid.util.OutputFormat;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
final class LDAPCompareCSVOutputHandler
extends LDAPCompareOutputHandler {
    @NotNull
    private final ColumnFormatter formatter = new ColumnFormatter(false, null, OutputFormat.CSV, "", new FormattableColumn(1, HorizontalAlignment.LEFT, ToolMessages.INFO_LDAPCOMPARE_FORMAT_HEADER_DN.get()), new FormattableColumn(1, HorizontalAlignment.LEFT, ToolMessages.INFO_LDAPCOMPARE_FORMAT_HEADER_ATTR.get()), new FormattableColumn(1, HorizontalAlignment.LEFT, ToolMessages.INFO_LDAPCOMPARE_FORMAT_HEADER_VALUE.get()), new FormattableColumn(1, HorizontalAlignment.LEFT, ToolMessages.INFO_LDAPCOMPARE_FORMAT_HEADER_RC_INT.get()), new FormattableColumn(1, HorizontalAlignment.LEFT, ToolMessages.INFO_LDAPCOMPARE_FORMAT_HEADER_RC_NAME.get()));

    LDAPCompareCSVOutputHandler() {
    }

    @Override
    @NotNull
    String[] getHeaderLines() {
        return this.formatter.getHeaderLines(false);
    }

    @Override
    @NotNull
    String formatResult(@NotNull CompareRequest request, @NotNull LDAPResult result) {
        return this.formatter.formatRow(request.getDN(), request.getAttributeName(), request.getAssertionValue(), result.getResultCode().intValue(), result.getResultCode().getName());
    }
}

