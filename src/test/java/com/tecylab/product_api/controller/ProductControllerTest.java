package com.tecylab.product_api.controller;

// Importaciones de Jackson para la conversión de objetos a JSON
import com.fasterxml.jackson.databind.ObjectMapper;

// Importaciones de las clases del dominio (DTOs, Modelos y Excepciones)
import com.tecylab.product_api.dto.ProductRequest;
import com.tecylab.product_api.dto.ProductResponse;
import com.tecylab.product_api.exception.GlobalExceptionHandler;
import com.tecylab.product_api.exception.ResourceNotFoundException;
import com.tecylab.product_api.model.Status;
import com.tecylab.product_api.service.ProductService;

// Importaciones de JUnit 5 y Spring Test
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

// Importaciones estáticas para legibilidad de Mockito y aserciones de MockMvc
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @WebMvcTest deshabilita la autoconfiguración completa y solo levanta el contexto web necesario
 * para probar el controlador especificado (ProductController).
 */
@WebMvcTest(controllers = ProductController.class)
/**
 * @Import añade componentes específicos al contexto de la prueba. Aquí se registra el manejador global
 * de excepciones para comprobar cómo responde la API ante errores.
 */
@Import(GlobalExceptionHandler.class)
public class ProductControllerTest {

    // Herramienta principal para simular peticiones HTTP (GET, POST, PUT, DELETE) sin levantar el servidor real
    @Autowired
    private MockMvc mockMvc;

    // Componente de Jackson usado para transformar objetos Java a cadenas de texto JSON
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * @MockitoBean (reemplazo moderno de @MockBean en Spring Boot 3.4+) registra un Mock de Mockito
     * dentro del contenedor de Spring para interceptar las llamadas que haga el controlador.
     */
    @MockitoBean
    private ProductService productService;

    // Variables base para reutilizar estructuras de datos en cada escenario de prueba
    private ProductRequest productRequest;
    private ProductResponse productResponse;

    /**
     * Inicialización que se ejecuta antes de cada método de prueba.
     */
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

