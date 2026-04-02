package com.example.bankinterview.service;

import com.example.bankinterview.domain.Account;
import com.example.bankinterview.domain.AccountStatus;
import com.example.bankinterview.domain.AccountTransaction;
import com.example.bankinterview.domain.AccountType;
import com.example.bankinterview.dto.AccountTxnBatchDto;
import com.example.bankinterview.dto.TransactionLineDto;
import com.example.bankinterview.repository.AccountRepository;
import com.example.bankinterview.repository.AccountTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AccountTxnIngestService {

    private final AccountRepository accountRepository;
    private final AccountTransactionRepository accountTransactionRepository;

    @Transactional
    public void ingest(AccountTxnBatchDto dto) {
        Objects.requireNonNull(dto.getAccountNo(), "accountNo");
        Objects.requireNonNull(dto.getCustomerId(), "customerId");
        Objects.requireNonNull(dto.getCurrency(), "currency");
        if (dto.getTransactions() == null || dto.getTransactions().isEmpty()) {
            throw new IllegalArgumentException("transactions must not be empty");
        }

        AccountType type = dto.getAccountType() != null ? dto.getAccountType() : AccountType.SAVINGS;

        Account account = accountRepository.findByAccountNo(dto.getAccountNo()).orElseGet(() -> {
            Account a = new Account();
            a.setCustomerId(dto.getCustomerId());
            a.setAccountNo(dto.getAccountNo());
            a.setAccountType(type);
            a.setCurrency(dto.getCurrency());
            a.setOpenedAt(Instant.now());
            a.setStatus(AccountStatus.ACTIVE);
            return a;
        });

        for (TransactionLineDto line : dto.getTransactions()) {
            if (line.getTxnRef() == null || line.getTxnRef().isBlank()) {
                throw new IllegalArgumentException("txnRef required on each line");
            }
            if (line.getTxnType() == null) {
                throw new IllegalArgumentException("txnType required on each line");
            }
            if (line.getAmount() == null) {
                throw new IllegalArgumentException("amount required on each line");
            }
            if (line.getValueDate() == null) {
                throw new IllegalArgumentException("valueDate required on each line");
            }
            if (accountTransactionRepository.existsByTxnRef(line.getTxnRef())) {
                continue;
            }
            AccountTransaction tx = new AccountTransaction();
            tx.setAccount(account);
            tx.setTxnRef(line.getTxnRef());
            tx.setTxnType(line.getTxnType());
            tx.setAmount(line.getAmount());
            tx.setValueDate(line.getValueDate());
            tx.setNarrative(line.getNarrative());
            account.getTransactions().add(tx);
        }

        accountRepository.save(account);
    }
}
