package com.ecom.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ecom.model.Product;



public interface ProductRepository extends JpaRepository<Product, Integer> {

	List<Product> findByIsActiveTrue();

	List<Product> findByCategoryIgnoreCaseAndIsActiveTrue(String category);

	Page<Product> findByCategoryIgnoreCaseAndIsActiveTrue(String category, Pageable pageable);

	List<Product> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String title, String category);

	Page<Product> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String title, String category,
			Pageable pageable);

	Page<Product> findByIsActiveTrue(Pageable pageable);

	Page<Product> findByIsActiveTrueAndTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String title,
			String category, Pageable pageable);

	List<Product> findByCategoryIgnoreCase(String name);

	List<Product> findByCategory(String category);

	Page<Product> findByisActiveTrueAndTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String ch, String ch2,
			Pageable pageable);

	Page<Product> findByCategory(Pageable pageable, String category);
}
