package com.trading.hft_application;

import com.trading.hft_application.core.HFTAlgorithm;
import com.trading.hft_application.core.risk.RiskManager;
import com.trading.hft_application.model.MarketTick;
import com.trading.hft_application.model.Position;
import com.trading.hft_application.model.PriceHistory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConcurrencyTests {

    private static void inParallel(int threads, Runnable task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(task));
            }
            for (Future<?> future : futures) {
                future.get();
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void priceHistoryStaysBoundedWhileReadAndWritten() throws Exception {
        PriceHistory history = new PriceHistory(100);
        inParallel(8, () -> {
            for (int i = 0; i < 5_000; i++) {
                history.add(new MarketTick("X", i, i + 1, 1, 1));
                assertTrue(history.snapshot().size() <= 100);
            }
        });
        assertEquals(100, history.size());
    }

    @Test
    void positionAndProfitSurviveConcurrentFills() throws Exception {
        Position position = new Position("X", 0, 0);
        RiskManager risk = new RiskManager(1e9, 1e9, 1e9);
        inParallel(8, () -> {
            for (int i = 0; i < 10_000; i++) {
                position.updatePosition(1, 10);
                risk.updatePnL(1);
            }
        });
        assertEquals(80_000, position.getSize(), 1e-9);
        assertEquals(10, position.getAvgPrice(), 1e-9);
        assertEquals(80_000, risk.getPnlToday(), 1e-9);
    }

    @Test
    void realizesProfitOnPartialCloseAndFlip() {
        Position position = new Position("X", 0, 0);
        position.updatePosition(10, 100);
        assertEquals(40, position.updatePosition(-4, 110), 1e-9);
        assertEquals(6, position.getSize(), 1e-9);
        assertEquals(100, position.getAvgPrice(), 1e-9);
        assertEquals(60, position.updatePosition(-10, 110), 1e-9);
        assertEquals(-4, position.getSize(), 1e-9);
        assertEquals(110, position.getAvgPrice(), 1e-9);
    }

    @Test
    void engineCanBeRestarted() throws Exception {
        HFTAlgorithm engine = new HFTAlgorithm();
        engine.addMarketDataFeed("BTC-USD", 50_000, 50_001);
        for (int run = 0; run < 2; run++) {
            long before = (long) engine.getPerformanceMetrics().get("messageCount");
            engine.start();
            Thread.sleep(200);
            engine.stop();
            assertTrue((long) engine.getPerformanceMetrics().get("messageCount") > before);
            assertTrue(engine.getActiveOrders().isEmpty());
        }
    }
}
