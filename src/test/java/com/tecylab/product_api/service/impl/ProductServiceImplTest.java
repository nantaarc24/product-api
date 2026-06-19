package com.tecylab.product_api.service.impl;

import com.tecylab.product_api.dto.ProductRequest;
import com.tecylab.product_api.dto.ProductResponse;
import com.tecylab.product_api.exception.ResourceNotFoundException;
import com.tecylab.product_api.model.Product;
import com.tecylab.product_api.model.Status;
import com.tecylab.product_api.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @InjectMocks
    private ProductServiceImpl productService;

    @Mock
    private ProductRepository productRepository;

    private Product product;

    private ProductResponse productResponse;

    private ProductRequest productRequest;

    @BeforeEach
    public void setUp(){

        product = Product.builder()
                .id(1L)
                .name("Galletas")
                .price(2.50)
                .quantity(10)
                .status(Status.ACTIVO)
                .build();

        productRequest = new ProductRequest(
                "Galletas",
                2.50,
                10,
                Status.ACTIVO
        );
    }

    @Test
    void getProductsTest() {

        when(productRepository.findAll()).thenReturn(List.of(product));

        List<ProductResponse> result = productService.getProducts();

        assertEquals(1, result.size());
        assertEquals("Galletas", result.getFirst().name());
        assertEquals(2.50, result.getFirst().price());
        assertEquals(10, result.getFirst().quantity());
        assertEquals(Status.ACTIVO, result.getFirst().status());

        verify(productRepository, times(1)).findAll();
    }

    @Test
    void getProductsTestWithEmptyList() {

        when(productRepository.findAll()).thenReturn(List.of());

        List<ProductResponse> result = productService.getProducts();
        assertEquals(0, result.size());

        verify(productRepository, times(1)).findAll();

    }

    @Test
    void getProductByIdTest() {

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponse result = productService.getProductById(1L);

        assertEquals(1L, result.id());
        assertEquals("Galletas", result.name());
        assertEquals(2.50, result.price());
        assertEquals(10, result.quantity());
        assertEquals(Status.ACTIVO, result.status());

        verify(productRepository, times(1)).findById(1L);
    }


    @Test
    void getProductByIdTestNotFound() {

        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById(99L))
                        .isInstanceOf(ResourceNotFoundException.class)
                        .hasMessage("Product not found");

        verify(productRepository, times(1)).findById(99L);
    }

    @Test
    void createProductTest() {
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponse result = productService.createProduct(productRequest);

        assertEquals(1L, result.id());
        assertEquals("Galletas", result.name());
        assertEquals(2.50, result.price());
        assertEquals(10, result.quantity());
        assertEquals(Status.ACTIVO, result.status());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void updateProductTest() {
        ProductRequest updateRequest = new ProductRequest(
                "Gaseosa",
                3.50,
                20,
                Status.ACTIVO
        );

        Product updatedProduct = Product.builder()
                .id(1L)
                .name("Gaseosa")
                .price(3.50)
                .quantity(20)
                .status(Status.ACTIVO)
                .build();


        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductResponse result = productService.updateProduct(1L, updateRequest);

        assertEquals(1L, result.id());
        assertEquals("Gaseosa", result.name());
        assertEquals(3.50, result.price());
        assertEquals(20, result.quantity());
        assertEquals(Status.ACTIVO, result.status());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void updateProductTestNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct(1L, productRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Product not found");

        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void deleteProductTest() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).delete(product);
    }

    @Test
    void deleteProductTestNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deleteProduct(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Product not found");

        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).delete(any(Product.class));
    }

}