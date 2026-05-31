package com.example.trading.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StockResponse {
    private Long id;
    private String symbol;
    private String companyName;
}
