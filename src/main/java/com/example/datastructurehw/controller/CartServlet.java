package com.example.datastructurehw.controller;

import com.example.datastructurehw.DAO.ProductDAO;
import com.example.datastructurehw.model.Cart;
import com.example.datastructurehw.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * CartServlet - Controller xử lý giỏ hàng
 *
 * Giỏ hàng lưu trong SESSION - mỗi user có 1 giỏ riêng
 */
@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "view";
        }

        try {
            switch (action) {
                case "add":
                    addToCart(request, response);
                    break;
                case "remove":
                    removeFromCart(request, response);
                    break;
                case "clear":
                    clearCart(request, response);
                    break;
                default:
                    viewCart(request, response);
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("update".equals(action)) {
            updateCart(request, response);
        }
    }

    /**
     * Lấy hoặc tạo giỏ hàng từ session
     * Big-O: O(1) - truy cập session attribute
     */
    private Cart getCart(HttpServletRequest request) {
        HttpSession session = request.getSession();
        Cart cart = (Cart) session.getAttribute("cart");

        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }

        return cart;
    }

    /**
     * ACTION: add - Thêm sản phẩm vào giỏ
     * Big-O: O(1) - findById có cache + Cart.addItem là O(1)
     */
    private void addToCart(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        Integer productId = Integer.parseInt(request.getParameter("id"));
        int quantity = 1; // Mặc định thêm 1

        String quantityParam = request.getParameter("quantity");
        if (quantityParam != null) {
            quantity = Integer.parseInt(quantityParam);
        }

        // Lấy sản phẩm từ DAO (có thể từ cache)
        Product product = productDAO.findById(productId);

        if (product != null) {
            Cart cart = getCart(request);
            cart.addItem(product, quantity); // O(1)
        }

        // Redirect về trang trước hoặc giỏ hàng
        String referer = request.getHeader("Referer");
        response.sendRedirect(referer != null ? referer : "cart?action=view");
    }

    /**
     * ACTION: remove - Xóa sản phẩm khỏi giỏ
     * Big-O: O(1) - Cart.removeItem
     */
    private void removeFromCart(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Integer productId = Integer.parseInt(request.getParameter("id"));

        Cart cart = getCart(request);
        cart.removeItem(productId); // O(1)

        response.sendRedirect("cart?action=view");
    }

    /**
     * ACTION: update - Cập nhật số lượng nhiều sản phẩm
     * Big-O: O(k) - k là số sản phẩm được cập nhật
     */
    private void updateCart(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Cart cart = getCart(request);

        // Duyệt tất cả parameter "quantity_<productId>"
        request.getParameterMap().forEach((key, values) -> {
            if (key.startsWith("quantity_")) {
                Integer productId = Integer.parseInt(key.substring(9));
                int quantity = Integer.parseInt(values[0]);
                cart.updateQuantity(productId, quantity); // O(1) mỗi lần
            }
        });

        response.sendRedirect("cart?action=view");
    }

    /**
     * ACTION: clear - Xóa toàn bộ giỏ hàng
     * Big-O: O(1)
     */
    private void clearCart(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        Cart cart = getCart(request);
        cart.clear();

        response.sendRedirect("cart?action=view");
    }

    /**
     * ACTION: view - Hiển thị giỏ hàng
     */
    private void viewCart(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Cart đã có trong session, JSP sẽ đọc trực tiếp
        request.getRequestDispatcher("/WEB-INF/views/cart.jsp")
                .forward(request, response);
    }
}
