package learning.jobs;

import java.util.List;
import java.util.concurrent.*;

/**
 * Fixed workers + bounded queue. Unlike an unbounded executor, saturation
 * rejects new work so memory use does not grow indefinitely.
 */
public final class JobProcessor implements AutoCloseable {
    public record Result<T>(String id,boolean success,T value,String error){}
    private final ThreadPoolExecutor executor;

    public JobProcessor(int workers,int capacity){
        if(workers<1||capacity<1)throw new IllegalArgumentException("Positive limits required");
        // AbortPolicy reports overload with RejectedExecutionException.
        executor=new ThreadPoolExecutor(workers,workers,0L,TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(capacity),new ThreadPoolExecutor.AbortPolicy());
    }

    /**
     * Callable can return a value or throw. The caller receives a Future,
     * not the finished result; get() waits. Each result is independently immutable.
     */
    public <T> Future<Result<T>> submit(String id,Callable<T> task){
        if(id==null||id.isBlank()||task==null)throw new IllegalArgumentException("Job ID and task required");
        return executor.submit(()->{
            try{return new Result<>(id,true,task.call(),null);}
            catch(InterruptedException e){
                // Preserve the signal; the task terminates instead of pretending success.
                Thread.currentThread().interrupt();throw e;
            }catch(Exception e){
                return new Result<>(id,false,null,e.getClass().getSimpleName());
            }
        });
    }

    /** Snapshot metrics are approximate while other threads change the pool. */
    public int queued(){return executor.getQueue().size();}
    public int active(){return executor.getActiveCount();}

    /**
     * Stop acceptance, wait briefly, then interrupt running tasks and cancel
     * queued futures. Never wait indefinitely on a worker that ignores interruption.
     */
    @Override public void close(){
        executor.shutdown();
        try{
            if(!executor.awaitTermination(2,TimeUnit.SECONDS))cancelQueued(executor.shutdownNow());
        }catch(InterruptedException e){
            cancelQueued(executor.shutdownNow());
            Thread.currentThread().interrupt();
        }
    }

    private static void cancelQueued(List<Runnable> tasks){
        for(Runnable task:tasks)if(task instanceof Future<?> future)future.cancel(false);
    }
}
