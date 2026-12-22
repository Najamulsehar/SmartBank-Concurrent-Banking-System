package com.smartbank.concurrency;

import com.smartbank.database.DBConnection;
import com.smartbank.service.TransactionService;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

final class StressSupport {
    static final int THREADS=10, OPS=10;
    static final BigDecimal ONE=new BigDecimal("1.00"), TOTAL=new BigDecimal("100.00");
    static final int SENDER=Integer.parseInt(System.getProperty("smartbank.stress.sender","0"));
    static final int RECEIVER=Integer.parseInt(System.getProperty("smartbank.stress.receiver","0"));
    static void configured(){assertTrue(SENDER>0,"Set -Dsmartbank.stress.sender to a dedicated ACTIVE account ID.");assertTrue(RECEIVER>0&&RECEIVER!=SENDER,"Set -Dsmartbank.stress.receiver to a second dedicated ACTIVE account ID.");}
    static BigDecimal balance(int id)throws SQLException{try(Connection c=DBConnection.getConnection();PreparedStatement p=c.prepareStatement("SELECT balance FROM accounts WHERE account_id=? AND status='ACTIVE'")){p.setInt(1,id);try(ResultSet r=p.executeQuery()){assertTrue(r.next(),"Account is missing or not ACTIVE: "+id);return r.getBigDecimal(1);}}}
    static int concurrent(Callable<?> op)throws Exception{ExecutorService pool=Executors.newFixedThreadPool(THREADS);CountDownLatch ready=new CountDownLatch(THREADS),start=new CountDownLatch(1);AtomicInteger success=new AtomicInteger();List<Future<?>> fs=new ArrayList<>();try{for(int i=0;i<THREADS;i++)fs.add(pool.submit(()->{ready.countDown();start.await();for(int j=0;j<OPS;j++){op.call();success.incrementAndGet();}return null;}));assertTrue(ready.await(20,TimeUnit.SECONDS));start.countDown();for(Future<?> f:fs)f.get(120,TimeUnit.SECONDS);return success.get();}finally{pool.shutdownNow();pool.awaitTermination(10,TimeUnit.SECONDS);}}
    static void deposits(int account,BigDecimal amount)throws Exception{TransactionService s=new TransactionService();concurrent(()->s.deposit(account,amount,"SCD concurrent stress deposit"));}
    static void withdrawals(int account,BigDecimal amount)throws Exception{TransactionService s=new TransactionService();concurrent(()->s.withdraw(account,amount,"SCD concurrent stress withdrawal"));}
    static void transfers(int from,int to,BigDecimal amount)throws Exception{TransactionService s=new TransactionService();concurrent(()->s.transfer(from,to,amount,"SCD concurrent stress transfer"));}
    private StressSupport(){}
}
