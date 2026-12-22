package com.smartbank.concurrency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
@EnabledIfSystemProperty(named="smartbank.runStressTests",matches="true")
class ConcurrentDepositTest {
 @Test void tenThreadsPerformOneHundredDepositsWithoutLostUpdates() throws Exception {
  StressSupport.configured();BigDecimal before=StressSupport.balance(StressSupport.SENDER);
  assertEquals(100,StressSupport.concurrent(()->new com.smartbank.service.TransactionService().deposit(StressSupport.SENDER,StressSupport.ONE,"Concurrent deposit test")));
  assertEquals(before.add(StressSupport.TOTAL),StressSupport.balance(StressSupport.SENDER));
  StressSupport.withdrawals(StressSupport.SENDER,StressSupport.ONE);
  assertEquals(before,StressSupport.balance(StressSupport.SENDER));
 }
}
