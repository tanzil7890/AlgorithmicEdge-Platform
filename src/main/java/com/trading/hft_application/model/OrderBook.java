package com.trading.hft_application.model;

/**
 * Top of book for one symbol. The quote is an immutable record swapped through a volatile
 * reference, so a reader never sees the bid of one tick with the ask of another.
 */
public class OrderBook {

    public record Quote(double bid, double ask, double bidSize, double askSize) {
        public double mid() {
            return (bid + ask) / 2.0;
        }
    }

    private final String symbol;
    private volatile Quote quote = new Quote(0, 0, 0, 0);

    public OrderBook(String symbol) {
        this.symbol = symbol;
    }

    public void update(MarketTick tick) {
        quote = new Quote(tick.getBid(), tick.getAsk(), tick.getBidSize(), tick.getAskSize());
    }

    /** Use this when more than one field is needed. */
    public Quote getQuote() {
        return quote;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getBid() {
        return quote.bid();
    }

    public double getAsk() {
        return quote.ask();
    }

    public double getBidSize() {
        return quote.bidSize();
    }

    public double getAskSize() {
        return quote.askSize();
    }

    @Override
    public String toString() {
        Quote q = quote;
        return "OrderBook{symbol='" + symbol + "', bid=" + q.bid() + ", ask=" + q.ask() + '}';
    }
}
