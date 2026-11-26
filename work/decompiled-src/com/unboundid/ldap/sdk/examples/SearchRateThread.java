/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.examples;

import com.unboundid.ldap.sdk.Control;
import com.unboundid.ldap.sdk.DereferencePolicy;
import com.unboundid.ldap.sdk.Filter;
import com.unboundid.ldap.sdk.LDAPConnection;
import com.unboundid.ldap.sdk.LDAPException;
import com.unboundid.ldap.sdk.LDAPSearchException;
import com.unboundid.ldap.sdk.LDAPURL;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.ldap.sdk.SearchRequest;
import com.unboundid.ldap.sdk.SearchResult;
import com.unboundid.ldap.sdk.SearchResultEntry;
import com.unboundid.ldap.sdk.SearchResultListener;
import com.unboundid.ldap.sdk.SearchResultReference;
import com.unboundid.ldap.sdk.SearchScope;
import com.unboundid.ldap.sdk.controls.ProxiedAuthorizationV2RequestControl;
import com.unboundid.ldap.sdk.controls.SimplePagedResultsControl;
import com.unboundid.ldap.sdk.examples.SearchRate;
import com.unboundid.ldap.sdk.examples.SearchRateAsyncListener;
import com.unboundid.util.Debug;
import com.unboundid.util.FixedRateBarrier;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ResultCodeCounter;
import com.unboundid.util.ValuePattern;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

