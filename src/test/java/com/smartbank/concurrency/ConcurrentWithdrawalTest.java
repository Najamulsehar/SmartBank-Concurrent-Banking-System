package com.smartbank.concurrency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
@EnabledIfSystemProperty(named="smartbank.runStressTests",matches="true")
class ConcurrentWithdrawalTest {
 @Test void tenThreadsPerformOneHundredWithdrawalsWithoutNegativeBalance() throws Exception {
  StressSupport.configured();BigDecimal before=StressSupport.balance(StressSupport.SENDER);assertTrue(before.compareTo(StressSupport.TOTAL)>=0,"Sender test account needs at least PKR 100.");
  StressSupport.withdrawals(StressSupport.SENDER,StressSupport.ONE);
  assertEquals(before.subtract(StressSupport.TOTAL),StressSupport.balance(StressSupport.SENDER));
  StressSupport.deposits(StressSupport.SENDER,StressSupport.ONE);
  assertEquals(before,StressSupport.balance(StressSupport.SENDER));
 }
}
