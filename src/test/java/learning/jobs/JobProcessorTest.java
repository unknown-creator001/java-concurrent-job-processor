package learning.jobs;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JobProcessorTest {
    @Test void returnsValuesAndCapturesTaskFailures()throws Exception{
        try(var processor=new JobProcessor(2,2)){
            var one=processor.submit("sum",()->2+3);
            var bad=processor.submit("bad",()->{throw new IllegalStateException();});
            assertEquals(5,one.get(2,TimeUnit.SECONDS).value());
            assertTrue(one.get().success());assertFalse(bad.get(2,TimeUnit.SECONDS).success());
        }
    }
    @Test void boundsQueueAndRejectsOverload()throws Exception{
        CountDownLatch started=new CountDownLatch(1),release=new CountDownLatch(1);
        try(var processor=new JobProcessor(1,1)){
            var first=processor.submit("running",()->{started.countDown();release.await();return 1;});
            try{
                assertTrue(started.await(2,TimeUnit.SECONDS));
                var queued=processor.submit("queued",()->2);
                assertEquals(1,processor.queued());
                assertThrows(RejectedExecutionException.class,()->processor.submit("excess",()->3));
                release.countDown();
                assertEquals(1,first.get(2,TimeUnit.SECONDS).value());
                assertEquals(2,queued.get(2,TimeUnit.SECONDS).value());
            }finally{release.countDown();}
        }
    }
    @Test void closeRejectsNewWork(){
        var processor=new JobProcessor(1,1);processor.close();
        assertThrows(RejectedExecutionException.class,()->processor.submit("late",()->1));
    }
    @Test void atomicCounterAvoidsLostUpdates()throws Exception{
        AtomicInteger count=new AtomicInteger();
        try(var processor=new JobProcessor(2,20)){
            var results=new java.util.ArrayList<Future<JobProcessor.Result<Integer>>>();
            for(int i=0;i<20;i++)results.add(processor.submit("job"+i,count::incrementAndGet));
            for(var result:results)assertTrue(result.get(2,TimeUnit.SECONDS).success());
            assertEquals(20,count.get());
        }
    }
}
