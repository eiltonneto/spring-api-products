package com.example.springboot.services;

import com.example.springboot.dtos.ProductRecordDto;
import com.example.springboot.exceptions.ProductNotFoundException;
import com.example.springboot.models.ProductModel;
import com.example.springboot.repositories.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Teste de unidade: sem Spring e sem banco. O repository é um "mock" (objeto falso)
// e só verificamos a lógica do serviço.
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private static ProductModel produto(UUID id, String nome, String valor) {
        ProductModel p = new ProductModel();
        p.setIdProduct(id);
        p.setName(nome);
        p.setValue(new BigDecimal(valor));
        return p;
    }

    @Test
    void createSalvaProdutoComNomeSemEspacosExtras() {
        when(repository.save(any(ProductModel.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductModel salvo = service.create(new ProductRecordDto("  Mouse  ", new BigDecimal("49.90")));

        assertThat(salvo.getName()).isEqualTo("Mouse");
        assertThat(salvo.getValue()).isEqualByComparingTo("49.90");
        verify(repository).save(any(ProductModel.class));
    }

    @Test
    void findAllSemFiltroBuscaTodos() {
        when(repository.findAll()).thenReturn(List.of(produto(UUID.randomUUID(), "Mouse", "10")));

        assertThat(service.findAll(null)).hasSize(1);
        assertThat(service.findAll("   ")).hasSize(1);
        verify(repository, never()).findByNameContainingIgnoreCase(any());
    }

    @Test
    void findAllComFiltroUsaConsultaPorNome() {
        when(repository.findByNameContainingIgnoreCase("mou"))
                .thenReturn(List.of(produto(UUID.randomUUID(), "Mouse", "10")));

        assertThat(service.findAll("  mou ")).hasSize(1);
        verify(repository, never()).findAll();
    }

    @Test
    void findByIdRetornaProdutoExistente() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(produto(id, "Mouse", "10")));

        assertThat(service.findById(id).getName()).isEqualTo("Mouse");
    }

    @Test
    void findByIdInexistenteLancaNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void updateAlteraNomeEValor() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.of(produto(id, "Mouse", "10")));
        when(repository.save(any(ProductModel.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductModel atualizado = service.update(id, new ProductRecordDto("Teclado", new BigDecimal("99.00")));

        assertThat(atualizado.getIdProduct()).isEqualTo(id);
        assertThat(atualizado.getName()).isEqualTo("Teclado");
        assertThat(atualizado.getValue()).isEqualByComparingTo("99.00");
    }

    @Test
    void updateInexistenteLancaNotFoundENaoSalva() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, new ProductRecordDto("Teclado", BigDecimal.TEN)))
                .isInstanceOf(ProductNotFoundException.class);
        verify(repository, never()).save(any(ProductModel.class));
    }

    @Test
    void deleteRemoveProdutoExistente() {
        UUID id = UUID.randomUUID();
        ProductModel existente = produto(id, "Mouse", "10");
        when(repository.findById(id)).thenReturn(Optional.of(existente));

        service.delete(id);

        verify(repository).delete(existente);
    }

    @Test
    void deleteInexistenteLancaNotFoundENaoRemove() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id)).isInstanceOf(ProductNotFoundException.class);
        verify(repository, never()).delete(any(ProductModel.class));
    }
}
