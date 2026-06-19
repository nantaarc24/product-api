package com.tecylab.product_api.service;

import com.tecylab.product_api.dto.ProductRequest;
import com.tecylab.product_api.dto.ProductResponse;

import java.util.List;

public interface ProductService {

    //GET
    List<ProductResponse> getProducts();
    ProductResponse getProductById(Long id);

    //POST
    ProductResponse createProduct(ProductRequest productRequest);

    //PUT
    ProductResponse updateProduct(Long id, ProductRequest productRequest);

    //DELETE
    void deleteProduct(Long id);

}
