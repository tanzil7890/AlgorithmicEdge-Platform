package com.trading.hft_application.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Bounded, thread-safe window of the most recent ticks for one symbol.
 * Writers and readers share one monitor; readers get an immutable copy in arrival order,
 * so signal calculations never iterate a collection that another thread is changing.
 */
public class PriceHistory {

    private final int capacity;
    private final Deque<MarketTick> ticks = new ArrayDeque<>();

    public PriceHistory(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    public synchronized void add(MarketTick tick) {
        ticks.addLast(tick);
        if (ticks.size() > capacity) {
            ticks.removeFirst();
        }
    }

    public synchronized int size() {
        return ticks.size();
    }

    /** Oldest first. */
    public List<MarketTick> snapshot() {
        synchronized (this) {
            return List.copyOf(new ArrayList<>(ticks));
        }
    }
}
