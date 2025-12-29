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


    public void addItem(Product product, int quantity) {   // Them san pham
        Integer productId = product.getId();

        //  Kiem tra san pham da co trong gio hang chua
        if (items.containsKey(productId)) {
            // co' -> tang so luong
            // Kh co' -> them moi
            items.put(productId, new CartItem(product, quantity)); // O(1)
        }
    }

    /**
     * Cập nhật số lượng sản phẩm
     * Big-O: O(1) - HashMap.get()
     *
     * @param productId id sản phẩm
     * @param quantity số lượng mới
     */
    public void updateQuantity(Integer productId, int quantity) {
        if (items.containsKey(productId)) { // O(1)
            if (quantity <= 0) {
                removeItem(productId); // Nếu quantity <= 0 thì xóa
            } else {
                items.get(productId).setQuantity(quantity); // O(1)
            }
        }
    }

    /**
     * Xóa sản phẩm khỏi giỏ
     * Big-O: O(1) - HashMap.remove()
     */
    public void removeItem(Integer productId) {
        items.remove(productId); // O(1)
    }

    /**
     * Xóa toàn bộ giỏ hàng
     * Big-O: O(1) - clear() chỉ reset internal array
     */
    public void clear() {
        items.clear();
    }

    /**
     * Lấy danh sách items để hiển thị
     * Trả về Collection để duyệt trong JSP
     */
    public Collection<CartItem> getItems() {
        return items.values();
    }

    /**
     * Tính tổng số lượng sản phẩm trong giỏ
     * Big-O: O(n) - phải duyệt hết items
     */
    public int getTotalQuantity() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * Tính tổng tiền giỏ hàng
     * Big-O: O(n) - phải duyệt hết items
     */
    public BigDecimal getTotalAmount() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Kiểm tra giỏ hàng có rỗng không
     * Big-O: O(1)
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Số lượng sản phẩm khác nhau trong giỏ
     * Big-O: O(1)
     */
    public int getSize() {
        return items.size();
    }
}