    /**
     * Caso de prueba: Obtener todos los productos exitosamente.
     */
    @Test
    void getAllProductsWithStatus200() throws Exception {
        // GIVEN: Cuando el controlador llame al servicio, este devolverá una lista con nuestro DTO mockeado
        when(productService.getProducts()).thenReturn(List.of(productResponse));

        // WHEN & THEN: Realiza una petición GET y valida la respuesta HTTP
        mockMvc.perform(get("/api/products").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // Espera HTTP 200 OK
                .andExpect(jsonPath("$[0].id").value(1L)) // Valida el primer elemento del array JSON
                .andExpect(jsonPath("$[0].name").value("Galletas"))
                .andExpect(jsonPath("$[0].price").value(2.50))
                .andExpect(jsonPath("$[0].quantity").value(10))
                .andExpect(jsonPath("$[0].status").value("ACTIVO"));

        // Verifica que el método del servicio fue invocado exactamente una vez
        verify(productService, times(1)).getProducts();
    }

    /**
     * Caso de prueba: Obtener productos cuando no hay registros en la base de datos.
     */
    @Test
    void getAllProductsReturnsEmptyListWithStatus200() throws Exception {
        // GIVEN: El servicio retorna una lista vacía
        when(productService.getProducts()).thenReturn(List.of());

        // WHEN & THEN: Se ejecuta la petición y se valida que el cuerpo del JSON esté vacío
        mockMvc.perform(get("/api/products").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty()); // "$" representa la raíz del JSON devuelto

        verify(productService, times(1)).getProducts();
    }

    /**
     * Caso de prueba: Obtener un producto existente mediante su identificador ID.
     */
    @Test
    void getProductByIdReturnsProductWithStatus200() throws Exception {
        // GIVEN: El servicio encuentra el producto con ID 1L
        when(productService.getProductById(1L)).thenReturn(productResponse);

        // WHEN & THEN: Petición GET a la ruta específica /1 mapeando los campos del objeto JSON directo
        mockMvc.perform(get("/api/products/1").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L)) // "$.id" evalúa la propiedad de la raíz del objeto
                .andExpect(jsonPath("$.name").value("Galletas"))
                .andExpect(jsonPath("$.price").value(2.50))
                .andExpect(jsonPath("$.quantity").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVO"));

        verify(productService, times(1)).getProductById(1L);
    }

    /**
     * Caso de prueba: Intentar obtener un producto que no existe.
     */
    @Test
    void getProductByIdReturnsProductWithStatus404() throws Exception {
        // GIVEN: El servicio lanza una excepción personalizada al buscar el ID 99L
        when(productService.getProductById(99L)).thenThrow(
                new ResourceNotFoundException("Product not found")
        );

        // WHEN & THEN: Se verifica que la capa web o el GlobalExceptionHandler traduzcan el error a un HTTP 404
        mockMvc.perform(get("/api/products/99").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); // Espera HTTP 404 Not Found

        verify(productService, times(1)).getProductById(99L);
    }

    /**
     * Caso de prueba: Creación exitosa de un producto.
     */
    @Test
    void createProductReturnsProductWithStatus201() throws Exception {
        // GIVEN: El servicio procesará y salvará cualquier objeto de tipo ProductRequest devolviendo el DTO de respuesta
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(productResponse);

        // WHEN & THEN: Petición POST enviando el payload serializado a String JSON en el cuerpo (.content)
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest))) // Convierte objeto a JSON string
                .andExpect(status().isCreated()) // Espera HTTP 201 Created
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Galletas"));

        verify(productService, times(1)).createProduct(productRequest);
    }

    /**
     * Caso de prueba: Validación de Bean Validation (@NotBlank) al enviar nombre vacío.
     */
    @Test
    void createProductWhenNameIsBlankWithStatus400() throws Exception {
        // GIVEN: Un DTO inválido rompiendo las reglas de negocio (nombre en blanco)
        productRequest = new ProductRequest(
                "",
                2.50,
                10,
                Status.ACTIVO
        );

        // WHEN & THEN: Spring intercepta esto mediante @Valid en el controlador y responde automáticamente 400 Bad Request
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isBadRequest()); // Espera HTTP 400 Bad Request

        // El flujo se detiene en la validación de Spring, asegurando que el servicio NUNCA se ejecute
        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    /**
     * Caso de prueba: Validación de Bean Validation (@Positive o similar) con precio negativo.
     */
    @Test
    void createProductWhenPriceIsNegativeWithStatus400() throws Exception {
        productRequest = new ProductRequest(
                "Galletas",
                -2.50, // Precio inválido
                10,
                Status.ACTIVO
        );

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    /**
     * Caso de prueba: Validación de Bean Validation al enviar cantidad negativa.
     */
    @Test
    void creteProductWhenQuantityIsNegativeWithStatus400() throws Exception {
        productRequest = new ProductRequest(
                "Galletas",
                2.50,
                -10, // Cantidad inválida
                Status.ACTIVO
        );

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).createProduct(any(ProductRequest.class));
    }

    /**
     * Caso de prueba: Actualización exitosa de los campos de un producto.
     */
    @Test
    void updateProductReturnsProductWithStatus200() throws Exception {
        // Datos nuevos para mandar en el PUT
        ProductRequest updateProduct = new ProductRequest(
                "Gaseosa",
                3.50,
                20,
                Status.ACTIVO
        );

        // Datos que simulan haber sido actualizados por el sistema
        ProductResponse updatedResponse = new ProductResponse(
                1L,
                "Gaseosa",
                3.50,
                20,
                Status.ACTIVO
        );

        // GIVEN: El servicio recibe el ID 1 y cualquier estructura de petición, retornando la respuesta modificada
        // Se usa eq(1L) para combinar un valor exacto con un comparador genérico (any())
        when(productService.updateProduct(eq(1L), any(ProductRequest.class)))
                .thenReturn(updatedResponse);

        // WHEN & THEN: Petición HTTP PUT
        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateProduct)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Gaseosa"))
                .andExpect(jsonPath("$.price").value(3.50));

        verify(productService, times(1)).updateProduct(1L, updateProduct);
    }

    /**
     * Caso de prueba: Intentar actualizar un producto que no existe en el sistema.
     */
    @Test
    void updateProductWhenProductNotFoundWithStatus404() throws Exception {
        // GIVEN: El servicio dispara un error al no encontrar el ID 99L
        when(productService.updateProduct(eq(99L), any(ProductRequest.class)))
                .thenThrow(new ResourceNotFoundException("Product not found"));

        // WHEN & THEN: Verificación de control del código HTTP 404
        mockMvc.perform(put("/api/products/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(status().isNotFound());

        verify(productService, times(1)).updateProduct(eq(99L), any(ProductRequest.class));
    }

    /**
     * Caso de prueba: Intentar actualizar enviando campos que violan las restricciones de validación.
     */
    @Test
    void updateProductWhenPriceIsNegativeWithStatus404() throws Exception {
        ProductRequest updateProduct = new ProductRequest(
                "Gaseosa",
                -4.50, // Invalida el cuerpo del request
                10,
                Status.ACTIVO
        );

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateProduct)))
                .andExpect(status().isBadRequest()); // Se detiene y arroja 400

        // Asegura que no se llegó a llamar al servicio bajo ningún argumento numérico o DTO
        verify(productService, never()).updateProduct(anyLong(), any(ProductRequest.class));
    }
}