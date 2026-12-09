package com.fulfilment.application.monolith.warehouses.domain.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.Transaction;
import jakarta.transaction.TransactionManager;
import jakarta.ws.rs.WebApplicationException;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class AfterCompletionTransactionsTest {

  @Test
  void runsActionOnlyAfterCommit() {
    AtomicInteger callbackStatus = new AtomicInteger(Status.STATUS_UNKNOWN);
    Synchronization[] synchronization = new Synchronization[1];
    AfterCompletionTransactions transactions =
        new AfterCompletionTransactions(transactionManager(synchronization, false));

    transactions.afterCommit(() -> callbackStatus.set(Status.STATUS_COMMITTED));
    synchronization[0].beforeCompletion();
    assertEquals(Status.STATUS_UNKNOWN, callbackStatus.get());
    synchronization[0].afterCompletion(Status.STATUS_ROLLEDBACK);
    assertEquals(Status.STATUS_UNKNOWN, callbackStatus.get());
    synchronization[0].afterCompletion(Status.STATUS_COMMITTED);
    assertEquals(Status.STATUS_COMMITTED, callbackStatus.get());
  }

  @Test
  void wrapsFailureToRegisterSynchronization() {
    AfterCompletionTransactions transactions =
        new AfterCompletionTransactions(transactionManager(null, true));

    assertThrows(WebApplicationException.class, () -> transactions.afterCommit(() -> {}));
  }

  private TransactionManager transactionManager(
      Synchronization[] registeredSynchronization, boolean failToGetTransaction) {
    Transaction transaction =
        (Transaction)
            Proxy.newProxyInstance(
                Transaction.class.getClassLoader(),
                new Class<?>[] {Transaction.class},
                (proxy, method, args) -> {
                  if (method.getName().equals("registerSynchronization")) {
                    registeredSynchronization[0] = (Synchronization) args[0];
                    return null;
                  }
                  return defaultValue(method.getReturnType());
                });
    return (TransactionManager)
        Proxy.newProxyInstance(
            TransactionManager.class.getClassLoader(),
            new Class<?>[] {TransactionManager.class},
            (proxy, method, args) -> {
              if (method.getName().equals("getTransaction")) {
                if (failToGetTransaction) {
                  throw new IllegalStateException("No transaction.");
                }
                return transaction;
              }
              return defaultValue(method.getReturnType());
            });
  }

  private Object defaultValue(Class<?> returnType) {
    if (returnType == boolean.class) {
      return false;
    }
    if (returnType == int.class) {
      return 0;
    }
    if (returnType == long.class) {
      return 0L;
    }
    return null;
  }
}
