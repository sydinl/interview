package com.example.bankinterview.service;

import com.example.bankinterview.dto.AccountTxnBatchDto;
import com.example.bankinterview.repository.AccountRepository;
import com.example.bankinterview.repository.AccountTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 面试者实现：账户头 + 交易明细落库，保证事务与 txn_ref 幂等。
 */
@Service
@RequiredArgsConstructor
public class AccountTxnIngestService {

    private final AccountRepository accountRepository;
    private final AccountTransactionRepository accountTransactionRepository;

    @Transactional
    public void ingest(AccountTxnBatchDto dto) {
        // TODO 面试者:
        // 1. 校验 dto 必填字段与 transactions 非空
        // 2. 按 accountNo findByAccountNo；不存在则创建 Account（openedAt、status 等）
        // 3. 对每条明细：若 txn_ref 已存在则跳过；否则 new AccountTransaction 并关联 Account，保存
        // 4. 可使用 accountRepository.save(account) 级联保存，或自行拆分调用
        throw new UnsupportedOperationException("请实现 AccountTxnIngestService.ingest — 详见 INTERVIEW.md");
    }
}
