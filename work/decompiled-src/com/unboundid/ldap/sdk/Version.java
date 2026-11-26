/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class Version {
    public static final String PRODUCT_NAME = "UnboundID LDAP SDK for Java";
    public static final String SHORT_NAME = "unboundid-ldapsdk";
    public static final int MAJOR_VERSION = 6;
    public static final int MINOR_VERSION = 0;
    public static final int POINT_VERSION = 3;
    public static final String VERSION_QUALIFIER = "";
    public static final String BUILD_TIMESTAMP = "20211206205446Z";
    public static final String REPOSITORY_TYPE = "git";
    public static final String REPOSITORY_URL = "https://github.com/pingidentity/ldapsdk.git";
    public static final String REPOSITORY_PATH = "/";
    public static final String REVISION_ID = "405ee52a554f9867e81d4598a5b2f97beabeb29a";
    @Deprecated
    public static final long REVISION_NUMBER = -1L;
    public static final String FULL_VERSION_STRING = "UnboundID LDAP SDK for Java 6.0.3";
    public static final String SHORT_VERSION_STRING = "unboundid-ldapsdk-6.0.3";
    public static final String NUMERIC_VERSION_STRING = "6.0.3";

    private Version() {
    }

    public static void main(String ... args2) {
        for (String line : Version.getVersionLines()) {
            System.out.println(line);
        }
    }

    public static String getProductName() {
        return PRODUCT_NAME;
    }

    public static String getShortName() {
        return SHORT_NAME;
    }

    public static int getMajorVersion() {
        return 6;
    }

    public static int getMinorVersion() {
        return 0;
    }

    public static int getPointVersion() {
        return 3;
    }

    public static String getVersionQualifier() {
        return VERSION_QUALIFIER;
    }

    public static String getBuildTimestamp() {
        return BUILD_TIMESTAMP;
    }

    public static String getRepositoryType() {
        return REPOSITORY_TYPE;
    }

    public static String getRepositoryURL() {
        return REPOSITORY_URL;
    }

    public static String getRepositoryPath() {
        return REPOSITORY_PATH;
    }

    public static String getRevisionID() {
        return REVISION_ID;
    }

    public static String getFullVersionString() {
        return FULL_VERSION_STRING;
    }

    public static String getShortVersionString() {
        return SHORT_VERSION_STRING;
    }

    public static String getNumericVersionString() {
        return NUMERIC_VERSION_STRING;
    }

    public static List<String> getVersionLines() {
        ArrayList<String> versionLines = new ArrayList<String>(11);
        versionLines.add("Full Version String:   UnboundID LDAP SDK for Java 6.0.3");
        versionLines.add("Short Version String:  unboundid-ldapsdk-6.0.3");
        versionLines.add("Product Name:          UnboundID LDAP SDK for Java");
        versionLines.add("Short Name:            unboundid-ldapsdk");
        versionLines.add("Major Version:         6");
        versionLines.add("Minor Version:         0");
        versionLines.add("Point Version:         3");
        versionLines.add("Version Qualifier:     ");
        versionLines.add("Build Timestamp:       20211206205446Z");
        versionLines.add("Repository Type:       git");
        versionLines.add("Repository URL:        https://github.com/pingidentity/ldapsdk.git");
        versionLines.add("Repository Path:       /");
        versionLines.add("Revision:              405ee52a554f9867e81d4598a5b2f97beabeb29a");
        return Collections.unmodifiableList(versionLines);
    }
}

