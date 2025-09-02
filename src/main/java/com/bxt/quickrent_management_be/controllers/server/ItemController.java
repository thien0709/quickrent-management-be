package com.bxt.quickrent_management_be.controllers.server;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.dto.reponse.UserResponse;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.services.ItemService;
import com.bxt.quickrent_management_be.services.UserService;
import com.bxt.quickrent_management_be.services.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/admin/items")
public class ItemController {

    private final ItemService itemService;
    private final UserService userService;
    private final CategoryService categoryService;

    public ItemController(ItemService itemService,
                          UserService userService,
                          CategoryService categoryService) {
        this.itemService = itemService;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "editId", required = false) Long editId,
            Model model
    ) {
        // 1) Danh sách item
        ItemRequest req = new ItemRequest();
        req.setTitle(q);
        req.setCategoryId(categoryId);

        Page<ItemResponse> result = itemService.searchItems(
                req, page, size, null, null, null
        );

        // 2) Dropdown filter + popup: luôn nạp categories và users
        List<Category> categories = safeCategories();
        List<UserResponse> users = safeUsersForOwner();

        model.addAttribute("page", result);
        model.addAttribute("q", q);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("size", size);

        model.addAttribute("categories", categories);
        model.addAttribute("users", users);

        // 3) Form tạo mới (popup)
        model.addAttribute("createForm", new ItemRequest());

        // 4) Form sửa (popup) nếu có editId
        if (editId != null) {
            try {
                ItemResponse detail = itemService.getItemById(editId);
                ItemRequest editForm = new ItemRequest();
                editForm.setCategoryId(detail.getCategoryId());
                editForm.setTitle(detail.getTitle());
                editForm.setDescription(detail.getDescription());
                editForm.setDepositAmount(detail.getDepositAmount());
                editForm.setRentalPricePerHour(detail.getRentalPricePerHour());
                editForm.setConditionStatus(detail.getConditionStatus());
                editForm.setAvailabilityStatus(detail.getAvailabilityStatus());
                editForm.setIsActive(detail.getIsActive());

                model.addAttribute("editItemId", editId);
                model.addAttribute("editOwnerId", detail.getOwnerId());
                model.addAttribute("editForm", editForm);
                model.addAttribute("openEditModal", true);
            } catch (Exception ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }

        return "pages/item_manager";
    }

    // CREATE (từ popup)
    @PostMapping
    public String createSubmit(
            @ModelAttribute("createForm") ItemRequest form,
            @RequestParam(name = "userId") Long userId,
            @RequestParam(name = "images", required = false) MultipartFile[] images,
            RedirectAttributes ra
    ) {
        try {
            List<MultipartFile> imgs = images != null ? Arrays.asList(images) : List.of();
            itemService.addItem(form, imgs, userId);
            ra.addFlashAttribute("success", "Đã tạo item thành công.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/items";
    }

    // EDIT (từ popup)
    @PostMapping("/{id}/edit")
    public String editSubmit(@PathVariable Long id,
                             @ModelAttribute("editForm") ItemRequest form,
                             RedirectAttributes ra) {
        try {
            itemService.editItem(id, form);
            ra.addFlashAttribute("success", "Đã cập nhật item #" + id);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            // mở lại modal edit
            return "redirect:/admin/items?editId=" + id;
        }
        return "redirect:/admin/items";
    }

    // DELETE
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            itemService.deleteItem(id);
            ra.addFlashAttribute("success", "Đã xóa item #" + id);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/items";
    }

    /* helpers */
    private List<UserResponse> safeUsersForOwner() {
        try {
            // service getUsers(role + isActive)
            return userService.getUsers(Map.of(
                    "role", "USER",
                    "isActive", "true"
            ));
        } catch (Exception e) {
            return List.of();
        }
    }

    private List<Category> safeCategories() {
        try {
            return categoryService.getAllCategories();
        } catch (Exception e) {
            return List.of();
        }
    }
}
