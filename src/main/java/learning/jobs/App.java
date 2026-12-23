package learning.jobs;

import java.util.List;
import java.util.concurrent.Future;
public final class App{
    public static void main(String[] args)throws Exception{
        // try-with-resources closes the executor even on exception.
        try(JobProcessor jobs=new JobProcessor(2,4)){
            List<Future<JobProcessor.Result<Integer>>> results=List.of(
                    jobs.submit("square-3",()->3*3),
                    jobs.submit("square-5",()->5*5),
                    jobs.submit("fail",()->{throw new IllegalStateException("simulated");}));
            for(var future:results)System.out.println(future.get());
        }
    }
}
