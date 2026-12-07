package com.example.apparelsystem.repository;

import com.example.apparelsystem.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, String> {

    @Query("SELECT o FROM Orders o WHERE " +
            "(:orderID = '' OR o.orderID LIKE CONCAT('%', :orderID, '%')) AND " +
            "(:supplierID = '' OR o.supplierID LIKE CONCAT('%', :supplierID, '%')) AND " +
            "(:productID = '' OR o.productID LIKE CONCAT('%', :productID, '%'))")
    List<Orders> searchOrders(
            @Param("orderID") String orderID,
            @Param("supplierID") String supplierID,
            @Param("productID") String productID
    );
}