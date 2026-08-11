package com.eventticket.service.impl;

import com.eventticket.config.CacheConfig;
import com.eventticket.dto.CategoryDto;
import com.eventticket.entity.Category;
import com.eventticket.exception.DuplicateResourceException;
import com.eventticket.exception.ResourceNotFoundException;
import com.eventticket.repository.CategoryRepository;
import com.eventticket.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Cacheable(CacheConfig.CATEGORIES_CACHE)
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public List<Category> findAllWithEvents() {
        return categoryRepository.findAllWithEvents();
    }

    @Override
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES_CACHE, allEntries = true)
    public Category create(CategoryDto dto) {
        if (categoryRepository.existsByNameIgnoreCase(dto.getName())) {
            throw new DuplicateResourceException("Category already exists: " + dto.getName());
        }
        Category category = Category.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .icon(dto.getIcon() == null || dto.getIcon().isBlank() ? "bi-tag" : dto.getIcon())
                .build();
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES_CACHE, allEntries = true)
    public Category update(Long id, CategoryDto dto) {
        Category category = findById(id);
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setIcon(dto.getIcon() == null || dto.getIcon().isBlank() ? "bi-tag" : dto.getIcon());
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES_CACHE, allEntries = true)
    public void delete(Long id) {
        Category category = findById(id);
        categoryRepository.delete(category);
    }
}
