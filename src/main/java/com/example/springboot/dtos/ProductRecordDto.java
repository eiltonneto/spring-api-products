package com.example.springboot.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

// DTO de ENTRADA (o que o cliente envia no POST/PUT). Um record é imutável e já gera
// construtor, getters (name(), value()), equals, hashCode e toString.
//
// As anotações abaixo são validadas pelo Spring quando o controller usa @Valid.
public record ProductRecordDto(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String name,

        @NotNull(message = "O valor é obrigatório")
        @Positive(message = "O valor deve ser maior que zero")
        BigDecimal value) {
}
