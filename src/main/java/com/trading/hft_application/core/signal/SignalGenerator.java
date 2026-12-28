package com.trading.hft_application.core.signal;



import com.trading.hft_application.model.MarketTick;
import com.trading.hft_application.model.OrderBook;

import java.util.List;

/**
 * Responsible for generating trading signals based on market data
 */
public class SignalGenerator {
    private final double SIGNAL_THRESHOLD;

    public SignalGenerator(double signalThreshold) {
        this.SIGNAL_THRESHOLD = signalThreshold;
    }

    /**
     * Calculates combined trading signal from multiple strategies
     */
    public double calculateCombinedSignal(List<MarketTick> history, OrderBook book) {
        if (history == null || history.size() < 2 || book == null) {
            return 0.0;
        }

        double midPrice = (book.getAsk() + book.getBid()) / 2.0;

        // Statistical arbitrage signal
        double statArbSignal = calculateStatArbSignal(history, midPrice);

        // Mean reversion signal
        double meanReversionSignal = calculateMeanReversionSignal(history, midPrice);

        // Momentum signal
        double momentumSignal = calculateMomentumSignal(history);

        // Combine signals with weights
        return 0.4 * statArbSignal + 0.4 * meanReversionSignal + 0.2 * momentumSignal;
    }

    /**
     * Determines if signal is strong enough to trade
     */
    public boolean isSignalActionable(double signal) {
        return Math.abs(signal) > SIGNAL_THRESHOLD;
    }

    /**
     * Calculates statistical arbitrage signal
     */
    public double calculateStatArbSignal(List<MarketTick> history, double currentPrice) {
        // Simple moving average calculation
        double sum = history.stream()
                .mapToDouble(tick -> (tick.getBid() + tick.getAsk()) / 2.0)
                .sum();

        double movingAverage = sum / history.size();

        // Deviation from moving average as signal
        return (movingAverage - currentPrice) / currentPrice;
    }

    /**
     * Calculates mean reversion signal
     */
    public double calculateMeanReversionSignal(List<MarketTick> history, double currentPrice) {
        // Z-score based mean reversion
        double[] prices = history.stream()
                .mapToDouble(tick -> (tick.getBid() + tick.getAsk()) / 2.0)
                .toArray();

        double mean = 0.0;
        for (double price : prices) {
            mean += price;
        }
        mean /= prices.length;

        double stdDev = 0.0;
        for (double price : prices) {
            stdDev += Math.pow(price - mean, 2);
        }
        stdDev = Math.sqrt(stdDev / (prices.length - 1));

        if (stdDev == 0) {
            return 0;
        }

        // Z-score
        return (mean - currentPrice) / stdDev;
    }

    /**
     * Calculates momentum signal
     */
    public double calculateMomentumSignal(List<MarketTick> history) {
        // Momentum: newest 10% of the window against the oldest 10% (history is in arrival order)
        int n = history.size();
        if (n < 10) {
            return 0;
        }
        int window = Math.max(1, n / 10);
        double recentAvg = averageMid(history.subList(n - window, n));
        double olderAvg = averageMid(history.subList(0, window));

        // Return normalized momentum
        return (recentAvg - olderAvg) / olderAvg;
    }

    /**
     * Calculates volatility for a specific symbol
     */
    public double calculateVolatility(List<MarketTick> history) {
        if (history == null || history.size() < 2) {
            return 0.001;
        }

        double[] prices = history.stream()
                .mapToDouble(tick -> (tick.getBid() + tick.getAsk()) / 2.0)
                .toArray();

        double sum = 0.0;
        double mean = 0.0;

        // Calculate mean
        for (double price : prices) {
            mean += price;
        }
        mean /= prices.length;

        // Calculate variance
        for (double price : prices) {
            sum += Math.pow(price - mean, 2);
        }

        double vol = Math.sqrt(sum / (prices.length - 1));

        // Return normalized volatility
        return vol / mean;
    }

    private double averageMid(List<MarketTick> ticks) {
        return ticks.stream()
                .mapToDouble(tick -> (tick.getBid() + tick.getAsk()) / 2.0)
                .average()
                .orElse(0.0);
    }
}
