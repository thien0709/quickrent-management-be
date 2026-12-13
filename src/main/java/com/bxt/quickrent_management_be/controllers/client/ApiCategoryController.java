package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.request.CategoryRequest;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.services.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiCategoryController {

    @Autowired
    private CategoryService categoryService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/categories")
    public ResponseEntity<?> addCategory(@ModelAttribute CategoryRequest category) {
        Category cate = categoryService.addCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cate);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/categories/{id}")
    public ResponseEntity<?> updateCategory(
            @PathVariable("id") Long id,
            @ModelAttribute CategoryRequest categoryRequest
    ) {
        Category cate = categoryService.updateCategory(id, categoryRequest);
        return ResponseEntity.ok(cate);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable("id") Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok("Category deleted successfully");
    }

    @GetMapping("/categories")
    public ResponseEntity<?> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }
}
