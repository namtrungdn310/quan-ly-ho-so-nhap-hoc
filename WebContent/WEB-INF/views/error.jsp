<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<h1><%=Html.e(pageTitle)%></h1><p>Thông tin chưa được lưu. Bạn có thể quay lại để kiểm tra và gửi lại.</p><div class="actions"><a class="button" href="<%=Html.e(Html.url(request,current==null?"login":current.isStaff()?"manage":"mine"))%>">Về danh sách</a>
<% String itemId=request.getParameter("id"); if(current!=null&&itemId!=null&&itemId.matches("[0-9]+")&&!Set.of("userActive","courseSave").contains(active)) { %><a href="<%=Html.e(Html.url(request,"detail","id",itemId))%>">Tải lại hồ sơ</a><% } %></div>
<%@ include file="footer.jspf" %>
