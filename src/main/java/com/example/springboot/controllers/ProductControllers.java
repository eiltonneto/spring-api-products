package com.example.springboot.controllers;

import com.example.springboot.dtos.ProductRecordDto;
import com.example.springboot.dtos.ProductResponseDto;
import com.example.springboot.models.ProductModel;
import com.example.springboot.services.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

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

    // POST /products -> cria e responde 201 Created com o cabeçalho Location apontando para o novo recurso.
    // @Valid executa as validações do DTO; se falharem, o Spring responde 400 antes de entrar aqui.
    @PostMapping
    public ResponseEntity<ProductResponseDto> saveProduct(@RequestBody @Valid ProductRecordDto dto) {
        ProductModel saved = service.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.getIdProduct())
                .toUri();
        return ResponseEntity.created(location).body(ProductResponseDto.from(saved));
    }

    // GET /products            -> todos os produtos
    // GET /products?name=mou   -> filtra pelo nome (contém, sem diferenciar maiúsculas)
    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> getAllProducts(
            @RequestParam(required = false) String name) {
        List<ProductResponseDto> produtos = service.findAll(name).stream()
                .map(ProductResponseDto::from)
                .toList();
        return ResponseEntity.ok(produtos);
    }

    // GET /products/{id} -> um produto, ou 404 se não existir.
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getOneProduct(@PathVariable UUID id) {
        return ResponseEntity.ok(ProductResponseDto.from(service.findById(id)));
    }

    // PUT /products/{id} -> substitui os dados do produto (envie nome e valor completos).
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(@PathVariable UUID id,
                                                            @RequestBody @Valid ProductRecordDto dto) {
        return ResponseEntity.ok(ProductResponseDto.from(service.update(id, dto)));
    }

    // DELETE /products/{id} -> remove e responde 204 No Content (sem corpo).
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
