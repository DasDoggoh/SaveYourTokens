package com.saveyourtokens.concurrency;

import com.saveyourtokens.config.AppConfig;
import com.saveyourtokens.conversion.ConversionPipeline;
import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.ConversionResult;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Manages a bounded thread pool for parallel PDF conversion.
 *
 * <p>Pool size matches {@link Runtime#availableProcessors()} — PDF parsing is CPU+IO bound;
 * adding more threads than cores yields diminishing returns. CallerRunsPolicy provides
 * natural backpressure if the queue fills up (more than 100 pending jobs).
 */
public class ConversionExecutor {

    private final ThreadPoolExecutor pool;
    private final ConversionPipeline pipeline;
    private final Map<ConversionJob, Future<ConversionResult>> activeFutures =
            new ConcurrentHashMap<>();

    public ConversionExecutor(AppConfig config) {
        int threads = Math.max(1, Runtime.getRuntime().availableProcessors());
        this.pool = new ThreadPoolExecutor(
                threads, threads,
                60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(100),
                r -> {
                    Thread t = new Thread(r);
                    t.setName("converter-" + t.getId());
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.CallerRunsPolicy());
        this.pipeline = new ConversionPipeline(config);
    }

    /**
     * Submits all jobs for conversion. Returns a future per job; futures complete
     * (exceptionally or normally) after the conversion finishes.
     */
    public List<CompletableFuture<ConversionResult>> submitAll(
            List<ConversionJob> jobs,
            Consumer<ProgressEvent> progressCallback) {
        return jobs.stream()
                .map(job -> submitOne(job, progressCallback))
                .toList();
    }

    public void cancel(ConversionJob job) {
        job.cancel();
        Future<ConversionResult> future = activeFutures.remove(job);
        if (future != null) future.cancel(true);
    }

    public void cancelAll() {
        activeFutures.forEach((job, future) -> {
            job.cancel();
            future.cancel(true);
        });
        activeFutures.clear();
    }

    public void shutdown() {
        pool.shutdown();
    }

    private CompletableFuture<ConversionResult> submitOne(
            ConversionJob job, Consumer<ProgressEvent> progressCallback) {
        JobTask task = new JobTask(job, pipeline, progressCallback);
        CompletableFuture<ConversionResult> future = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return task.call();
                    } catch (Exception e) {
                        throw new CompletionException(e);
                    }
                },
                pool);
        activeFutures.put(job, future);
        future.whenComplete((result, ex) -> activeFutures.remove(job));
        return future;
    }
}
