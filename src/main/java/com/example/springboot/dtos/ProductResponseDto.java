package com.example.springboot.dtos;

import com.example.springboot.models.ProductModel;

import java.math.BigDecimal;
import java.util.UUID;

// DTO de SAÍDA (o que a API devolve). Assim a entidade do banco nunca é exposta
// diretamente e dá para mudar uma sem quebrar a outra.
public record ProductResponseDto(UUID id, String name, BigDecimal value) {

    public static ProductResponseDto from(ProductModel product) {
        return new ProductResponseDto(product.getIdProduct(), product.getName(), product.getValue());
    }
}
