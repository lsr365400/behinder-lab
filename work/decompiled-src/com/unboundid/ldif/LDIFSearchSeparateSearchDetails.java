/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldif;

import com.unboundid.ldap.listener.SearchEntryParer;
import com.unboundid.ldap.sdk.LDAPURL;
import com.unboundid.ldap.sdk.schema.Schema;
import com.unboundid.ldif.LDIFWriter;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import java.io.File;
import java.util.Arrays;

final class LDIFSearchSeparateSearchDetails {
    @NotNull
    private final File outputFile;
    @NotNull
    private final LDAPURL ldapURL;
    @NotNull
    private final LDIFWriter ldifWriter;
    @NotNull
    private final SearchEntryParer searchEntryParer;

    LDIFSearchSeparateSearchDetails(@NotNull LDAPURL ldapURL, @NotNull File outputFile, @NotNull LDIFWriter ldifWriter, @Nullable Schema schema) {
        this.ldapURL = ldapURL;
        this.outputFile = outputFile;
        this.ldifWriter = ldifWriter;
        this.searchEntryParer = new SearchEntryParer(Arrays.asList(ldapURL.getAttributes()), schema);
    }

    @NotNull
    LDAPURL getLDAPURL() {
        return this.ldapURL;
    }

    @NotNull
    File getOutputFile() {
        return this.outputFile;
    }

    @NotNull
    LDIFWriter getLDIFWriter() {
        return this.ldifWriter;
    }

    @NotNull
    SearchEntryParer getSearchEntryParer() {
        return this.searchEntryParer;
    }
}

