package com.example.springboot.exceptions;

import java.util.UUID;

// Lançada pela camada de serviço quando o produto não existe.
// O GlobalExceptionHandler transforma esta exceção em uma resposta HTTP 404.
public class ProductNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ProductNotFoundException(UUID id) {
        super("Produto não encontrado: " + id);
    }
}
