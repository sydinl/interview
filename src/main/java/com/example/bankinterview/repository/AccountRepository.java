package com.example.bankinterview.repository;

import com.example.bankinterview.domain.Account;
import com.example.bankinterview.domain.TxnType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNo(String accountNo);

    @Query(
            "select a.customerId, sum(t.amount) from Account a join a.transactions t "
                    + "where t.txnType = :credit group by a.customerId order by a.customerId")
    List<Object[]> sumCreditAmountByCustomer(@Param("credit") TxnType credit);
}
