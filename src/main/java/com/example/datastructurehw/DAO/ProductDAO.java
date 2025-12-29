package com.example.datastructurehw.DAO;

import com.example.datastructurehw.model.Product;
import com.example.datastructurehw.util.DbConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ProductDAO - Truy cập dữ liệu sản phẩm với CACHE tối ưu
 *
 * DATA STRUCTURE: ConcurrentHashMap<Integer, Product>
 *
 * LÝ DO CHỌN ConcurrentHashMap:
 * 1. THREAD-SAFE: Servlet container chạy đa luồng (multi-thread)
 *    - Nhiều request đồng thời có thể gọi DAO
 *    - HashMap thông thường KHÔNG thread-safe
 *    - ConcurrentHashMap cho phép đọc/ghi đồng thời an toàn
 *
 * 2. HIỆU NĂNG CAO:
 *    - Đọc: O(1) không cần lock
 *    - Ghi: O(1) chỉ lock segment nhỏ (không lock toàn bộ map)
 *    - Tốt hơn Hashtable (lock toàn bộ) và Collections.synchronizedMap
 *
 * 3. CACHE STRATEGY:
 *    - ĐỌC: Kiểm tra cache trước -> không có mới query DB
 *    - GHI: Insert/Update/Delete -> cập nhật DB + cache đồng thời
 *    - INVALIDATE: Xóa cache khi có thay đổi để đảm bảo tính nhất quán
 */
public class ProductDAO {

    // CACHE: ConcurrentHashMap để lưu sản phẩm trong memory
    // Key: productId, Value: Product object
    private static final ConcurrentHashMap<Integer, Product> cache = new ConcurrentHashMap<>();

    /**
     * Lấy tất cả sản phẩm
     * Big-O: O(n) - n là số sản phẩm trong DB
     *
     * KHÔNG dùng cache vì danh sách có thể thay đổi
     * (Có thể cải tiến: cache cả list với TTL - Time To Live)
     */
    public List<Product> findAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id DESC";

        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Product product = extractProductFromResultSet(rs);
                products.add(product);

                // CẬP NHẬT CACHE khi load từ DB
                // Giúp các lần findById() sau nhanh hơn
                cache.put(product.getId(), product);
            }
        }

        return products;
    }

    /**
     * Tìm sản phẩm theo ID - ƯU TIÊN ĐỌC TỪ CACHE
     * Big-O:
     * - Cache HIT: O(1) - đọc từ ConcurrentHashMap
     * - Cache MISS: O(1) - query DB với WHERE id = ? (indexed primary key)
     *
     * @param id ID sản phẩm
     * @return Product hoặc null nếu không tìm thấy
     */
    public Product findById(Integer id) throws SQLException {
        // BƯỚC 1: Kiểm tra CACHE trước - O(1)
        if (cache.containsKey(id)) {
            System.out.println("Cache HIT: Product ID " + id);
            return cache.get(id); // Đọc từ memory, cực nhanh
        }

        // BƯỚC 2: CACHE MISS -> Query DB
        System.out.println("Cache MISS: Query DB for Product ID " + id);
        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Product product = extractProductFromResultSet(rs);

                // BƯỚC 3: LƯU VÀO CACHE cho lần sau
                cache.put(id, product);

                return product;
            }
        }

        return null; // Không tìm thấy
    }

    /**
     * Thêm sản phẩm mới
     * Big-O: O(1) - INSERT với AUTO_INCREMENT
     *
     * CẬP NHẬT CACHE: Thêm vào cache ngay sau khi insert
     */
    public Product insert(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, price, description) VALUES (?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, product.getName());
            pstmt.setBigDecimal(2, product.getPrice());
            pstmt.setString(3, product.getDescription());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Lấy ID tự động sinh ra
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int newId = generatedKeys.getInt(1);
                    product.setId(newId);

                    // THÊM VÀO CACHE ngay lập tức
                    cache.put(newId, product);

                    System.out.println("Inserted + Cached: Product ID " + newId);
                }
            }
        }

        return product;
    }

    /**
     * Cập nhật sản phẩm
     * Big-O: O(1) - UPDATE với WHERE id = ?
     *
     * CACHE INVALIDATION: Xóa cache để tránh dữ liệu cũ
     * Lần đọc sau sẽ query DB lấy dữ liệu mới
     */
    public boolean update(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, price = ?, description = ? WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, product.getName());
            pstmt.setBigDecimal(2, product.getPrice());
            pstmt.setString(3, product.getDescription());
            pstmt.setInt(4, product.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // XÓA CACHE CŨ - Cache invalidation
                cache.remove(product.getId());
                System.out.println("Updated + Invalidated Cache: Product ID " + product.getId());

                // (Có thể cải tiến: put product mới vào cache luôn thay vì remove)
                return true;
            }
        }

        return false;
    }

    /**
     * Xóa sản phẩm
     * Big-O: O(1) - DELETE với WHERE id = ?
     *
     * CACHE INVALIDATION: Xóa khỏi cache
     */
    public boolean delete(Integer id) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // XÓA KHỎI CACHE
                cache.remove(id);
                System.out.println("Deleted + Removed from Cache: Product ID " + id);
                return true;
            }
        }

        return false;
    }

    /**
     * Helper method: Trích xuất Product từ ResultSet
     */
    private Product extractProductFromResultSet(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getBigDecimal("price"),
                rs.getString("description")
        );
    }

    /**
     * Xóa toàn bộ cache (dùng khi cần refresh dữ liệu)
     * Thường gọi sau khi import/sync dữ liệu từ nguồn khác
     */
    public void clearCache() {
        cache.clear();
        System.out.println("Cache cleared");
    }

    /**
     * Lấy số lượng items trong cache (dùng cho monitoring/debug)
     */
    public int getCacheSize() {
        return cache.size();
    }
}
