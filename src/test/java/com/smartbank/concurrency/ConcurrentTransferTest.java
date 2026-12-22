package com.smartbank.concurrency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
@EnabledIfSystemProperty(named="smartbank.runStressTests",matches="true")
class ConcurrentTransferTest {
 @Test void concurrentTransfersUpdateBothAccountsAtomically() throws Exception {
  StressSupport.configured();BigDecimal from=StressSupport.balance(StressSupport.SENDER),to=StressSupport.balance(StressSupport.RECEIVER);assertTrue(from.compareTo(StressSupport.TOTAL)>=0,"Sender test account needs at least PKR 100.");
  StressSupport.transfers(StressSupport.SENDER,StressSupport.RECEIVER,StressSupport.ONE);
  assertEquals(from.subtract(StressSupport.TOTAL),StressSupport.balance(StressSupport.SENDER));assertEquals(to.add(StressSupport.TOTAL),StressSupport.balance(StressSupport.RECEIVER));
  StressSupport.transfers(StressSupport.RECEIVER,StressSupport.SENDER,StressSupport.ONE);
  assertEquals(from,StressSupport.balance(StressSupport.SENDER));assertEquals(to,StressSupport.balance(StressSupport.RECEIVER));
 }
}
