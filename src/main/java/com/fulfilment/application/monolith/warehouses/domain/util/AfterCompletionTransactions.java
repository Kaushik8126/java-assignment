package com.fulfilment.application.monolith.warehouses.domain.util;

import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.TransactionManager;
import jakarta.ws.rs.WebApplicationException;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AfterCompletionTransactions {

    private final TransactionManager transactionManager;

    public AfterCompletionTransactions(TransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public void afterCommit(Runnable action) {
        try {
            transactionManager.getTransaction().registerSynchronization(
                    new Synchronization() {
                        @Override
                        public void beforeCompletion() {
                        }

                        @Override
                        public void afterCompletion(int status) {
                            if (status == Status.STATUS_COMMITTED) {
                                action.run();
                            }
                        }
                    });
        } catch (Exception e) {
            throw new WebApplicationException(e);
        }
    }
}
