package com.healthcare.concurrent;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the per-slot lock that prevents two patients booking the same time slot at once.
 */
class SlotLockManagerTest {

    @Test
    @DisplayName("Only one of 10 simultaneous patients can lock the same slot")
    void onlyOneThreadWinsTheSlot() throws Exception {
        int slotId = 9_001;
        int patients = 10;
        ExecutorService pool = Executors.newFixedThreadPool(patients);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger winners = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < patients; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                if (SlotLockManager.tryLock(slotId, 50, TimeUnit.MILLISECONDS)) {
                    winners.incrementAndGet();
                    release.await();               // hold the lock while the others try
                    SlotLockManager.unlock(slotId);
                }
                return null;
            }));
        }
        start.countDown();
        Thread.sleep(300);                         // let every thread attempt the lock
        release.countDown();
        for (Future<?> f : futures) f.get(5, TimeUnit.SECONDS);
        pool.shutdown();

        assertEquals(1, winners.get());
    }

    @Test
    @DisplayName("A slot can be booked again after the lock is released")
    void lockCanBeReacquiredAfterUnlock() throws Exception {
        int slotId = 9_002;
        assertTrue(SlotLockManager.tryLock(slotId, 10, TimeUnit.MILLISECONDS));
        SlotLockManager.unlock(slotId);

        // a different thread must now be able to take it
        Future<Boolean> other = Executors.newSingleThreadExecutor()
                .submit(() -> {
                    boolean ok = SlotLockManager.tryLock(slotId, 10, TimeUnit.MILLISECONDS);
                    SlotLockManager.unlock(slotId);
                    return ok;
                });
        assertTrue(other.get(2, TimeUnit.SECONDS));
    }

    @Test
    @DisplayName("Different slots never block each other")
    void differentSlotsAreIndependent() throws Exception {
        assertTrue(SlotLockManager.tryLock(9_003, 10, TimeUnit.MILLISECONDS));
        Future<Boolean> other = Executors.newSingleThreadExecutor()
                .submit(() -> {
                    boolean ok = SlotLockManager.tryLock(9_004, 10, TimeUnit.MILLISECONDS);
                    SlotLockManager.unlock(9_004);
                    return ok;
                });
        assertTrue(other.get(2, TimeUnit.SECONDS));
        SlotLockManager.unlock(9_003);
    }

    @Test
    @DisplayName("A thread that does not hold the lock cannot release it")
    void nonOwnerCannotUnlock() throws Exception {
        int slotId = 9_005;
        assertTrue(SlotLockManager.tryLock(slotId, 10, TimeUnit.MILLISECONDS));
        ExecutorService other = Executors.newSingleThreadExecutor();
        other.submit(() -> SlotLockManager.unlock(slotId)).get();
        Future<Boolean> attempt = other.submit(() -> SlotLockManager.tryLock(slotId, 10, TimeUnit.MILLISECONDS));
        assertFalse(attempt.get(2, TimeUnit.SECONDS), "lock should still be held by the first thread");
        other.shutdown();
        SlotLockManager.unlock(slotId);
    }
}
