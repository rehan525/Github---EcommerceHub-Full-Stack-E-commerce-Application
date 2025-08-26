package com.ecommerce.project.Service;


import com.ecommerce.project.Model.Category;
import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.Repository.CategoryRepo;
import com.ecommerce.project.exceptions.APIExceptions;
import com.ecommerce.project.payload.CategoryResponse;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    private CategoryRepo categoryRepo;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    public CategoryService(CategoryRepo categoryRepo) {
        this.categoryRepo = categoryRepo;
    }


    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder){
        Sort sortByAndOrder =sortOrder.equalsIgnoreCase("asc")? Sort.by(sortBy).ascending():Sort.by(sortBy).descending();


        Pageable pageDetails = PageRequest.of(pageNumber, pageSize,sortByAndOrder);
        Page<Category> categoryPage = categoryRepo.findAll(pageDetails);

        List<Category> categories = categoryPage.getContent();
        if(categories.isEmpty()){
            throw new APIExceptions("No Categories Found !");
        }
        List<CategoryDTO> categoryDTOS = categories.stream().map(category -> modelMapper.map(category, CategoryDTO.class)).toList();

        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setLastPage(categoryPage.isLast());

        return categoryResponse;
    }

    public Optional<Category> getCategoryById(Long id) {
        return categoryRepo.findById(id);
    }

    public CategoryDTO addCategory(CategoryDTO categoryDTO){
        Category category = modelMapper.map(categoryDTO, Category.class);
        Category savedCategory1 = categoryRepo.findByCategoryName(category.getCategoryName());
        if(savedCategory1!=null){
            throw new APIExceptions("Category " + category.getCategoryName() + " already exists !");
        }
        Category savedCategory =  categoryRepo.save(category);
        return modelMapper.map(savedCategory, CategoryDTO.class);
    }

    public CategoryDTO deleteCategory(Long id) {
        Category category = categoryRepo.findById(id)
                .orElseThrow(() -> new APIExceptions("Category with id " + id + " not found !"));
        categoryRepo.delete(category);
        return modelMapper.map(category, CategoryDTO.class);

    }

    public Optional<CategoryDTO> updateCategory(CategoryDTO categoryDTO){
        CategoryDTO categoryDTO1 = categoryRepo.findById(categoryDTO.getId())
                .map(category -> {
                    category.setCategoryName(categoryDTO.getCategoryName());
                    return categoryRepo.save(category);
                })
                .map(category -> modelMapper.map(category, CategoryDTO.class))
                .orElseThrow(() -> new APIExceptions("Category with id " + categoryDTO.getId() + " not found !"));
        return Optional.of(categoryDTO1);
    }

}
