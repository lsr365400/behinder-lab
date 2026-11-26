/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.event;

import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.WeakEventHandler;

public final class CompositeEventHandler<T extends Event> {
    private EventProcessorRecord<T> firstRecord;
    private EventProcessorRecord<T> lastRecord;
    private EventHandler<? super T> eventHandler;

    public void setEventHandler(EventHandler<? super T> eventHandler) {
        this.eventHandler = eventHandler;
    }

    public EventHandler<? super T> getEventHandler() {
        return this.eventHandler;
    }

    public void addEventHandler(EventHandler<? super T> eventHandler) {
        if (this.find(eventHandler, false) == null) {
            this.append(this.lastRecord, this.createEventHandlerRecord(eventHandler));
        }
    }

    public void removeEventHandler(EventHandler<? super T> eventHandler) {
        EventProcessorRecord<? super T> eventProcessorRecord = this.find(eventHandler, false);
        if (eventProcessorRecord != null) {
            this.remove(eventProcessorRecord);
        }
    }

    public void addEventFilter(EventHandler<? super T> eventHandler) {
        if (this.find(eventHandler, true) == null) {
            this.append(this.lastRecord, this.createEventFilterRecord(eventHandler));
        }
    }

    public void removeEventFilter(EventHandler<? super T> eventHandler) {
        EventProcessorRecord<? super T> eventProcessorRecord = this.find(eventHandler, true);
        if (eventProcessorRecord != null) {
            this.remove(eventProcessorRecord);
        }
    }

    public void dispatchBubblingEvent(Event event) {
        Event event2 = event;
        EventProcessorRecord<Event> eventProcessorRecord = this.firstRecord;
        while (eventProcessorRecord != null) {
            if (eventProcessorRecord.isDisconnected()) {
                this.remove(eventProcessorRecord);
            } else {
                eventProcessorRecord.handleBubblingEvent(event2);
            }
            eventProcessorRecord = eventProcessorRecord.nextRecord;
        }
        if (this.eventHandler != null) {
            this.eventHandler.handle(event2);
        }
    }

    public void dispatchCapturingEvent(Event event) {
        Event event2 = event;
        EventProcessorRecord<Event> eventProcessorRecord = this.firstRecord;
        while (eventProcessorRecord != null) {
            if (eventProcessorRecord.isDisconnected()) {
                this.remove(eventProcessorRecord);
            } else {
                eventProcessorRecord.handleCapturingEvent(event2);
            }
            eventProcessorRecord = eventProcessorRecord.nextRecord;
        }
    }

    public boolean hasFilter() {
        return this.find(true);
    }

    public boolean hasHandler() {
        if (this.getEventHandler() != null) {
            return true;
        }
        return this.find(false);
    }

    boolean containsHandler(EventHandler<? super T> eventHandler) {
        return this.find(eventHandler, false) != null;
    }

    boolean containsFilter(EventHandler<? super T> eventHandler) {
        return this.find(eventHandler, true) != null;
    }

    private EventProcessorRecord<T> createEventHandlerRecord(EventHandler<? super T> eventHandler) {
        return eventHandler instanceof WeakEventHandler ? new WeakEventHandlerRecord((WeakEventHandler)eventHandler) : new NormalEventHandlerRecord<T>(eventHandler);
    }

    private EventProcessorRecord<T> createEventFilterRecord(EventHandler<? super T> eventHandler) {
        return eventHandler instanceof WeakEventHandler ? new WeakEventFilterRecord((WeakEventHandler)eventHandler) : new NormalEventFilterRecord<T>(eventHandler);
    }

    private void remove(EventProcessorRecord<T> eventProcessorRecord) {
        EventProcessorRecord eventProcessorRecord2 = eventProcessorRecord.prevRecord;
        EventProcessorRecord eventProcessorRecord3 = eventProcessorRecord.nextRecord;
        if (eventProcessorRecord2 != null) {
            eventProcessorRecord2.nextRecord = eventProcessorRecord3;
        } else {
            this.firstRecord = eventProcessorRecord3;
        }
        if (eventProcessorRecord3 != null) {
            eventProcessorRecord3.prevRecord = eventProcessorRecord2;
        } else {
            this.lastRecord = eventProcessorRecord2;
        }
    }

    private void append(EventProcessorRecord<T> eventProcessorRecord, EventProcessorRecord<T> eventProcessorRecord2) {
        EventProcessorRecord eventProcessorRecord3;
        if (eventProcessorRecord != null) {
            eventProcessorRecord3 = eventProcessorRecord.nextRecord;
            eventProcessorRecord.nextRecord = eventProcessorRecord2;
        } else {
            eventProcessorRecord3 = this.firstRecord;
            this.firstRecord = eventProcessorRecord2;
        }
        if (eventProcessorRecord3 != null) {
            eventProcessorRecord3.prevRecord = eventProcessorRecord2;
        } else {
            this.lastRecord = eventProcessorRecord2;
        }
        eventProcessorRecord2.prevRecord = eventProcessorRecord;
        eventProcessorRecord2.nextRecord = eventProcessorRecord3;
    }

