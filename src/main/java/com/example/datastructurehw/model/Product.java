package com.example.datastructurehw.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * JavaBean đại diện cho sản phẩm
 * Implements Serializable để có thể lưu vào session
 */
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    private BigDecimal price;
    private String description;

    // Constructor mặc định (bắt buộc cho JavaBean)
    public Product() {
    }

    // Constructor đầy đủ tham số
    public Product(Integer id, String name, BigDecimal price, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
    }

    // Constructor không có id (dùng khi insert)
    public Product(String name, BigDecimal price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', price=" + price + "}";
    }
}
