/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.Mutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.UtilityMessages;
import com.unboundid.util.Validator;
import java.io.Closeable;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.ReentrantLock;

@Mutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class CloseableLock {
    @NotNull
    private final Lock lock;
    @NotNull
    private final ReentrantLock reentrantLock;

    public CloseableLock() {
        this(false);
    }

    public CloseableLock(boolean fair) {
        this.reentrantLock = new ReentrantLock(fair);
        this.lock = new Lock(this.reentrantLock);
    }

    @NotNull
    public Lock lock() {
        this.reentrantLock.lock();
        return this.lock;
    }

    @NotNull
    public Lock lockInterruptibly() throws InterruptedException {
        this.reentrantLock.lockInterruptibly();
        return this.lock;
    }

    @NotNull
    public Lock tryLock(long waitTime, @NotNull TimeUnit timeUnit) throws InterruptedException, TimeoutException {
        if (waitTime <= 0L) {
            Validator.violation("CloseableLock.tryLock.waitTime must be greater than zero.  The provided value was " + waitTime);
        }
        if (this.reentrantLock.tryLock(waitTime, timeUnit)) {
            return this.lock;
        }
        throw new TimeoutException(UtilityMessages.ERR_CLOSEABLE_LOCK_TRY_LOCK_TIMEOUT.get(StaticUtils.millisToHumanReadableDuration(timeUnit.toMillis(waitTime))));
    }

    public boolean isFair() {
        return this.reentrantLock.isFair();
    }

    public boolean isLocked() {
        return this.reentrantLock.isLocked();
    }

    public boolean isHeldByCurrentThread() {
        return this.reentrantLock.isHeldByCurrentThread();
    }

    public int getHoldCount() {
        return this.reentrantLock.getHoldCount();
    }

    public boolean hasQueuedThreads() {
        return this.reentrantLock.hasQueuedThreads();
    }

    public boolean hasQueuedThread(@NotNull Thread thread2) {
        Validator.ensureNotNull(thread2);
        return this.reentrantLock.hasQueuedThread(thread2);
    }

    public int getQueueLength() {
        return this.reentrantLock.getQueueLength();
    }

    @NotNull
    public String toString() {
        return "CloseableLock(lock=" + this.reentrantLock.toString() + ')';
    }

    public final class Lock
    implements Closeable {
        @NotNull
        private final ReentrantLock lock;

        private Lock(ReentrantLock lock) {
            this.lock = lock;
        }

        public void avoidCompilerWarning() {
        }

        @Override
        public void close() {
            this.lock.unlock();
        }
    }
}