    private EventProcessorRecord<T> find(EventHandler<? super T> eventHandler, boolean bl) {
        EventProcessorRecord<? super T> eventProcessorRecord = this.firstRecord;
        while (eventProcessorRecord != null) {
            if (eventProcessorRecord.isDisconnected()) {
                this.remove(eventProcessorRecord);
            } else if (eventProcessorRecord.stores(eventHandler, bl)) {
                return eventProcessorRecord;
            }
            eventProcessorRecord = eventProcessorRecord.nextRecord;
        }
        return null;
    }

    private boolean find(boolean bl) {
        EventProcessorRecord<T> eventProcessorRecord = this.firstRecord;
        while (eventProcessorRecord != null) {
            if (eventProcessorRecord.isDisconnected()) {
                this.remove(eventProcessorRecord);
            } else if (bl == eventProcessorRecord.isFilter()) {
                return true;
            }
            eventProcessorRecord = eventProcessorRecord.nextRecord;
        }
        return false;
    }

    private static abstract class EventProcessorRecord<T extends Event> {
        private EventProcessorRecord<T> nextRecord;
        private EventProcessorRecord<T> prevRecord;

        private EventProcessorRecord() {
        }

        public abstract boolean stores(EventHandler<? super T> var1, boolean var2);

        public abstract boolean isFilter();

        public abstract void handleBubblingEvent(T var1);

        public abstract void handleCapturingEvent(T var1);

        public abstract boolean isDisconnected();
    }

    private static final class WeakEventHandlerRecord<T extends Event>
    extends EventProcessorRecord<T> {
        private final WeakEventHandler<? super T> weakEventHandler;

        public WeakEventHandlerRecord(WeakEventHandler<? super T> weakEventHandler) {
            this.weakEventHandler = weakEventHandler;
        }

        @Override
        public boolean stores(EventHandler<? super T> eventHandler, boolean bl) {
            return bl == this.isFilter() && this.weakEventHandler == eventHandler;
        }

        @Override
        public boolean isFilter() {
            return false;
        }

        @Override
        public void handleBubblingEvent(T t2) {
            this.weakEventHandler.handle(t2);
        }

        @Override
        public void handleCapturingEvent(T t2) {
        }

        @Override
        public boolean isDisconnected() {
            return this.weakEventHandler.wasGarbageCollected();
        }
    }

    private static final class NormalEventHandlerRecord<T extends Event>
    extends EventProcessorRecord<T> {
        private final EventHandler<? super T> eventHandler;

        public NormalEventHandlerRecord(EventHandler<? super T> eventHandler) {
            this.eventHandler = eventHandler;
        }

        @Override
        public boolean stores(EventHandler<? super T> eventHandler, boolean bl) {
            return bl == this.isFilter() && this.eventHandler == eventHandler;
        }

        @Override
        public boolean isFilter() {
            return false;
        }

        @Override
        public void handleBubblingEvent(T t2) {
            this.eventHandler.handle(t2);
        }

        @Override
        public void handleCapturingEvent(T t2) {
        }

        @Override
        public boolean isDisconnected() {
            return false;
        }
    }

    private static final class WeakEventFilterRecord<T extends Event>
    extends EventProcessorRecord<T> {
        private final WeakEventHandler<? super T> weakEventFilter;

        public WeakEventFilterRecord(WeakEventHandler<? super T> weakEventHandler) {
            this.weakEventFilter = weakEventHandler;
        }

        @Override
        public boolean stores(EventHandler<? super T> eventHandler, boolean bl) {
            return bl == this.isFilter() && this.weakEventFilter == eventHandler;
        }

        @Override
        public boolean isFilter() {
            return true;
        }

        @Override
        public void handleBubblingEvent(T t2) {
        }

        @Override
        public void handleCapturingEvent(T t2) {
            this.weakEventFilter.handle(t2);
        }

        @Override
        public boolean isDisconnected() {
            return this.weakEventFilter.wasGarbageCollected();
        }
    }

    private static final class NormalEventFilterRecord<T extends Event>
    extends EventProcessorRecord<T> {
        private final EventHandler<? super T> eventFilter;

        public NormalEventFilterRecord(EventHandler<? super T> eventHandler) {
            this.eventFilter = eventHandler;
        }

        @Override
        public boolean stores(EventHandler<? super T> eventHandler, boolean bl) {
            return bl == this.isFilter() && this.eventFilter == eventHandler;
        }

        @Override
        public boolean isFilter() {
            return true;
        }

        @Override
        public void handleBubblingEvent(T t2) {
        }

        @Override
        public void handleCapturingEvent(T t2) {
            this.eventFilter.handle(t2);
        }

        @Override
        public boolean isDisconnected() {
            return false;
        }
    }
}

