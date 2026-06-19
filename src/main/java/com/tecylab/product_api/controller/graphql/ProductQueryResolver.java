package com.tecylab.product_api.controller.graphql;

import com.tecylab.product_api.dto.ProductResponse;
import com.tecylab.product_api.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * Componente Controlador de GraphQL encargado de procesar las Consultas (Queries).
 * En GraphQL, las queries se utilizan exclusivamente para operaciones de LECTURA
 * (Obtener o buscar información), equivalente a los métodos GET en una API REST.
 */
@Controller
@RequiredArgsConstructor // Genera el constructor para inyectar automáticamente el ProductService (Lombok)
public class ProductQueryResolver {

    // Capa de servicio que contiene la lógica para comunicarse con el repositorio/base de datos
    private final ProductService productService;

    /**
     * OPERACIÓN: Obtener un producto específico por su identificador único.
     * * @QueryMapping: Vincula este método con una consulta del esquema GraphQL llamada "getProductById".
     * @Argument: Captura el parámetro "id" enviado por el cliente en la petición GraphQL
     * y lo asigna automáticamente a la variable local 'id'.
     */
    @QueryMapping
    public ProductResponse getProductById(@Argument Long id) {
        // Llama al servicio para buscar el producto y retorna sus datos estructurados
        return productService.getProductById(id);
    }

    /**
     * OPERACIÓN: Listar todos los productos registrados en el sistema.
     * * @QueryMapping: Vincula este método con la consulta "getAllProducts" del esquema.
     * Al no requerir filtros, no necesita la anotación @Argument.
     */
    @QueryMapping
    public List<ProductResponse> getAllProducts() {
        // Recupera la lista completa desde la capa de servicio y la retorna al cliente
        return productService.getProducts();
    }
}