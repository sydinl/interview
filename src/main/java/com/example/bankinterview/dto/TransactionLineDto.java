package com.example.bankinterview.dto;

import com.example.bankinterview.domain.TxnType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class TransactionLineDto {

    @JsonProperty("txnRef")
    private String txnRef;

    @JsonProperty("txnType")
    private TxnType txnType;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("valueDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate valueDate;

    @JsonProperty("narrative")
    private String narrative;
}
