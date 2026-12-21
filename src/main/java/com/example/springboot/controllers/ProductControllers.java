package com.example.springboot.controllers;

import com.example.springboot.dtos.ProductRecordDto;
import com.example.springboot.dtos.ProductResponseDto;
import com.example.springboot.models.ProductModel;
import com.example.springboot.services.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// @RestController: a classe responde requisições HTTP e o retorno vira JSON.
// @RequestMapping("/products"): prefixo comum de todas as rotas desta classe.
@RestController
@RequestMapping("/products")
public class ProductControllers {

    private final ProductService service;

    // Injeção por construtor (substitui o @Autowired no campo).
    public ProductControllers(ProductService service) {
        this.service = service;
    }

    // POST /products -> cria um produto e responde 201 Created.
    // @Valid executa as validações do DTO; se falharem, o Spring responde 400 antes de entrar aqui.
    @PostMapping
    public ResponseEntity<ProductResponseDto> saveProduct(@RequestBody @Valid ProductRecordDto dto) {
        ProductModel saved = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductResponseDto.from(saved));
    }
}
