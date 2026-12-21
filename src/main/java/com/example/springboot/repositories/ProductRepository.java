package com.example.springboot.repositories;

import com.example.springboot.models.ProductModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

// JpaRepository já entrega save, findById, findAll, deleteById, existsById... sem escrever SQL.
@Repository
public interface ProductRepository extends JpaRepository<ProductModel, UUID> {

    // "Derived query": o Spring Data monta a consulta lendo o NOME do método:
    // findBy + Name + Containing (LIKE %texto%) + IgnoreCase (sem diferenciar maiúsculas).
    List<ProductModel> findByNameContainingIgnoreCase(String name);
}
