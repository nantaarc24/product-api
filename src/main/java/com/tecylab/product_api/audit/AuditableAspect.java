/**
 * Aspecto encargado de realizar auditoría automática
 * sobre métodos anotados con @Auditable.
 *
 * Esta clase utiliza Spring AOP (Aspect Oriented Programming)
 * para interceptar métodos y registrar acciones automáticamente.
 *
 * Flujo general:
 *
 * 1. Un método es ejecutado.
 * 2. Spring detecta la anotación @Auditable.
 * 3. El Aspect intercepta el método.
 * 4. Obtiene el resultado retornado.
 * 5. Genera una descripción dinámica.
 * 6. Guarda el log en la base de datos.
 *
 * Ejemplo:
 *
 * <pre>
 * {@code
 * @Auditable(
 *     action = "CREATE_PRODUCT",
 *     description = "Product created with id=#id"
 * )
 * public ProductResponse createProduct(ProductRequest request) {
 *     ...
 * }
 * }
 * </pre>
 *
 * Resultado guardado:
 *
 * action      -> CREATE_PRODUCT
 * description -> Product created with id=5
 */
package com.tecylab.product_api.audit;

import com.tecylab.product_api.model.audit.AuditLog;
import com.tecylab.product_api.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
/**
 * Indica que esta clase es un Aspecto AOP.
 *
 * Un Aspect permite:
 * - interceptar métodos
 * - ejecutar lógica antes o después
 * - agregar auditoría
 * - agregar logs
 * - agregar seguridad
 */
@Aspect

/**
 * Registra la clase como Bean de Spring.
 */
@Component

/**
 * Lombok genera automáticamente el constructor
 * con las dependencias final.
 */
@RequiredArgsConstructor
public class AuditableAspect {

    /**
     * Repositorio utilizado para almacenar
     * registros de auditoría en la base de datos.
     */
    private final AuditLogRepository auditLogRepository;

    /**
     * Intercepta métodos anotados con @Auditable
     * DESPUÉS de que el método termine exitosamente.
     *
     * @AfterReturning:
     * Ejecuta lógica después del retorno del método.
     *
     * pointcut:
     * Busca métodos con la anotación @Auditable.
     *
     * returning:
     * Captura el objeto retornado por el método.
     */
    @AfterReturning(
            pointcut = "@annotation(auditable)",
            returning = "result"
    )

    /**
     * Método ejecutado automáticamente por Spring AOP
     * después de la ejecución del método interceptado.
     *
     * @param joinPoint Información del método interceptado.
     * @param auditable Anotación @Auditable utilizada.
     * @param result Resultado retornado por el método.
     */
    public void audit(JoinPoint joinPoint,
                      Auditable auditable,
                      Object result) {

        /**
         * Genera la descripción final reemplazando
         * expresiones dinámicas como #id.
         */
        String description =
                resolveDescription(auditable.description(), result);

        /**
         * Guarda el log de auditoría en la base de datos.
         */
        auditLogRepository.save(
                AuditLog.builder()
                        .action(auditable.action())
                        .description(description)
                        .build()
        );
    }

    /**
     * Genera dinámicamente la descripción final.
     *
     * Ejemplo:
     *
     * Entrada:
     * expression = "Product created with id=#id"
     *
     * Resultado:
     * "Product created with id=5"
     *
     * Utiliza Reflection para obtener dinámicamente
     * el método id() del objeto retornado.
     *
     * @param expression Expresión configurada en @Auditable.
     * @param result Resultado retornado por el método interceptado.
     * @return Descripción final procesada.
     */
    private String resolveDescription(String expression, Object result) {

        /**
         * Si no existe descripción personalizada,
         * genera una descripción por defecto.
         */
        if (expression == null || expression.isEmpty()) {

            return "Method: "
                    + result.getClass().getSimpleName();
        }

        try {

            /**
             * Reflection:
             * Busca dinámicamente el método id()
             * del objeto retornado.
             *
             * Ejemplo:
             * ProductResponse.id()
             */
            var method = result.getClass().getMethod("id");

            /**
             * Ejecuta dinámicamente el método id()
             * sobre el objeto result.
             */
            Object id = method.invoke(result);

            /**
             * Reemplaza #id por el valor real.
             *
             * Ejemplo:
             * "Product created with id=#id"
             *
             * =>
             *
             * "Product created with id=5"
             */
            return expression.replace("#id", id.toString());

        } catch (Exception e) {

            /**
             * Lanza excepción si ocurre un error
             * durante el uso de Reflection.
             */
            throw new RuntimeException(e);
        }
    }
}