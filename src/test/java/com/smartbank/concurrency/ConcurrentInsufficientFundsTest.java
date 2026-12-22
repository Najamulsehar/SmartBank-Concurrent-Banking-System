package com.smartbank.concurrency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.math.BigDecimal;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
@EnabledIfSystemProperty(named="smartbank.runStressTests",matches="true")
class ConcurrentInsufficientFundsTest {
 @Test void simultaneousOverdraftAttemptsAreRejectedAndBalanceIsUnchanged() throws Exception {
  StressSupport.configured();BigDecimal before=StressSupport.balance(StressSupport.SENDER);BigDecimal impossible=before.add(new BigDecimal("1.00"));
  ExecutorService pool=Executors.newFixedThreadPool(StressSupport.THREADS);CountDownLatch ready=new CountDownLatch(StressSupport.THREADS),start=new CountDownLatch(1);AtomicInteger rejected=new AtomicInteger();
  try{for(int i=0;i<StressSupport.THREADS;i++)pool.submit(()->{ready.countDown();start.await();try{new com.smartbank.service.TransactionService().withdraw(StressSupport.SENDER,impossible,"Concurrent insufficient funds test");}catch(IllegalArgumentException expected){rejected.incrementAndGet();}return null;});assertTrue(ready.await(20,TimeUnit.SECONDS));start.countDown();pool.shutdown();assertTrue(pool.awaitTermination(120,TimeUnit.SECONDS));assertEquals(StressSupport.THREADS,rejected.get());assertEquals(before,StressSupport.balance(StressSupport.SENDER));}finally{pool.shutdownNow();}
 }
}
