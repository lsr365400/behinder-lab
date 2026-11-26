/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.binding;

import com.sun.javafx.binding.LazyObjectBinding;
import com.sun.javafx.binding.Subscription;
import java.util.Objects;
import javafx.beans.value.ObservableValue;

public class OrElseBinding<T>
extends LazyObjectBinding<T> {
    private final ObservableValue<T> source;
    private final T constant;

    public OrElseBinding(ObservableValue<T> observableValue, T t2) {
        this.source = Objects.requireNonNull(observableValue, "source cannot be null");
        this.constant = t2;
    }

    @Override
    protected T computeValue() {
        T t2 = this.source.getValue();
        return t2 == null ? this.constant : t2;
    }

    @Override
    protected Subscription observeSources() {
        return Subscription.subscribeInvalidations(this.source, this::invalidate);
    }
}

