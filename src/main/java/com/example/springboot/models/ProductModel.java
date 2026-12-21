package com.example.springboot.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

// Entidade JPA: cada objeto desta classe é uma linha da tabela tb_products.
@Entity
// O nome antigo "TB PRODUCTS" tinha espaço, o que gera erro no SQL criado pelo Hibernate.
@Table(name = "tb_products")
public class ProductModel implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID idProduct;

    @Column(nullable = false, length = 120)
    private String name;

    // "value" é palavra reservada em alguns bancos (como o H2), então a coluna tem outro nome.
    // precision/scale: até 19 dígitos no total, 2 casas decimais (dinheiro nunca usa double).
    @Column(name = "product_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal value;

    public UUID getIdProduct() {
        return idProduct;
    }

    public void setIdProduct(UUID idProduct) {
        this.idProduct = idProduct;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }
}
