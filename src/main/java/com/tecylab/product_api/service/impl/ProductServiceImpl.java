package com.tecylab.product_api.service.impl;

import com.tecylab.product_api.audit.Auditable;
import com.tecylab.product_api.dto.ProductRequest;
import com.tecylab.product_api.dto.ProductResponse;
import com.tecylab.product_api.exception.ResourceNotFoundException;
import com.tecylab.product_api.mapper.ProductMapper;
import com.tecylab.product_api.model.Product;
import com.tecylab.product_api.repository.ProductRepository;
import com.tecylab.product_api.service.ProductService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de productos.
 *
 * Esta clase contiene la lógica de negocio para:
 * - Obtener productos
 * - Obtener un producto por ID
 * - Crear productos
 * - Actualizar productos
 * - Eliminar productos
 *
 * Además, utiliza Redis como sistema de caché mediante
 * las anotaciones de Spring Cache.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    /**
     * Repositorio JPA para acceder a la base de datos.
     */
    private final ProductRepository productRepository;

    /**
     * Obtiene todos los productos.
     *
     * @Cacheable:
     * - Guarda el resultado en caché Redis.
     * - value = "products" -> nombre de la caché.
     * - key = "'all'" -> clave fija utilizada para almacenar la lista completa.
     *
     * Si el método vuelve a ejecutarse:
     * - Primero buscará en Redis.
     * - Si existe el dato en caché, NO consultará la base de datos.
     * - Si no existe, consultará MySQL y luego guardará el resultado en Redis.
     *
     * @return Lista de productos.
     */
    @Cacheable(value = "products", key = "'all'")
    @Override
    @CircuitBreaker(name = "mysql",  fallbackMethod = "getProductsFallback")
    public List<ProductResponse> getProducts() {

        return productRepository.findAll()
                .stream()
                .map(ProductMapper::toProductResponse)
                .collect(Collectors.toList());
    }

    public List<ProductResponse> getProductsFallback(Exception exception){
        log.error(exception.getMessage(), exception);
        return List.of();
    }
    /**
     * Obtiene un producto por su ID.
     *
     * @Cacheable:
     * - Guarda cada producto individual en caché.
     * - key = "#id" -> utiliza el ID recibido como clave.
     *
     * Ejemplo:
     * - Producto con ID 1 se guarda como:
     *   product::1
     *
     * @param id ID del producto.
     * @return Producto encontrado.
     */
    @Cacheable(value = "product", key = "#id")
    @Override
    public ProductResponse getProductById(Long id) {

        return ProductMapper.toProductResponse(
                productRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found")));
    }

    /**
     * Crea un nuevo producto.
     *
     * @CacheEvict:
     * - Elimina la caché de la lista completa de productos.
     * - Esto evita que Redis devuelva datos antiguos.
     *
     * Después de crear:
     * - La próxima consulta a getProducts()
     *   volverá a consultar la base de datos.
     *
     * @param productRequest Datos del nuevo producto.
     * @return Producto creado.
     */
    @CacheEvict(value = "products", key = "'all'")
    @Auditable(action = "CREATE_PRODUCT", description = "Product created with id=#id")
    @Override
    public ProductResponse createProduct(ProductRequest productRequest) {

        return ProductMapper.toProductResponse(
                productRepository.save(ProductMapper.toEntity(productRequest))
        );
    }

    /**
     * Actualiza un producto existente.
     *
     * @Caching:
     * Permite usar múltiples operaciones de caché al mismo tiempo.
     *
     * Se eliminan:
     * - products::all  -> lista completa
     * - product::{id}  -> producto individual
     *
     * Esto garantiza consistencia entre Redis y MySQL.
     *
     * @param id ID del producto a actualizar.
     * @param productRequest Nuevos datos del producto.
     * @return Producto actualizado.
     */
    @Caching(evict = {
            @CacheEvict(value = "products", key = "'all'"),
            @CacheEvict(value = "product", key = "#id")
    })
    @Override
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.setName(productRequest.name());
        product.setPrice(productRequest.price());
        product.setQuantity(productRequest.quantity());
        product.setStatus(productRequest.status());

        return ProductMapper.toProductResponse(productRepository.save(product));
    }

    /**
     * Elimina un producto de la base de datos.
     *
     * @Caching:
     * También limpia:
     * - La lista completa de productos.
     * - El producto individual almacenado en caché.
     *
     * Esto evita que Redis mantenga información eliminada.
     *
     * @param id ID del producto a eliminar.
     */
    @Caching(evict = {
            @CacheEvict(value = "products", key = "'all'"),
            @CacheEvict(value = "product", key = "#id")
    })
    @Override
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        productRepository.delete(product);
    }
}