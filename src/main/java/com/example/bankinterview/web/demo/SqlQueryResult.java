package com.example.bankinterview.web.demo;

import java.util.List;
import java.util.Map;

public record SqlQueryResult(List<String> columns, List<Map<String, Object>> rows) {}
