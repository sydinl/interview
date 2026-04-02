package com.example.bankinterview.dto;

import com.example.bankinterview.domain.AccountType;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class AccountTxnBatchDto {

    @JsonProperty("accountNo")
    private String accountNo;

    @JsonProperty("customerId")
    private String customerId;

    @JsonProperty("currency")
    private String currency;

    /**
     * Optional; defaults to SAVINGS when absent.
     */
    @JsonProperty("accountType")
    private AccountType accountType;

    @JsonProperty("transactions")
    private List<TransactionLineDto> transactions = new ArrayList<>();
}
