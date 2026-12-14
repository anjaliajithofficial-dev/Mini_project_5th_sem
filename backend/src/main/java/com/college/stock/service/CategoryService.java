// CategoryService.java
package com.college.stock.service;

import com.college.stock.entity.Category;
import com.college.stock.repo.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository repo;
    public CategoryService(CategoryRepository repo) { this.repo = repo; }

    public List<Category> all() { return repo.findAll(); }

    @Transactional
    public Category create(String name, String description) {
        if (repo.existsByNameIgnoreCase(name))
            throw new RuntimeException("Category already exists: " + name);
        return repo.save(Category.builder().name(name).description(description).build());
    }
}