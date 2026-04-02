package com.example.bankinterview.repository;

import com.example.bankinterview.domain.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long> {

    boolean existsByTxnRef(String txnRef);
}
