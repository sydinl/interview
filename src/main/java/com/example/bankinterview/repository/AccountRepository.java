package com.example.bankinterview.repository;

import com.example.bankinterview.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNo(String accountNo);

    // 面试者选做：按 customer_id 汇总 CREDIT 金额（JPQL），供 FinancialReportController 使用
    // @Query("select ...")
    // List<Object[]> sumCreditAmountByCustomer(@Param("credit") TxnType credit);
}
