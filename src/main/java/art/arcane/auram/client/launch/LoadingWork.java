package art.arcane.auram.client.launch;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

public final class LoadingWork {
    private static final ThreadLocal<Runnable> SOLVER_PASS = new ThreadLocal<>();

    private LoadingWork() {}

    public static void completedPass() {
        Runnable progress = SOLVER_PASS.get();
        if (progress != null) progress.run();
    }

    public static <Result> Result solve(Supplier<Result> calculation, Runnable refresh, Runnable progress) {
        FutureTask<Result> task = new FutureTask<>(() -> {
            SOLVER_PASS.set(progress);
            try {
                return calculation.get();
            } finally {
                SOLVER_PASS.remove();
            }
        });
        Thread worker = new Thread(task, "Auram loading EMC solve");
        worker.setDaemon(true);
        worker.start();
        return await(task, refresh);
    }

    public static <Result> Result await(Future<Result> task, Runnable refresh) {
        boolean interrupted = false;
        Throwable redrawFailure = null;
        try {
            while (true) {
                try {
                    Result result = task.get(75, TimeUnit.MILLISECONDS);
                    if (redrawFailure instanceof RuntimeException failure) throw failure;
                    if (redrawFailure instanceof Error error) throw error;
                    return result;
                } catch (TimeoutException busy) {
                    if (redrawFailure == null) {
                        try {
                            refresh.run();
                        } catch (RuntimeException | Error failure) {
                            redrawFailure = failure;
                        }
                    }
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
