package com.ecommerce.project.Service;


import com.ecommerce.project.Model.Category;
import com.ecommerce.project.Model.Product;
import com.ecommerce.project.Repository.CategoryRepo;
import com.ecommerce.project.Repository.ProductRepo;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService{


    @Autowired
    private CategoryRepo categoryRepo;

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FileService fileService;

    @Value("${project.image}")
    private String path;

    @Override
    public ProductDTO addProduct(Long categoryId, ProductDTO productDTO) {

        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Category","CategoryId",categoryId));
        Product product = modelMapper.map(productDTO, Product.class);
        product.setCategory(category);
        product.setImage("default.png");
        double specialPrice = product.getPrice() - (product.getDiscount()*0.01)* product.getPrice();
        product.setSpecialPrice(specialPrice);
        Product savedProduct= productRepo.save(product);
        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    @Override
    public ProductResponse getAllProducts() {
        List<Product> products = productRepo.findAll();
        List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product, ProductDTO.class)).toList();

        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        return productResponse;

    }

    @Override
    public ProductResponse findProductByCategoryId(Long categoryId) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Category","CategoryId",categoryId));

        List<Product> products = productRepo.findByCategoryOrderByPriceAsc(category);

        List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product, ProductDTO.class)).toList();

        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        return productResponse;

    }

    @Override
    public ProductResponse searchProductByKeyword(String keyword) {

        List<Product> products = productRepo.findByProductNameLikeIgnoreCase('%' + keyword + '%');

        List<ProductDTO> productDTOS = products.stream().map(product -> modelMapper.map(product, ProductDTO.class)).toList();

        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        return productResponse;
    }

    @Override
    public ProductDTO updateProductById(Long id, ProductDTO productDTO, Long categoryId) {
        Product product1 = productRepo.findById(id)
                .orElseThrow(()->
                        new ResourceNotFoundException("Product","ProductId",id));

        Category category1 = categoryRepo.findById(categoryId)
                        .orElseThrow(()->
                                new ResourceNotFoundException("Category","CategoryId",categoryId));

        Product product = modelMapper.map(productDTO, Product.class);
        product1.setProductName(product.getProductName());
        product1.setPrice(product.getPrice());
        product1.setDiscount(product.getDiscount());
        product1.setDescription(product.getDescription());
        product1.setCategory(product.getCategory());
        double specialPrice = product.getPrice() - (product.getDiscount()*0.01)* product.getPrice();
        product1.setSpecialPrice(specialPrice);
        product1.setCategory(category1);
        Product savedProduct= productRepo.save(product1);
        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProductById(Long id) {
        Product product = productRepo.findById(id)
                .orElseThrow(()->
                        new ResourceNotFoundException("Product","ProductId",id));
        productRepo.delete(product);

        return modelMapper.map(product, ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        //Get product from database
        Product productFromDb = productRepo.findById(productId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Product","ProductId",productId));

        //upload image to server
        //Get the file name of uploaded image

        String fileName = fileService.uploadImage(path,image);

        //Updating the new name to the product
        productFromDb.setImage(fileName);
        //save updated product
        Product savedProduct = productRepo.save(productFromDb);
        //return DTO after mapping product to DTO
        return modelMapper.map(savedProduct, ProductDTO.class);
    }


}
