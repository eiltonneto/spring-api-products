package com.example.springboot.services;

import com.example.springboot.dtos.ProductRecordDto;
import com.example.springboot.exceptions.ProductNotFoundException;
import com.example.springboot.models.ProductModel;
import com.example.springboot.repositories.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Camada de serviço: concentra as regras de negócio. O controller só trata HTTP
// e o repository só acessa o banco; as decisões ficam aqui.
@Service
public class ProductService {

    private final ProductRepository repository;

    // Injeção por construtor: a dependência é obrigatória, o campo pode ser final
    // e o teste consegue criar a classe passando um repositório falso (mock).
    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ProductModel create(ProductRecordDto dto) {
        ProductModel product = new ProductModel();
        copiar(dto, product);
        return repository.save(product);
    }

    // readOnly = true avisa o banco/Hibernate que não haverá escrita (pode otimizar).
    @Transactional(readOnly = true)
    public List<ProductModel> findAll(String name) {
        if (name == null || name.isBlank()) {
            return repository.findAll();
        }
        return repository.findByNameContainingIgnoreCase(name.trim());
    }

    @Transactional(readOnly = true)
    public ProductModel findById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public ProductModel update(UUID id, ProductRecordDto dto) {
        ProductModel product = findById(id);
        copiar(dto, product);
        return repository.save(product);
    }

    @Transactional
    public void delete(UUID id) {
        ProductModel product = findById(id); // garante o 404 se não existir
        repository.delete(product);
    }

    // Mapeamento explícito DTO -> entidade (fácil de ler e de depurar).
    private void copiar(ProductRecordDto dto, ProductModel product) {
        product.setName(dto.name().trim());
        product.setValue(dto.value());
    }
}
