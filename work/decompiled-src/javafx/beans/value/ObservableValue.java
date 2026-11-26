/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.beans.value;

import com.sun.javafx.binding.FlatMappedBinding;
import com.sun.javafx.binding.MappedBinding;
import com.sun.javafx.binding.OrElseBinding;
import java.util.function.Function;
import javafx.beans.Observable;
import javafx.beans.value.ChangeListener;

public interface ObservableValue<T>
extends Observable {
    public void addListener(ChangeListener<? super T> var1);

    public void removeListener(ChangeListener<? super T> var1);

    public T getValue();

    default public <U> ObservableValue<U> map(Function<? super T, ? extends U> function) {
        return new MappedBinding<T, U>(this, function);
    }

    default public ObservableValue<T> orElse(T t2) {
        return new OrElseBinding<T>(this, t2);
    }

    default public <U> ObservableValue<U> flatMap(Function<? super T, ? extends ObservableValue<? extends U>> function) {
        return new FlatMappedBinding(this, function);
    }
}

