package art.arcane.auram.client.launch;

import org.junit.Test;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class LoadingWorkTest {
    @Test(timeout = 5000)
    public void servicesProgressOnTheOwnerWhileWaitingForABatch() {
        Thread owner = Thread.currentThread();
        CountDownLatch refreshed = new CountDownLatch(2);
        Object output = new Object();
        var task = CompletableFuture.supplyAsync(() -> {
            assertNotSame(owner, Thread.currentThread());
            try {
                assertTrue(refreshed.await(3, TimeUnit.SECONDS));
            } catch (InterruptedException failure) {
                throw new AssertionError(failure);
            }
            return output;
        });
        Object result = LoadingWork.await(task, () -> {
            assertSame(owner, Thread.currentThread());
            refreshed.countDown();
        });
        assertSame(output, result);
    }

    @Test(timeout = 5000)
    public void restoresInterruptAndRethrowsTheOriginalFailure() {
        IllegalStateException failure = new IllegalStateException();
        var pending = new CompletableFuture<Void>();
        Thread.currentThread().interrupt();
        try {
            assertSame(failure, assertThrows(IllegalStateException.class,
                    () -> LoadingWork.await(pending, () -> pending.completeExceptionally(failure))));
        } finally {
            assertTrue(Thread.interrupted());
        }
        AssertionError error = new AssertionError();
        assertSame(error, assertThrows(AssertionError.class,
                () -> LoadingWork.await(CompletableFuture.failedFuture(error), () -> {})));
    }

    @Test(timeout = 5000)
    public void neverAbandonsAnActiveBatchOnRedrawFailure() {
        var failure = new IllegalStateException("window lost");
        var release = new CountDownLatch(1);
        var completed = new CountDownLatch(1);
        var task = CompletableFuture.supplyAsync(() -> {
            try {
                assertTrue(release.await(3, TimeUnit.SECONDS));
            } catch (InterruptedException interrupted) {
                throw new AssertionError(interrupted);
            }
            completed.countDown();
            return true;
        });
        assertSame(failure, assertThrows(IllegalStateException.class, () -> LoadingWork.await(task, () -> {
            release.countDown();
            throw failure;
        })));
        assertEquals(0, completed.getCount());
    }

    @Test(timeout = 5000)
    public void waitsForTheOriginalRecipeBatchExactlyOnce() {
        var pool = new ForkJoinPool(1);
        var calls = new AtomicInteger();
        var refreshed = new CountDownLatch(1);
        try {
            var batch = pool.submit(() -> {
                assertSame(pool, ForkJoinTask.getPool());
                assertTrue(refreshed.await(3, TimeUnit.SECONDS));
                return calls.incrementAndGet();
            });
            assertEquals(Integer.valueOf(1), LoadingWork.await(batch, refreshed::countDown));
            assertEquals(1, calls.get());
            var cancelled = ForkJoinTask.adapt(() -> fail("cancelled batch ran"));
            cancelled.cancel(false);
            assertThrows(CancellationException.class, () -> LoadingWork.await(cancelled, () -> fail("unexpected redraw")));
        } finally {
            pool.shutdownNow();
        }
    }
}
