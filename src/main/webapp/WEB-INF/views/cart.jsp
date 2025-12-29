<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Giỏ Hàng</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        table { border-collapse: collapse; width: 100%; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background-color: #FF9800; color: white; }
        .total { font-size: 18px; font-weight: bold; margin-top: 20px; text-align: right; }
        .btn { padding: 8px 16px; text-decoration: none; margin: 0 4px; border: none; border-radius: 4px; cursor: pointer; }
        .btn-update { background-color: #2196F3; color: white; }
        .btn-clear { background-color: #f44336; color: white; }
        .btn-continue { background-color: #4CAF50; color: white; }
        .quantity-input { width: 60px; text-align: center; }
    </style>
</head>
<body>
    <h1>🛒 Giỏ Hàng Của Bạn</h1>

    <c:choose>
        <c:when test="${empty sessionScope.cart}">
            <p>Giỏ hàng trống. <a href="products?action=list">Tiếp tục mua sắm</a></p>
        </c:when>
        <c:otherwise>
            <form method="post" action="cart">
                <input type="hidden" name="action" value="update"/>

                <table>
                    <thead>
                        <tr>
                            <th>Sản Phẩm</th>
                            <th>Giá</th>
                            <th>Số Lượng</th>
                            <th>Thành Tiền</th>
                            <th>Thao Tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%--
                            Duyệt cart.items (Collection<CartItem>)
                            Big-O: O(n) - n là số sản phẩm trong giỏ
                        --%>
                        <c:forEach var="item" items="${sessionScope.cart.items}">
                            <tr>
                                <td>${item.product.name}</td>
                                <td>
                                    <fmt:formatNumber value="${item.product.price}"
                                                      type="currency" currencySymbol="₫" maxFractionDigits="0"/>
                                </td>
                                <td>
                                    <input type="number"
                                           name="quantity_${item.product.id}"
                                           value="${item.quantity}"
                                           min="1"
                                           class="quantity-input"/>
                                </td>
                                <td>
                                    <fmt:formatNumber value="${item.subtotal}"
                                                      type="currency" currencySymbol="₫" maxFractionDigits="0"/>
                                </td>
                                <td>
                                    <a href="cart?action=remove&id=${item.product.id}"
                                       class="btn btn-clear"
                                       onclick="return confirm('Xóa sản phẩm này?')">Xóa</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <div class="total">
                    <p>Tổng số lượng: <strong>${sessionScope.cart.totalQuantity}</strong></p>
                    <p>Tổng tiền:
                        <strong style="color: #f44336; font-size: 24px;">
                            <fmt:formatNumber value="${sessionScope.cart.totalAmount}"
                                              type="currency" currencySymbol="₫" maxFractionDigits="0"/>
                        </strong>
                    </p>
                </div>

                <div style="margin-top: 20px;">
                    <button type="submit" class="btn btn-update">Cập Nhật Giỏ Hàng</button>
                    <a href="cart?action=clear" class="btn btn-clear"
                       onclick="return confirm('Xóa toàn bộ giỏ hàng?')">Xóa Giỏ Hàng</a>
                    <a href="products?action=list" class="btn btn-continue">Tiếp Tục Mua Sắm</a>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</body>
</html>

