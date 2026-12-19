package art.arcane.auram.client.launch;

import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class LoadingWorkTest {
    @Test(timeout = 5000)
    public void servicesProgressOnTheOwnerBeforeReturningTheDetachedResult() {
        Thread owner = Thread.currentThread();
        CountDownLatch refreshed = new CountDownLatch(2);
        Object output = new Object();
        Object result = LoadingWork.solve(() -> {
            assertNotSame(owner, Thread.currentThread());
            try {
                assertTrue(refreshed.await(3, TimeUnit.SECONDS));
            } catch (InterruptedException failure) {
                throw new AssertionError(failure);
            }
            return output;
        }, () -> {
            assertSame(owner, Thread.currentThread());
            refreshed.countDown();
        });
        assertSame(output, result);
    }

    @Test
    public void restoresInterruptAndRethrowsTheOriginalFailure() {
        IllegalStateException failure = new IllegalStateException();
        Thread.currentThread().interrupt();
        try {
            assertSame(failure, assertThrows(IllegalStateException.class,
                    () -> LoadingWork.solve(() -> { throw failure; }, () -> {})));
        } finally {
            assertTrue(Thread.interrupted());
        }
        AssertionError error = new AssertionError();
        assertSame(error, assertThrows(AssertionError.class,
                () -> LoadingWork.solve(() -> { throw error; }, () -> {})));
    }
}
