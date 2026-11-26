/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.monitors;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DiskSpaceInfo
implements Serializable {
    private static final long serialVersionUID = -7798824641501237274L;
    @Nullable
    private final Long totalBytes;
    @Nullable
    private final Long usableBytes;
    @Nullable
    private final Long usablePercent;
    @Nullable
    private final String consumerName;
    @Nullable
    private final String path;

    @Deprecated
    public DiskSpaceInfo(@Nullable String consumerName, @Nullable String path, @Nullable Long totalBytes, @Nullable Long usableBytes, long usablePercent) {
        this(consumerName, path, totalBytes, usableBytes, (Long)usablePercent);
    }

    public DiskSpaceInfo(@Nullable String consumerName, @Nullable String path, @Nullable Long totalBytes, @Nullable Long usableBytes, @Nullable Long usablePercent) {
        this.consumerName = consumerName;
        this.path = path;
        this.totalBytes = totalBytes;
        this.usableBytes = usableBytes;
        this.usablePercent = usablePercent;
    }

    @Nullable
    public String getConsumerName() {
        return this.consumerName;
    }

    @Nullable
    public String getPath() {
        return this.path;
    }

    @Nullable
    public Long getTotalBytes() {
        return this.totalBytes;
    }

    @Nullable
    public Long getUsableBytes() {
        return this.usableBytes;
    }

    @Nullable
    public Long getUsablePercent() {
        return this.usablePercent;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("DiskSpaceInfo(consumerName='");
        buffer.append(this.consumerName);
        buffer.append("', path='");
        buffer.append(this.path);
        buffer.append("', totalBytes=");
        buffer.append(this.totalBytes);
        buffer.append(", usableBytes=");
        buffer.append(this.usableBytes);
        buffer.append(", usablePercent=");
        buffer.append(this.usablePercent);
        buffer.append(')');
    }
}

