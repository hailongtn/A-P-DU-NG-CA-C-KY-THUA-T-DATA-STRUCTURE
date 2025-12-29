package com.example.datastructurehw.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

/**
 * Giỏ hàng - lưu trong session
 *
 * DATA STRUCTURE: Sử dụng LinkedHashMap<Integer, CartItem>
 * - Key: productId (Integer)
 * - Value: CartItem
 *
 * LÝ DO CHỌN LinkedHashMap thay vì List:
 * 1. TRA CỨU NHANH: O(1) khi tìm sản phẩm theo id
 *    - List phải duyệt tuần tự O(n)
 * 2. CẬP NHẬT NHANH: O(1) khi thay đổi quantity
 *    - List phải tìm index trước O(n)
 * 3. XÓA NHANH: O(1) khi remove sản phẩm
 *    - List.remove() là O(n)
 * 4. LinkedHashMap GIỮ THỨ TỰ THÊM VÀO
 *    - HashMap thông thường không đảm bảo thứ tự
 *    - User thấy sản phẩm theo thứ tự đã thêm
 */
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;

    // LinkedHashMap: kết hợp ưu điểm HashMap (O(1)) + giữ thứ tự insertion
    private Map<Integer, CartItem> items;

    public Cart() {
        this.items = new LinkedHashMap<>();
    }


    public void addItem(Product product, int quantity) {
        Integer productId = product.getId();

        if (items.containsKey(productId)) {
            CartItem item = items.get(productId);
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            items.put(productId, new CartItem(product, quantity));
        }
    }

    public void updateQuantity(Integer productId, int quantity) {
        if (items.containsKey(productId)) {
            if (quantity <= 0) {
                removeItem(productId);
            } else {
                items.get(productId).setQuantity(quantity);
            }
        }
    }

    public void removeItem(Integer productId) {
        items.remove(productId);
    }

    public void clear() {
        items.clear();
    }

    public Collection<CartItem> getItems() {
        return items.values();
    }

    public int getTotalQuantity() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public BigDecimal getTotalAmount() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getSize() {
        return items.size();
    }
}
