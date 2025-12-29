package com.example.datastructurehw.controller;

import com.example.datastructurehw.DAO.ProductDAO;
import com.example.datastructurehw.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * ProductServlet - Controller xử lý các thao tác CRUD sản phẩm
 *
 * LUỒNG XỬ LÝ REQUEST (MVC Model 2):
 * Client (Browser)
 *   → Servlet (Controller) - nhận request, gọi DAO
 *     → DAO (Model) - xử lý logic, truy cập DB/Cache
 *     → Servlet forward dữ liệu
 *   → JSP (View) - hiển thị dữ liệu
 *   → Response về Client
 */
@WebServlet("/products")
public class ProductServlet extends HttpServlet {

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
            action = "list"; // hien thi danh sach mac dinh
        }

        try {
            switch (action) {
                case "new":
                    showNewForm(request, response);
                    break;
                case "edit":
                    showEditForm(request, response);
                    break;
                case "delete":
                    deleteProduct(request, response);
                    break;
                default:
                    listProducts(request, response);
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    /**
     * Xử lý POST request - Lưu dữ liệu (insert/update)
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            saveProduct(request, response);
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    /**
     * ACTION: list - Hiển thị danh sách sản phẩm
     */
    private void listProducts(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        // Gọi DAO lấy danh sách
        List<Product> products = productDAO.findAll();

        // Đưa dữ liệu vào request attribute
        request.setAttribute("products", products);

        // Forward sang JSP
        request.getRequestDispatcher("/WEB-INF/views/product-list.jsp")
                .forward(request, response);
    }

    /**
     * ACTION: new - Hiển thị form thêm mới
     */
    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Forward sang form (không cần dữ liệu)
        request.getRequestDispatcher("/WEB-INF/views/product-form.jsp")
                .forward(request, response);
    }

    /**
     * ACTION: edit - Hiển thị form chỉnh sửa
     */
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        Integer id = Integer.parseInt(request.getParameter("id"));

        // Lấy sản phẩm từ DAO (có thể từ cache)
        Product product = productDAO.findById(id);

        if (product != null) {
            // Đưa product vào request để hiển thị trên form
            request.setAttribute("product", product);
            request.getRequestDispatcher("/WEB-INF/views/product-form.jsp")
                    .forward(request, response);
        } else {
            response.sendRedirect("products?action=list");
        }
    }

    /**
     * ACTION: save - Lưu sản phẩm (insert hoặc update)
     */
    private void saveProduct(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        // Lấy dữ liệu từ form
        String idParam = request.getParameter("id");
        String name = request.getParameter("name");
        BigDecimal price = new BigDecimal(request.getParameter("price"));
        String description = request.getParameter("description");

        if (idParam == null || idParam.isEmpty()) {
            // ID rỗng -> INSERT
            Product newProduct = new Product(name, price, description);
            productDAO.insert(newProduct);
        } else {
            // Có ID -> UPDATE
            Integer id = Integer.parseInt(idParam);
            Product product = new Product(id, name, price, description);
            productDAO.update(product);
        }

        // Sau khi lưu -> redirect về danh sách
        response.sendRedirect("products?action=list");
    }

    /**
     * ACTION: delete - Xóa sản phẩm
     */
    private void deleteProduct(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        Integer id = Integer.parseInt(request.getParameter("id"));
        productDAO.delete(id);

        // Sau khi xóa -> redirect về danh sách
        response.sendRedirect("products?action=list");
    }
}
