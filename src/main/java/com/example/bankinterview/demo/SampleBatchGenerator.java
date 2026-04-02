package com.example.bankinterview.demo;

import com.example.bankinterview.domain.AccountType;
import com.example.bankinterview.domain.TxnType;
import com.example.bankinterview.dto.AccountTxnBatchDto;
import com.example.bankinterview.dto.TransactionLineDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class SampleBatchGenerator {

    private static final String[] NARRATIVES = {
            "工资", "ATM取款", "转账", "消费", "利息", "手续费", "网银转账", "代扣"
    };

    /**
     * 生成一条与 Kafka / HTTP 演示一致的随机批次（账号、客户、流水号、金额等均随机）。
     */
    public AccountTxnBatchDto nextBatch() {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        AccountTxnBatchDto dto = new AccountTxnBatchDto();
        dto.setAccountNo(randomDigits(16));
        dto.setCustomerId("C" + r.nextInt(10000, 100000));
        dto.setCurrency("CNY");
        dto.setAccountType(r.nextBoolean() ? AccountType.SAVINGS : AccountType.CURRENT);

        int transactionCount = r.nextInt(1, 5);
        List<TransactionLineDto> transactions = new ArrayList<>(transactionCount);
        for (int i = 0; i < transactionCount; i++) {
            TransactionLineDto line = new TransactionLineDto();
            line.setTxnRef("TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
            line.setTxnType(r.nextBoolean() ? TxnType.CREDIT : TxnType.DEBIT);
            line.setAmount(
                    BigDecimal.valueOf(r.nextDouble(1.0, 50_000.0)).setScale(2, RoundingMode.HALF_UP));
            line.setValueDate(LocalDate.now(ZoneOffset.UTC).minusDays(r.nextInt(0, 31)));
            line.setNarrative(NARRATIVES[r.nextInt(NARRATIVES.length)]);
            transactions.add(line);
        }
        dto.setTransactions(transactions);
        return dto;
    }

    private static String randomDigits(int len) {
        StringBuilder sb = new StringBuilder(len);
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int i = 0; i < len; i++) {
            sb.append(r.nextInt(10));
        }
        return sb.toString();
    }
}
