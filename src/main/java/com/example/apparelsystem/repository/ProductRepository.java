package com.example.apparelsystem.repository;

import com.example.apparelsystem.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, String> {

    @Query("SELECT p FROM Product p WHERE " +
            "(:productID = '' OR p.productID LIKE CONCAT('%', :productID, '%')) AND " +
            "(:supplierID = '' OR p.supplierID LIKE CONCAT('%', :supplierID, '%')) AND " +
            "(:productName = '' OR p.productName LIKE CONCAT('%', :productName, '%')) AND " +
            "(:itemCategory = '' OR p.itemCategory LIKE CONCAT('%', :itemCategory, '%')) AND " +
            "(:color = '' OR p.color LIKE CONCAT('%', :color, '%')) AND " +
            "(:size = '' OR p.size LIKE CONCAT('%', :size, '%')) AND " +
            "(:gender = '' OR p.gender LIKE CONCAT('%', :gender, '%')) AND " +
            "(:targetSalesAgeGroup = '' OR p.targetSalesAgeGroup LIKE CONCAT('%', :targetSalesAgeGroup, '%'))")
    List<Product> searchProducts(
            @Param("productID") String productID,
            @Param("supplierID") String supplierID,
            @Param("productName") String productName,
            @Param("itemCategory") String itemCategory,
            @Param("color") String color,
            @Param("size") String size,
            @Param("gender") String gender,
            @Param("targetSalesAgeGroup") String targetSalesAgeGroup
    );
}