package art.arcane.auram.client.launch;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

public final class LoadingWork {
    private LoadingWork() {}

    public static <Result> Result solve(Supplier<Result> calculation, Runnable refresh) {
        FutureTask<Result> task = new FutureTask<>(calculation::get);
        Thread worker = new Thread(task, "Auram loading EMC solve");
        worker.setDaemon(true);
        worker.start();
        boolean interrupted = false;
        try {
            while (true) {
                try {
                    return task.get(75, TimeUnit.MILLISECONDS);
                } catch (TimeoutException busy) {
                    refresh.run();
                } catch (InterruptedException interrupt) {
                    interrupted = true;
                } catch (ExecutionException failure) {
                    if (failure.getCause() instanceof Error error) throw error;
                    if (failure.getCause() instanceof RuntimeException runtime) throw runtime;
                    throw new IllegalStateException(failure.getCause());
                }
            }
        } finally {
            if (interrupted) Thread.currentThread().interrupt();
        }
    }
}
