/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.binding;

import com.sun.javafx.binding.LazyObjectBinding;
import com.sun.javafx.binding.Subscription;
import java.util.Objects;
import java.util.function.Function;
import javafx.beans.value.ObservableValue;

public class MappedBinding<S, T>
extends LazyObjectBinding<T> {
    private final ObservableValue<S> source;
    private final Function<? super S, ? extends T> mapper;

    public MappedBinding(ObservableValue<S> observableValue, Function<? super S, ? extends T> function) {
        this.source = Objects.requireNonNull(observableValue, "source cannot be null");
        this.mapper = Objects.requireNonNull(function, "mapper cannot be null");
    }

    @Override
    protected T computeValue() {
        S s = this.source.getValue();
        return s == null ? null : (T)this.mapper.apply((S)s);
    }

    @Override
    protected Subscription observeSources() {
        return Subscription.subscribeInvalidations(this.source, this::invalidate);
    }
}

