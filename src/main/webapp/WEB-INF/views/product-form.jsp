<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>
        <c:choose>
            <c:when test="${not empty product}">Chỉnh Sửa Sản Phẩm</c:when>
            <c:otherwise>Thêm Sản Phẩm Mới</c:otherwise>
        </c:choose>
    </title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        .form-container { max-width: 600px; margin: 0 auto; }
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; font-weight: bold; }
        input, textarea { width: 100%; padding: 8px; box-sizing: border-box; }
        textarea { height: 100px; resize: vertical; }
        .btn { padding: 10px 20px; margin: 10px 5px 0 0; cursor: pointer; border: none; border-radius: 4px; }
        .btn-save { background-color: #4CAF50; color: white; }
        .btn-cancel { background-color: #f44336; color: white; text-decoration: none; display: inline-block; }
    </style>
</head>
<body>
    <div class="form-container">
        <h1>
            <c:choose>
                <c:when test="${not empty product}">Chỉnh Sửa Sản Phẩm</c:when>
                <c:otherwise>Thêm Sản Phẩm Mới</c:otherwise>
            </c:choose>
        </h1>

        <form method="post" action="products">
            <%-- Hidden input cho ID (nếu là edit) --%>
            <c:if test="${not empty product}">
                <input type="hidden" name="id" value="${product.id}"/>
            </c:if>

            <div class="form-group">
                <label for="name">Tên Sản Phẩm:</label>
                <input type="text" id="name" name="name"
                       value="${product.name}" required/>
            </div>

            <div class="form-group">
                <label for="price">Giá (VNĐ):</label>
                <input type="number" id="price" name="price"
                       value="${product.price}" step="1000" min="0" required/>
            </div>

            <div class="form-group">
                <label for="description">Mô Tả:</label>
                <textarea id="description" name="description">${product.description}</textarea>
            </div>

            <div>
                <button type="submit" class="btn btn-save">Lưu</button>
                <a href="products?action=list" class="btn btn-cancel">Hủy</a>
            </div>
        </form>
    </div>
</body>
</html>

