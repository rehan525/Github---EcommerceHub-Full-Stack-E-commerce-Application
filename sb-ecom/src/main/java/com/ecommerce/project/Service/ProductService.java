package com.ecommerce.project.Service;

import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {


    ProductDTO addProduct(Long categoryId, ProductDTO product);

    ProductResponse getAllProducts();

    ProductResponse findProductByCategoryId(Long categoryId);

    ProductResponse searchProductByKeyword(String keyword);

    ProductDTO updateProductById(Long id, ProductDTO product, Long categoryId);

    ProductDTO deleteProductById(Long id);

    ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException;
}
