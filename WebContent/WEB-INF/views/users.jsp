<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<div class="title-row"><h1>Quản lý tài khoản</h1><a class="button" href="<%=Html.e(Html.url(request,"staffForm"))%>">Tạo nhân viên</a></div>
<div class="table-wrap"><table><thead><tr><th>Tên đăng nhập</th><th>Họ và tên</th><th>Liên hệ</th><th>Vai trò</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>
<% for(User u:(List<User>)request.getAttribute("users")) { %><tr><td><%=Html.e(u.getUsername())%></td><td><%=Html.e(u.getFullname())%></td><td><%=Html.e(u.getPhone())%><span class="cell-sub"><%=Html.e(u.getEmail())%></span></td><td><%=u.getRoleName()%></td><td><%=u.getActive()?"Đang hoạt động":"Đã khóa"%></td>
<td><% if(u.getId()==current.getId()) { %>Đang đăng nhập<% } else { %><form method="post" action="<%=Html.e(Html.url(request,"userActive"))%>" data-confirm="<%=u.getActive()?"Khóa tài khoản này?":"Mở khóa tài khoản này?"%>"><%=Html.csrf(request)%><%=Html.hidden("id",u.getId())%><%=Html.hidden("active",u.getActive()?"0":"1")%><button class="secondary"><%=u.getActive()?"Khóa":"Mở khóa"%></button></form><% } %></td></tr><% } %>
</tbody></table></div><p class="muted">Tài khoản tự đăng ký có vai trò Người đăng ký. Tài khoản đã khóa không thể đăng nhập hoặc tiếp tục sử dụng phiên cũ.</p>
<%@ include file="footer.jspf" %>
