package com.tecylab.product_api.controller.graphql;

import com.tecylab.product_api.dto.ProductRequest;
import com.tecylab.product_api.dto.ProductResponse;
import com.tecylab.product_api.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

/**
 * Componente Controlador de GraphQL encargado de procesar las Mutaciones (Mutations).
 * En GraphQL, las mutaciones se utilizan exclusivamente para operaciones de ESCRITURA
 * (Crear, Actualizar, Eliminar datos), equivalente a POST, PUT y DELETE en REST.
 */
@Controller
@RequiredArgsConstructor // Genera el constructor para la inyección automática de dependencias (Lombok)
public class ProductMutationResolver {

    // Capa de servicio encargada de ejecutar la lógica de negocio de la aplicación
    private final ProductService productService;

    /**
     * OPERACIÓN: Crear un nuevo producto.
     * * @MutationMapping: Vincula este método con una mutación del esquema GraphQL llamada "createProduct".
     * @Argument("input"): Extrae el parámetro con la etiqueta "input" enviado desde el cliente GraphQL
     * y lo deserializa automáticamente en un objeto Java de tipo ProductRequest.
     */
    @MutationMapping
    public ProductResponse createProduct(@Argument("input") ProductRequest productRequest) {
        // Delega la creación a la capa de servicio y retorna el DTO de respuesta con los datos persistidos
        return productService.createProduct(productRequest);
    }

    /**
     * OPERACIÓN: Actualizar un producto existente.
     * * @Argument("id"): Captura el identificador único del producto que se desea modificar.
     * @Argument("input"): Captura los nuevos campos de datos que reemplazarán la información actual.
     */
    @MutationMapping
    public ProductResponse updateProduct(@Argument("id") Long id,
                                         @Argument("input") ProductRequest productRequest) {
        // Llama a la capa de servicio pasando el ID y el cuerpo de la modificación
        return productService.updateProduct(id, productRequest);
    }

    /**
     * OPERACIÓN: Eliminar un producto del sistema.
     * * @Argument("id"): Recupera el ID del producto que se solicita dar de baja.
     * Este método es de tipo void, lo que significa que el cliente simplemente recibirá una
     * confirmación de ejecución exitosa si no se arroja ninguna excepción durante el proceso.
     */
    @MutationMapping
    public void deleteProduct(@Argument("id") Long id) {
        // Ordena a la capa de servicio la remoción del registro correspondiente
        productService.deleteProduct(id);
    }
}