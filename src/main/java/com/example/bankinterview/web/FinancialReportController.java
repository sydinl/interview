package com.example.bankinterview.web;

import com.example.bankinterview.domain.TxnType;
import com.example.bankinterview.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class FinancialReportController {

    private final AccountRepository accountRepository;

    /**
     * Read-only aggregate aligned with the SQL interview task (credit totals by customer).
     */
    @GetMapping("/summary-by-customer")
    public List<CustomerCreditSummary> summaryByCustomer() {
        return accountRepository.sumCreditAmountByCustomer(TxnType.CREDIT).stream()
                .map(row -> new CustomerCreditSummary((String) row[0], (BigDecimal) row[1]))
                .toList();
    }
}
