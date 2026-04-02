package com.example.bankinterview.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 面试者选做：实现按 customer_id 汇总 CREDIT 的查询后，在此返回结果。
 */
@RestController
@RequestMapping("/reports")
public class FinancialReportController {

    @GetMapping("/summary-by-customer")
    public List<CustomerCreditSummary> summaryByCustomer() {
        // TODO 面试者选做：注入 Repository，调用聚合查询，映射为 CustomerCreditSummary
        return List.of();
    }
}
