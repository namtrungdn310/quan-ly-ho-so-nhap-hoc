<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<% List<Admission> list=(List<Admission>)request.getAttribute("admissions"); List<Course> listCourses=(List<Course>)request.getAttribute("courses"); boolean queue="requests".equals(active); %>
<div class="title-row"><h1><%=Html.e(pageTitle)%></h1><% if(!current.isStaff()) { %><a class="button" href="<%=Html.e(Html.url(request,"courses"))%>">Đăng ký khóa học</a><% } %></div>
<form method="get" action="<%=request.getContextPath()%>/app" class="filters"><%=Html.hidden("action",active)%>
<div class="field wide"><label for="q">Mã hồ sơ, tên hoặc số điện thoại</label><input id="q" name="q" type="search" value="<%=Html.val(request,"q","")%>" maxlength="120"></div>
<div class="field"><label for="course">Khóa học</label><select id="course" name="course"><option value="">Tất cả khóa học</option><% for(Course c:listCourses) { %><option value="<%=c.getId()%>"<%=Html.sel(String.valueOf(c.getId()),request.getParameter("course"))%>><%=Html.e(c.getName())%></option><% } %></select></div>
<% if(!queue) { %><div class="field"><label for="status">Trạng thái</label><select id="status" name="status"><option value="">Tất cả trạng thái</option><% for(String state:List.of("PENDING","NEEDS_INFO","WAITING_ADMIN","WAITING_CONFIRMATION","APPROVED","CANCELLED")) { %><option value="<%=state%>"<%=Html.sel(state,request.getParameter("status"))%>><%=Html.status(state)%></option><% } %></select></div><% } %>
<button>Lọc hồ sơ</button><a href="<%=Html.e(Html.url(request,active))%>">Bỏ lọc</a></form>
<% if(queue) { %><p class="muted">Chấp thuận hoặc từ chối đề nghị tại chi tiết hồ sơ. Nhân viên xác nhận lại với người học trước khi duyệt nhập học.</p><% } %>
<div class="table-wrap"><table><thead><tr><th>Mã</th><th>Người đăng ký</th><th>Khóa học</th><th>Ngày gửi</th><th>Trạng thái</th><th>Chi tiết</th></tr></thead><tbody>
<% if(list.isEmpty()) { %><tr><td colspan="6" class="empty">Chưa có hồ sơ phù hợp.</td></tr><% } %>
<% for(Admission a:list) { %><tr><td>#<%=a.getId()%></td><td><%=Html.e(a.getFullname())%><span class="cell-sub"><%=Html.e(a.getPhone())%></span></td><td><%=Html.e(a.getCourseName())%></td><td class="nowrap"><%=Html.date(a.getCreatedAt())%></td><td><span class="status"><%=Html.status(a.getStatus())%></span></td><td><a href="<%=Html.e(Html.url(request,"detail","id",String.valueOf(a.getId())))%>">Xem hồ sơ</a></td></tr><% } %>
</tbody></table></div><p class="muted"><%=list.size()%> hồ sơ.</p><%@ include file="footer.jspf" %>
