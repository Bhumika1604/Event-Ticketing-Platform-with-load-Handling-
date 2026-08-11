package com.eventticket.service;

import com.eventticket.dto.CategoryDto;
import com.eventticket.entity.Category;

import java.util.List;

public interface CategoryService {
    List<Category> findAll();
    List<Category> findAllWithEvents();
    Category findById(Long id);
    Category create(CategoryDto dto);
    Category update(Long id, CategoryDto dto);
    void delete(Long id);
}