final class SearchRateThread
extends Thread
implements SearchResultListener {
    private static final long serialVersionUID = -6714705986829223364L;
    @NotNull
    private final AtomicBoolean stopRequested;
    @NotNull
    private final AtomicInteger runningThreads;
    @NotNull
    private final AtomicLong entryCounter;
    @NotNull
    private final AtomicLong errorCounter;
    @Nullable
    private final AtomicLong remainingIterationsBeforeReconnect;
    @NotNull
    private final AtomicLong searchCounter;
    @NotNull
    private final AtomicLong searchDurations;
    @NotNull
    private final AtomicReference<Thread> searchThread;
    private final boolean async;
    @Nullable
    private LDAPConnection connection;
    @NotNull
    private final AtomicReference<ResultCode> resultCode;
    @NotNull
    private final CyclicBarrier startBarrier;
    @Nullable
    private final FixedRateBarrier fixedRateBarrier;
    @Nullable
    private final Integer simplePageSize;
    @NotNull
    private final List<Control> requestControls;
    private final long iterationsBeforeReconnect;
    @NotNull
    private final ResultCodeCounter rcCounter;
    @NotNull
    private final SearchRate searchRate;
    @NotNull
    private final SearchRequest searchRequest;
    @NotNull
    private final SearchScope scope;
    @Nullable
    private final Semaphore asyncSemaphore;
    @NotNull
    private final String[] attributes;
    @Nullable
    private final ValuePattern authzID;
    @NotNull
    private final ValuePattern baseDN;
    @NotNull
    private final ValuePattern filter;
    @Nullable
    private final ValuePattern ldapURL;

    SearchRateThread(@NotNull SearchRate searchRate, int threadNumber, @NotNull LDAPConnection connection, boolean async, @NotNull ValuePattern baseDN, @NotNull SearchScope scope, @NotNull DereferencePolicy dereferencePolicy, int sizeLimit, int timeLimitSeconds, boolean typesOnly, @NotNull ValuePattern filter, @NotNull String[] attributes, @Nullable ValuePattern ldapURL, @Nullable ValuePattern authzID, @Nullable Integer simplePageSize, @NotNull List<Control> requestControls, long iterationsBeforeReconnect, @NotNull AtomicInteger runningThreads, @NotNull CyclicBarrier startBarrier, @NotNull AtomicLong searchCounter, @NotNull AtomicLong entryCounter, @NotNull AtomicLong searchDurations, @NotNull AtomicLong errorCounter, @NotNull ResultCodeCounter rcCounter, @Nullable FixedRateBarrier rateBarrier, @Nullable Semaphore asyncSemaphore) {
        this.setName("SearchRate Thread " + threadNumber);
        this.setDaemon(true);
        this.searchRate = searchRate;
        this.connection = connection;
        this.async = async;
        this.baseDN = baseDN;
        this.scope = scope;
        this.filter = filter;
        this.attributes = attributes;
        this.ldapURL = ldapURL;
        this.authzID = authzID;
        this.simplePageSize = simplePageSize;
        this.requestControls = requestControls;
        this.iterationsBeforeReconnect = iterationsBeforeReconnect;
        this.searchCounter = searchCounter;
        this.entryCounter = entryCounter;
        this.searchDurations = searchDurations;
        this.errorCounter = errorCounter;
        this.rcCounter = rcCounter;
        this.runningThreads = runningThreads;
        this.startBarrier = startBarrier;
        this.asyncSemaphore = asyncSemaphore;
        this.fixedRateBarrier = rateBarrier;
        this.remainingIterationsBeforeReconnect = iterationsBeforeReconnect > 0L ? new AtomicLong(iterationsBeforeReconnect) : null;
        connection.setConnectionName("search-" + threadNumber);
        this.resultCode = new AtomicReference<Object>(null);
        this.searchThread = new AtomicReference<Object>(null);
        this.stopRequested = new AtomicBoolean(false);
        this.searchRequest = new SearchRequest((SearchResultListener)this, "", scope, dereferencePolicy, sizeLimit, timeLimitSeconds, typesOnly, Filter.createPresenceFilter("objectClass"), attributes);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void run() {
        block37: {
            try {
                this.searchThread.set(SearchRateThread.currentThread());
                this.runningThreads.incrementAndGet();
                try {
                    this.startBarrier.await();
                } catch (Exception e) {
                    Debug.debugException(e);
                }
                while (!this.stopRequested.get()) {
                    ProxiedAuthorizationV2RequestControl proxyControl;
                    block36: {
                        ResultCode rc;
                        if (this.iterationsBeforeReconnect > 0L && this.remainingIterationsBeforeReconnect.decrementAndGet() <= 0L) {
                            this.remainingIterationsBeforeReconnect.set(this.iterationsBeforeReconnect);
                            if (this.connection != null) {
                                this.connection.close();
                                this.connection = null;
                            }
                        }
                        if (this.connection == null) {
                            try {
                                this.connection = this.searchRate.getConnection();
                            } catch (LDAPException le) {
                                Debug.debugException(le);
                                this.errorCounter.incrementAndGet();
                                ResultCode rc2 = le.getResultCode();
                                this.rcCounter.increment(rc2);
                                this.resultCode.compareAndSet(null, rc2);
                                if (this.fixedRateBarrier == null) continue;
                                this.fixedRateBarrier.await();
                                continue;
                            }
                        }
                        if (this.fixedRateBarrier != null) {
                            this.fixedRateBarrier.await();
                        }
                        proxyControl = null;
                        if (this.async) {
                            if (this.asyncSemaphore != null) {
                                try {
                                    this.asyncSemaphore.acquire();
                                } catch (Exception e) {
                                    Debug.debugException(e);
                                    this.errorCounter.incrementAndGet();
                                    rc = ResultCode.LOCAL_ERROR;
                                    this.rcCounter.increment(rc);
                                    this.resultCode.compareAndSet(null, rc);
                                    continue;
                                }
                            }
                            SearchRateAsyncListener listener = new SearchRateAsyncListener(this.searchCounter, this.entryCounter, this.searchDurations, this.errorCounter, this.rcCounter, this.asyncSemaphore, this.resultCode);
                            try {
                                SearchRequest r;
                                if (this.ldapURL == null) {
                                    r = new SearchRequest((SearchResultListener)listener, this.baseDN.nextValue(), this.scope, this.searchRequest.getDereferencePolicy(), this.searchRequest.getSizeLimit(), this.searchRequest.getTimeLimitSeconds(), this.searchRequest.typesOnly(), this.filter.nextValue(), this.attributes);
                                } else {
                                    LDAPURL url = new LDAPURL(this.ldapURL.nextValue());
                                    r = new SearchRequest((SearchResultListener)listener, url.getBaseDN().toString(), url.getScope(), this.searchRequest.getDereferencePolicy(), this.searchRequest.getSizeLimit(), this.searchRequest.getTimeLimitSeconds(), this.searchRequest.typesOnly(), url.getFilter(), url.getAttributes());
                                }
                                r.setControls(this.requestControls);
                                if (this.authzID != null) {
                                    r.addControl(new ProxiedAuthorizationV2RequestControl(this.authzID.nextValue()));
                                }
                                this.connection.asyncSearch(r);
                            } catch (LDAPException le) {
                                Debug.debugException(le);
                                this.errorCounter.incrementAndGet();
                                ResultCode rc3 = le.getResultCode();
                                this.rcCounter.increment(rc3);
                                this.resultCode.compareAndSet(null, rc3);
                                if (this.asyncSemaphore == null) continue;
                                this.asyncSemaphore.release();
                            }
                            continue;
                        }
                        try {
                            if (this.ldapURL == null) {
                                this.searchRequest.setBaseDN(this.baseDN.nextValue());
                                this.searchRequest.setFilter(this.filter.nextValue());
                            } else {
                                LDAPURL url = new LDAPURL(this.ldapURL.nextValue());
                                this.searchRequest.setBaseDN(url.getBaseDN());
                                this.searchRequest.setScope(url.getScope());
                                this.searchRequest.setFilter(url.getFilter());
                                this.searchRequest.setAttributes(url.getAttributes());
                            }
                            this.searchRequest.setControls(this.requestControls);
                            if (this.simplePageSize != null) {
                                this.searchRequest.addControl(new SimplePagedResultsControl(this.simplePageSize));
                            }
                            if (this.authzID == null) break block36;
                            proxyControl = new ProxiedAuthorizationV2RequestControl(this.authzID.nextValue());
                            this.searchRequest.addControl(proxyControl);
                        } catch (LDAPException le) {
                            Debug.debugException(le);
                            this.errorCounter.incrementAndGet();
                            rc = le.getResultCode();
                            this.rcCounter.increment(rc);
                            this.resultCode.compareAndSet(null, rc);
                            continue;
                        }
                    }
                    long entriesReturned = 0L;
                    long startTime = System.nanoTime();
                    while (true) {
                        SearchResult r;
                        try {
                            r = this.connection.search(this.searchRequest);
                            entriesReturned += (long)r.getEntryCount();
                        } catch (LDAPSearchException lse) {
                            Debug.debugException(lse);
                            r = lse.getSearchResult();
                            this.errorCounter.incrementAndGet();
                            entriesReturned += (long)lse.getEntryCount();
                            ResultCode rc = lse.getResultCode();
                            this.rcCounter.increment(rc);
                            this.resultCode.compareAndSet(null, rc);
                            if (lse.getResultCode().isConnectionUsable()) break;
                            this.connection.close();
                            this.connection = null;
                            break;
                        }
                        if (this.simplePageSize == null) break;
                        try {
                            SimplePagedResultsControl sprResponse = SimplePagedResultsControl.get(r);
                            if (sprResponse == null || !sprResponse.moreResultsToReturn()) break;
                            this.searchRequest.setControls(this.requestControls);
                            if (this.simplePageSize != null) {
                                this.searchRequest.addControl(new SimplePagedResultsControl((int)this.simplePageSize, sprResponse.getCookie()));
                            }
                            if (proxyControl == null) continue;
                            this.searchRequest.addControl(proxyControl);
                        } catch (Exception e) {
                            Debug.debugException(e);
                            break;
                        }
                    }
                    this.searchCounter.incrementAndGet();
                    this.searchDurations.addAndGet(System.nanoTime() - startTime);
                    this.entryCounter.addAndGet(entriesReturned);
                }
                if (this.asyncSemaphore == null) break block37;
                while (this.asyncSemaphore.availablePermits() < this.searchRate.getMaxOutstandingRequests()) {
                    try {
                        Thread.sleep(1L);
                    } catch (Exception e) {
                        Debug.debugException(e);
                        if (!(e instanceof InterruptedException)) continue;
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } finally {
                if (this.connection != null) {
                    this.connection.close();
                }
                this.searchThread.set(null);
                this.runningThreads.decrementAndGet();
            }
        }
    }

    void signalShutdown() {
        this.stopRequested.set(true);
        if (this.fixedRateBarrier != null) {
            this.fixedRateBarrier.shutdownRequested();
        }
    }

    @NotNull
    ResultCode waitForShutdown() {
        block3: {
            Thread t2 = this.searchThread.get();
            if (t2 != null) {
                try {
                    t2.join();
                } catch (Exception e) {
                    Debug.debugException(e);
                    if (!(e instanceof InterruptedException)) break block3;
                    Thread.currentThread().interrupt();
                }
            }
        }
        this.resultCode.compareAndSet(null, ResultCode.SUCCESS);
        return this.resultCode.get();
    }

    @Override
    public void searchEntryReturned(@NotNull SearchResultEntry searchEntry) {
    }

    @Override
    public void searchReferenceReturned(@NotNull SearchResultReference searchReference) {
    }
}

