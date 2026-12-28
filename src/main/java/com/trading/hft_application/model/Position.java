package com.trading.hft_application.model;

/**
 * Represents a trading position for a specific symbol
 */
public class Position {
    private final String symbol;
    private double size;
    private double avgPrice;
    private double lastTradeProfit;
    private double totalProfit;

    public Position(String symbol, double size, double avgPrice) {
        this.symbol = symbol;
        this.size = size;
        this.avgPrice = avgPrice;
        this.lastTradeProfit = 0.0;
        this.totalProfit = 0.0;
    }

    /**
     * Applies a fill (positive size buys, negative sells) using average-cost accounting.
     *
     * @return profit or loss realized by this fill
     */
    public synchronized double updatePosition(double delta, double price) {
        double realized = 0.0;
        double updated = size + delta;
        if (size == 0 || Math.signum(size) == Math.signum(delta)) {
            if (updated != 0) {
                avgPrice = (size * avgPrice + delta * price) / updated;
            }
        } else {
            double closed = Math.min(Math.abs(delta), Math.abs(size));
            realized = closed * Math.signum(size) * (price - avgPrice);
            if (updated == 0) {
                avgPrice = 0.0;
            } else if (Math.signum(updated) != Math.signum(size)) {
                avgPrice = price;
            }
        }
        size = updated;
        lastTradeProfit = realized;
        totalProfit += realized;
        return realized;
    }

    public String getSymbol() {
        return symbol;
    }

    public synchronized double getSize() {
        return size;
    }

    public synchronized double getAvgPrice() {
        return avgPrice;
    }

    public synchronized double getLastTradeProfit() {
        return lastTradeProfit;
    }

    public synchronized double getTotalProfit() {
        return totalProfit;
    }

    public synchronized double getCurrentValue(double currentPrice) {
        return size * currentPrice;
    }

    public synchronized double getUnrealizedPnL(double currentPrice) {
        return size * (currentPrice - avgPrice);
    }

    @Override
    public synchronized String toString() {
        return "Position{" +
                "symbol='" + symbol + '\'' +
                ", size=" + size +
                ", avgPrice=" + avgPrice +
                ", totalProfit=" + totalProfit +
                '}';
    }
}
