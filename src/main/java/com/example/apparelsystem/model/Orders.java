package com.example.apparelsystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "orders")
public class Orders {

    @Id
    @Column(name = "OrderID", length = 8)
    private String orderID;

    @Column(name = "SupplierID", length = 8)
    private String supplierID;

    @Column(name = "ProductID", length = 8)
    private String productID;

    @Column(name = "RequestDate")
    private LocalDate requestDate;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "DesiredDeliveryDate")
    private LocalDate desiredDeliveryDate;

    // --- Getter / Setter ---
    public String getOrderID() { return orderID; }
    public void setOrderID(String orderID) { this.orderID = orderID; }

    public String getSupplierID() { return supplierID; }
    public void setSupplierID(String supplierID) { this.supplierID = supplierID; }

    public String getProductID() { return productID; }
    public void setProductID(String productID) { this.productID = productID; }

    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public LocalDate getDesiredDeliveryDate() { return desiredDeliveryDate; }
    public void setDesiredDeliveryDate(LocalDate desiredDeliveryDate) { this.desiredDeliveryDate = desiredDeliveryDate; }
}