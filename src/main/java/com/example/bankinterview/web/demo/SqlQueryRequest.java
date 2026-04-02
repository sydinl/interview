package com.example.bankinterview.web.demo;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SqlQueryRequest(@JsonProperty("sql") String sql) {}
