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

/**
 * Clase de pruebas unitarias para ProductServiceImpl.
 * Utiliza Mockito para aislar el comportamiento de la capa de servicio
 * simulando las respuestas de la capa de persistencia (Repository).
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    // Inyecta automáticamente los mocks declarados (como productRepository) en este servicio
    @InjectMocks
    private ProductServiceImpl productService;

    // Crea un objeto simulado (Mock) del repositorio para evitar tocar la base de datos real
    @Mock
    private ProductRepository productRepository;

    // Objetos de utilidad que servirán como datos de prueba (Fixtures)
    private Product product;
    private ProductResponse productResponse;
    private ProductRequest productRequest;

    /**
     * Configuración inicial que se ejecuta antes de cada método de prueba (@Test).
     * Garantiza un estado limpio y predecible de los datos.
     */
    @BeforeEach
    public void setUp(){

        // Instancia de un producto base usando el patrón Builder
        product = Product.builder()
                .id(1L)
                .name("Galletas")
                .price(2.50)
                .quantity(10)
                .status(Status.ACTIVO)
                .build();

        // DTO de entrada simulado para las pruebas de creación/actualización
        productRequest = new ProductRequest(
                "Galletas",
                2.50,
                10,
                Status.ACTIVO
        );
    }

    /**
     * Prueba el escenario exitoso de listar todos los productos.
     */
    @Test
    void getProductsTest() {
        // GIVEN: Cuando el repositorio sea consultado, devolverá una lista con nuestro producto de prueba
        when(productRepository.findAll()).thenReturn(List.of(product));

        // WHEN: Se ejecuta el método bajo prueba en el servicio
        List<ProductResponse> result = productService.getProducts();

        // THEN: Se verifican las expectativas del resultado (mapeo correcto a DTO)
        assertEquals(1, result.size());
        assertEquals("Galletas", result.getFirst().name());
        assertEquals(2.50, result.getFirst().price());
        assertEquals(10, result.getFirst().quantity());
        assertEquals(Status.ACTIVO, result.getFirst().status());

        // Verificación de comportamiento: Asegura que el método del repositorio se llamó exactamente 1 vez
        verify(productRepository, times(1)).findAll();
    }

    /**
     * Prueba el flujo de listar productos cuando la base de datos está vacía.
     */
    @Test
    void getProductsTestWithEmptyList() {
        // GIVEN: El repositorio devuelve una lista vacía
        when(productRepository.findAll()).thenReturn(List.of());

        // WHEN: Se ejecuta la acción
        List<ProductResponse> result = productService.getProducts();

        // THEN: El resultado debe ser una lista de tamaño cero
        assertEquals(0, result.size());

        // Asegura que se invocó al repositorio adecuadamente
        verify(productRepository, times(1)).findAll();
    }

    /**
     * Prueba la búsqueda exitosa de un producto por su ID.
     */
    @Test
    void getProductByIdTest() {
        // GIVEN: El repositorio encuentra el producto con ID 1L y lo envuelve en un Optional
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // WHEN: Buscamos el producto mediante el servicio
        ProductResponse result = productService.getProductById(1L);

        // THEN: Validamos que los datos devueltos coincidan con el producto simulado
        assertEquals(1L, result.id());
        assertEquals("Galletas", result.name());
        assertEquals(2.50, result.price());
        assertEquals(10, result.quantity());
        assertEquals(Status.ACTIVO, result.status());

        // Verifica que se consultó al repositorio con el ID correcto
        verify(productRepository, times(1)).findById(1L);
    }

    /**
     * Prueba el caso de error cuando se busca un ID de producto que no existe.
     */
    @Test
    void getProductByIdTestNotFound() {
        // GIVEN: El repositorio no encuentra nada (devuelve Optional.empty()) para el ID 99L
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        // WHEN & THEN: Se verifica que la ejecución lance la excepción esperada con su respectivo mensaje
        assertThatThrownBy(() -> productService.getProductById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Product not found");

        // Verifica que se haya intentado buscar en el repositorio
        verify(productRepository, times(1)).findById(99L);
    }

    /**
     * Prueba la creación correcta de un nuevo producto.
     */
    @Test
    void createProductTest() {
        // GIVEN: El repositorio guarda cualquier objeto Product y retorna el producto persistido (con ID asignado)
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // WHEN: Registramos el producto a través del servicio
        ProductResponse result = productService.createProduct(productRequest);

        // THEN: Se valida que la respuesta tenga las propiedades esperadas
        assertEquals(1L, result.id());
        assertEquals("Galletas", result.name());
        assertEquals(2.50, result.price());
        assertEquals(10, result.quantity());
        assertEquals(Status.ACTIVO, result.status());

        // Asegura que el método save se gatilló una vez
        verify(productRepository, times(1)).save(any(Product.class));
    }

    /**
     * Prueba la actualización exitosa de un producto existente.
     */
    @Test
    void updateProductTest() {
        // Nuevos valores para la actualización
        ProductRequest updateRequest = new ProductRequest(
                "Gaseosa",
                3.50,
                20,
                Status.ACTIVO
        );

        // Entidad simulada que representa el estado final del producto guardado en la BD
        Product updatedProduct = Product.builder()
                .id(1L)
                .name("Gaseosa")
                .price(3.50)
                .quantity(20)
                .status(Status.ACTIVO)
                .build();

        // GIVEN: Primero se busca el producto existente (lo encuentra) y luego se guarda la actualización
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        // WHEN: Invocamos la actualización en el servicio
        ProductResponse result = productService.updateProduct(1L, updateRequest);

        // THEN: Comprobamos que los datos retornados reflejen los cambios aplicados
        assertEquals(1L, result.id());
        assertEquals("Gaseosa", result.name());
        assertEquals(3.50, result.price());
        assertEquals(20, result.quantity());
        assertEquals(Status.ACTIVO, result.status());

        // Verifica que ambos flujos del repositorio (buscar y salvar) hayan ocurrido
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    /**
     * Prueba que no se pueda actualizar un producto si este no existe en el sistema.
     */
    @Test
    void updateProductTestNotFound() {
        // GIVEN: No se encuentra el producto a modificar
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // WHEN & THEN: Valida que se dispare la excepción de recurso no encontrado
        assertThatThrownBy(() -> productService.updateProduct(1L, productRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Product not found");

        // Verifica que se buscó el producto pero NUNCA se procedió a guardar en la BD
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    /**
     * Prueba la eliminación física de un producto existente.
     */
    @Test
    void deleteProductTest() {
        // GIVEN: El producto a eliminar existe en el sistema
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // WHEN: Se ejecuta la acción de borrado
        productService.deleteProduct(1L);

        // THEN: Verifica que primero se buscó y luego se ejecutó la remoción de la entidad exacta
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).delete(product);
    }

    /**
     * Prueba que se lance un error si se intenta eliminar un producto inexistente.
     */
    @Test
    void deleteProductTestNotFound() {
        // GIVEN: El repositorio no localiza el producto
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // WHEN & THEN: Se espera una excepción ResourceNotFoundException
        assertThatThrownBy(() -> productService.deleteProduct(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Product not found");

        // Verifica que se buscó el ID, pero NUNCA se llamó al método delete
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).delete(any(Product.class));
    }

}