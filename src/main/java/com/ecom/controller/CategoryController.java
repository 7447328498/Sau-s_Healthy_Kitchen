package com.ecom.controller;

import com.ecom.model.Category;
import com.ecom.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/category/{id}")
    public String getCategoryById(@PathVariable("id") Integer id, Model model) {

        // Fetch category by ID (int)
        Category category = categoryService.getCategoryById(id);

        // If category not found → redirect to homepage
        if (category == null) {
            return "redirect:/";
        }

        // Add category to UI
        model.addAttribute("category", category);

        // Load category detail page
        return "category-detail";
    }
}
