package com.grabfood.merchant.controller;

import com.grabfood.merchant.domain.Category;
import com.grabfood.merchant.domain.MenuItem;
import com.grabfood.merchant.domain.Merchant;
import com.grabfood.merchant.repository.CategoryRepository;
import com.grabfood.merchant.repository.MenuItemRepository;
import com.grabfood.merchant.repository.MerchantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/merchants")
public class MerchantController {

    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @GetMapping
    public ResponseEntity<List<Merchant>> getActiveMerchants() {
        return ResponseEntity.ok(merchantRepository.findByIsOpenTrue());
    }

    @PostMapping
    public ResponseEntity<Merchant> createMerchant(@RequestBody Merchant merchant) {
        return ResponseEntity.ok(merchantRepository.save(merchant));
    }

    @GetMapping("/{merchantId}/categories")
    public ResponseEntity<List<Category>> getCategories(@PathVariable UUID merchantId) {
        return ResponseEntity.ok(categoryRepository.findByMerchantId(merchantId));
    }

    @PostMapping("/{merchantId}/categories")
    public ResponseEntity<?> addCategory(@PathVariable UUID merchantId, @RequestBody Category category) {
        Optional<Merchant> merchantOpt = merchantRepository.findById(merchantId);
        if (merchantOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        category.setMerchant(merchantOpt.get());
        return ResponseEntity.ok(categoryRepository.save(category));
    }

    @GetMapping("/categories/{categoryId}/items")
    public ResponseEntity<List<MenuItem>> getMenuItems(@PathVariable UUID categoryId) {
        return ResponseEntity.ok(menuItemRepository.findByCategoryId(categoryId));
    }

    @PostMapping("/categories/{categoryId}/items")
    public ResponseEntity<?> addMenuItem(@PathVariable UUID categoryId, @RequestBody MenuItem item) {
        Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
        if (categoryOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        item.setCategory(categoryOpt.get());
        return ResponseEntity.ok(menuItemRepository.save(item));
    }
}
