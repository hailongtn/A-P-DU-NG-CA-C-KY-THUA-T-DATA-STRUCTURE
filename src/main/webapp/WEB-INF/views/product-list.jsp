<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Danh Sách Sản Phẩm</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        table { border-collapse: collapse; width: 100%; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background-color: #4CAF50; color: white; }
        tr:hover { background-color: #f5f5f5; }
        .btn { padding: 8px 16px; text-decoration: none; margin: 0 4px; border-radius: 4px; display: inline-block; }
        .btn-add { background-color: #4CAF50; color: white; }
        .btn-edit { background-color: #2196F3; color: white; }
        .btn-delete { background-color: #f44336; color: white; }
        .btn-cart { background-color: #FF9800; color: white; }
        .header { display: flex; justify-content: space-between; align-items: center; }
    </style>
</head>
<body>
    <div class="header">
        <h1>Quản Lý Sản Phẩm</h1>
        <div>
            <a href="cart?action=view" class="btn btn-cart">
                🛒 Giỏ Hàng
                <c:if test="${not empty sessionScope.cart}">
                    (${sessionScope.cart.totalQuantity})
                </c:if>
            </a>
            <a href="products?action=new" class="btn btn-add">+ Thêm Sản Phẩm</a>
        </div>
    </div>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Tên Sản Phẩm</th>
                <th>Giá</th>
                <th>Mô Tả</th>
                <th>Thao Tác</th>
            </tr>
        </thead>
        <tbody>
            <%--
                JSTL forEach: duyệt danh sách products
                Big-O: O(n) - n là số sản phẩm
            --%>
            <c:forEach var="product" items="${products}">
                <tr>
                    <td>${product.id}</td>
                    <td>${product.name}</td>
                    <td>
                        <%-- Format số tiền với JSTL --%>
                        <fmt:formatNumber value="${product.price}" type="currency"
                                          currencySymbol="₫" maxFractionDigits="0"/>
                    </td>
                    <td>${product.description}</td>
                    <td>
                        <a href="cart?action=add&id=${product.id}"
                           class="btn btn-cart">Thêm vào giỏ</a>
                        <a href="products?action=edit&id=${product.id}"
                           class="btn btn-edit">Sửa</a>
                        <a href="products?action=delete&id=${product.id}"
                           class="btn btn-delete"
                           onclick="return confirm('Xác nhận xóa?')">Xóa</a>
                    </td>
                </tr>
            </c:forEach>

            <%-- Hiển thị thông báo nếu không có sản phẩm --%>
            <c:if test="${empty products}">
                <tr>
                    <td colspan="5" style="text-align: center;">
                        Chưa có sản phẩm nào
                    </td>
                </tr>
            </c:if>
        </tbody>
    </table>
</body>
</html>

