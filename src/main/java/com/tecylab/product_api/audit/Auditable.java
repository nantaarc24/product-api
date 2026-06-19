/**
 * Define una anotación personalizada para auditoría.
 *
 * Esta anotación se utiliza para marcar métodos que
 * deben ser auditados o registrados automáticamente,
 * por ejemplo:
 *
 * - Creación de productos
 * - Actualización de información
 * - Eliminación de registros
 * - Inicio de sesión
 *
 * Normalmente esta anotación es utilizada junto con:
 * - Spring AOP
 * - AspectJ
 * - Reflection
 *
 * Ejemplo de uso:
 *
 * <pre>
 * {@code
 * @Auditable(
 *     action = "CREATE_PRODUCT",
 *     description = "Creación de un nuevo producto"
 * )
 * public ProductResponse createProduct(ProductRequest request) {
 *     ...
 * }
 * }
 * </pre>
 */
package com.tecylab.product_api.audit;

import java.lang.annotation.*;

/**
 * Indica dónde puede utilizarse esta anotación.
 *
 * ElementType.METHOD:
 * La anotación solo puede colocarse sobre métodos.
 */
@Target(ElementType.METHOD)

/**
 * Define el ciclo de vida de la anotación.
 *
 * RetentionPolicy.RUNTIME:
 * La anotación estará disponible en tiempo de ejecución,
 * permitiendo que Spring o Reflection puedan leerla.
 */
@Retention(RetentionPolicy.RUNTIME)

/**
 * Hace que la anotación aparezca en la documentación JavaDoc.
 */
@Documented

/**
 * Declaración de la anotación personalizada.
 *
 * El uso de @interface permite crear nuevas anotaciones en Java.
 */
public @interface Auditable {

    /**
     * Acción principal que será auditada.
     *
     * Ejemplos:
     * - CREATE_PRODUCT
     * - UPDATE_PRODUCT
     * - DELETE_PRODUCT
     * - LOGIN
     *
     * @return nombre de la acción auditada.
     */
    String action() default "";

    /**
     * Descripción adicional de la operación auditada.
     *
     * Esta información puede utilizarse para:
     * - logs
     * - monitoreo
     * - trazabilidad
     * - reportes
     *
     * @return descripción de la acción.
     */
    String description() default "";
}