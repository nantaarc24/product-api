package com.tecylab.product_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.tecylab.product_api.dto.ProductRequest;
import com.tecylab.product_api.dto.ProductResponse;
import com.tecylab.product_api.exception.GlobalExceptionHandler;
import com.tecylab.product_api.exception.ResourceNotFoundException;
import com.tecylab.product_api.model.Status;
import com.tecylab.product_api.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProductController.class)
@Import(GlobalExceptionHandler.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    private ProductRequest productRequest;
    private ProductResponse  productResponse;

    @BeforeEach
    public void setup() {
        productResponse = new ProductResponse(
                1L,
                "Galletas",
                2.50,
                10,
                Status.ACTIVO
        );

        productRequest = new ProductRequest(
                "Galletas",
                2.50,
                10,
                Status.ACTIVO
        );
    }

    @Test
    void getAllProductsWithStatus200() throws Exception {
        when(productService.getProducts()).thenReturn(List.of(productResponse));

        mockMvc.perform(get("/api/products").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Galletas"))
                .andExpect(jsonPath("$[0].price").value(2.50))
                .andExpect(jsonPath("$[0].quantity").value(10))
                .andExpect(jsonPath("$[0].status").value("ACTIVO"));

        verify(productService, times(1)).getProducts();
    }

    @Test
    void getAllProductsReturnsEmptyListWithStatus200() throws Exception {
        when(productService.getProducts()).thenReturn(List.of());

        mockMvc.perform(get("/api/products").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        verify(productService, times(1)).getProducts();
    }

    @Test
    void getProductByIdReturnsProductWithStatus200() throws Exception {
        when(productService.getProductById(1L)).thenReturn(productResponse);

        mockMvc.perform(get("/api/products/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Galletas"))
                .andExpect(jsonPath("$.price").value(2.50))
                .andExpect(jsonPath("$.quantity").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVO"));
        verify(productService, times(1)).getProductById(1L);
    }

    @Test
    void getProductByIdReturnsProductWithStatus404() throws Exception {
        when(productService.getProductById(99L)).thenThrow(
                new ResourceNotFoundException("Product not found")
        );

        mockMvc.perform(get("/api/products/99").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(productService, times(1)).getProductById(99L);
    }

    @Test
    void createProductReturnsProductWithStatus201() throws Exception {
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(productResponse);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Galletas"))
                .andExpect(jsonPath("$.price").value(2.50))
                .andExpect(jsonPath("$.quantity").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVO"));

        verify(productService, times(1)).createProduct(productRequest);
    }

    @Test
    void createProductWhenNameIsBlankWithStatus400() throws Exception {
        ProductRequest productRequest = new ProductRequest(
                "",
                2.50,
                10,
                Status.ACTIVO
        );

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    @Test
    void createProductWhenPriceIsNegativeWithStatus400() throws Exception {
        ProductRequest productRequest = new ProductRequest(
                "Galletas",
                -2.50,
                10,
                Status.ACTIVO
        );

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    @Test
    void creteProductWhenQuantityIsNegativeWithStatus400() throws Exception {
        ProductRequest productRequest = new ProductRequest(
                "Galletas",
                2.50,
                -10,
                Status.ACTIVO
        );

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    @Test
    void updateProductReturnsProductWithStatus200() throws Exception {
        ProductRequest updateProduct = new ProductRequest(
                "Gaseosa",
                3.50,
                20,
                Status.ACTIVO
        );

        ProductResponse updatedResponse = new ProductResponse(
                1L,
                "Gaseosa",
                3.50,
                20,
                Status.ACTIVO
        );

        when(productService.updateProduct(eq(1L), any(ProductRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateProduct)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Gaseosa"))
                .andExpect(jsonPath("$.price").value(3.50))
                .andExpect(jsonPath("$.quantity").value(20))
                .andExpect(jsonPath("$.status").value("ACTIVO"));

        verify(productService, times(1)).updateProduct(1L, updateProduct);
    }

    @Test
    void updateProductWhenProductNotFoundWithStatus404() throws Exception {
        when(productService.updateProduct(eq(99L), any(ProductRequest.class)))
                .thenThrow(new ResourceNotFoundException("Product not found"));

        mockMvc.perform(put("/api/products/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isNotFound());

        verify(productService, times(1)).updateProduct(eq(99L), any(ProductRequest.class));
    }

    @Test
    void updateProductWhenPriceIsNegativeWithStatus404() throws Exception {
        ProductRequest updateProduct = new ProductRequest(
                "Gaseosa",
                -4.50,
                10,
                Status.ACTIVO
        );

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateProduct)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).updateProduct(anyLong(), any(ProductRequest.class));
    }
}