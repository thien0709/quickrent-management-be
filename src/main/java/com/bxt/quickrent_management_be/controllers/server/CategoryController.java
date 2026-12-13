package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.request.CategoryRequest;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.services.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * Hiển thị danh sách tất cả categories
     */
    @GetMapping
    public String getAllCategories(Model model) {
        try {
            List<Category> categories = categoryService.getAllCategories();
            model.addAttribute("categories", categories);
            return "pages/categories/list";
        } catch (Exception e) {
            model.addAttribute("error", "Có lỗi xảy ra khi tải danh sách danh mục");
            return "pages/categories/list";
        }
    }

    /**
     * Hiển thị form thêm category mới
     */
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("categoryRequest", new CategoryRequest());
        model.addAttribute("pageTitle", "Thêm danh mục mới");
        return "pages/categories/form";
    }

    /**
     * Xử lý thêm category mới
     */
    @PostMapping("/add")
    public String addCategory(@Valid @ModelAttribute CategoryRequest categoryRequest,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Thêm danh mục mới");
            return "pages/categories/form";
        }

        try {
            categoryService.addCategory(categoryRequest);
            redirectAttributes.addFlashAttribute("success", "Thêm danh mục thành công!");
            return "redirect:/admin/categories";
        } catch (Exception e) {
            model.addAttribute("error", "Có lỗi xảy ra khi thêm danh mục: " + e.getMessage());
            model.addAttribute("pageTitle", "Thêm danh mục mới");
            return "pages/categories/form";
        }
    }

    /**
     * Hiển thị form chỉnh sửa category
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Category category = categoryService.getCategoryById(id);

            // Tạo CategoryRequest từ Category để hiển thị trong form
            CategoryRequest categoryRequest = new CategoryRequest();
            categoryRequest.setName(category.getName());
            categoryRequest.setDescription(category.getDescription());

            model.addAttribute("categoryRequest", categoryRequest);
            model.addAttribute("categoryId", id);
            model.addAttribute("currentImageUrl", category.getImageUrl());
            model.addAttribute("pageTitle", "Chỉnh sửa danh mục");
            return "pages/categories/form";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục");
            return "redirect:/admin/categories";
        }
    }

    /**
     * Xử lý cập nhật category
     */
    @PostMapping("/edit/{id}")
    public String updateCategory(@PathVariable Long id,
                                 @Valid @ModelAttribute CategoryRequest categoryRequest,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            try {
                Category category = categoryService.getCategoryById(id);
                model.addAttribute("categoryId", id);
                model.addAttribute("currentImageUrl", category.getImageUrl());
                model.addAttribute("pageTitle", "Chỉnh sửa danh mục");
                return "pages/categories/form";
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error", "Không tìm thấy danh mục");
                return "redirect:/admin/categories";
            }
        }

        try {
            categoryService.updateCategory(id, categoryRequest);
            redirectAttributes.addFlashAttribute("success", "Cập nhật danh mục thành công!");
            return "redirect:/admin/categories";
        } catch (Exception e) {
            model.addAttribute("error", "Có lỗi xảy ra khi cập nhật danh mục: " + e.getMessage());
            model.addAttribute("categoryId", id);
            model.addAttribute("pageTitle", "Chỉnh sửa danh mục");
            return "pages/categories/form";
        }
    }

    /**
     * Xóa category
     */
    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean deleted = categoryService.deleteCategory(id);
            if (deleted) {
                redirectAttributes.addFlashAttribute("success", "Xóa danh mục thành công!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Không thể xóa danh mục");
            }
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi không mong muốn xảy ra khi xóa danh mục");
        }
        return "redirect:/admin/categories";
    }
}