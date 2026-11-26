/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.binding;

import com.sun.javafx.binding.LazyObjectBinding;
import com.sun.javafx.binding.Subscription;
import java.util.Objects;
import java.util.function.Function;
import javafx.beans.value.ObservableValue;

public class FlatMappedBinding<S, T>
extends LazyObjectBinding<T> {
    private final ObservableValue<S> source;
    private final Function<? super S, ? extends ObservableValue<? extends T>> mapper;
    private Subscription indirectSourceSubscription = Subscription.EMPTY;
    private ObservableValue<? extends T> indirectSource;

    public FlatMappedBinding(ObservableValue<S> observableValue, Function<? super S, ? extends ObservableValue<? extends T>> function) {
        this.source = Objects.requireNonNull(observableValue, "source cannot be null");
        this.mapper = Objects.requireNonNull(function, "mapper cannot be null");
    }

    @Override
    protected T computeValue() {
        ObservableValue<? extends T> observableValue;
        S s = this.source.getValue();
        ObservableValue<? extends T> observableValue2 = observableValue = s == null ? null : this.mapper.apply(s);
        if (this.isObserved() && this.indirectSource != observableValue) {
            this.indirectSourceSubscription.unsubscribe();
            this.indirectSourceSubscription = observableValue == null ? Subscription.EMPTY : Subscription.subscribeInvalidations(observableValue, this::invalidate);
            this.indirectSource = observableValue;
        }
        return observableValue == null ? null : (T)observableValue.getValue();
    }

    @Override
    protected Subscription observeSources() {
        Subscription subscription = Subscription.subscribeInvalidations(this.source, this::invalidateAll);
        return () -> {
            subscription.unsubscribe();
            this.unsubscribeIndirectSource();
        };
    }

    private void invalidateAll() {
        this.unsubscribeIndirectSource();
        this.invalidate();
    }

    private void unsubscribeIndirectSource() {
        this.indirectSourceSubscription.unsubscribe();
        this.indirectSourceSubscription = Subscription.EMPTY;
        this.indirectSource = null;
    }
}

