package com.tecylab.product_api.controller;

import com.tecylab.product_api.dto.ProductRequest;
import com.tecylab.product_api.dto.ProductResponse;
import com.tecylab.product_api.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(
            summary = "Obtener todos los Productos",
            description = "Devuelve toda la lista disponibles de productos en el sistema")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Lista de Productos",
                        content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponse.class)))
            })
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts(){
        return ResponseEntity.status(HttpStatus.OK).body(productService.getProducts());
    }

    @Operation(summary = "Obtener producto por ID",
            description = "Buscar un producto por su identificador único")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id){
        return ResponseEntity.status(HttpStatus.OK).body(productService.getProductById(id));
    }

    @Operation(summary = "Crear un nuevo producto",
            description = "Crea un producto con los datos proporcionados")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Producto creado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos en la petición",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest productRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(productRequest));
    }

    @Operation(summary = "Actualizar un producto",
        description = "Actualiza los datos de un producto existente usando su ID")
    @ApiResponses(
            value = {
                    @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente",
                        content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductResponse.class))),
                    @ApiResponse(
                            responseCode = "400", description = "Datos inválidos en la petición",
                            content = @Content),
                    @ApiResponse(
                            responseCode = "404", description = "Producto no encontrado",
                            content = @Content
                    )
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest productRequest){

        return ResponseEntity.status(HttpStatus.OK).body(productService.updateProduct(id, productRequest));
    }


    @Operation(summary = "Eliminar un producto",
            description = "Elimina un producto existente usando su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ProductResponse> deleteProduct(@PathVariable Long id){
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
