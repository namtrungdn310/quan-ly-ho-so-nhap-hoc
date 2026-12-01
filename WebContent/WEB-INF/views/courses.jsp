<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<% boolean managing="coursesAdmin".equals(active); List<Course> list=(List<Course>)request.getAttribute("courses"); %>
<div class="title-row"><h1><%=Html.e(pageTitle)%></h1><% if(managing) { %><a class="button" href="<%=Html.e(Html.url(request,"courseForm"))%>">Thêm khóa học</a><% } %></div>
<form method="get" action="<%=request.getContextPath()%>/app" class="filters"><%=Html.hidden("action",active)%>
<div class="field"><label for="program">Chương trình</label><select id="program" name="program"><option value="">Tất cả chương trình</option><% for(String p:(String[])request.getAttribute("programOptions")) { %><option<%=Html.sel(p,request.getParameter("program"))%>><%=Html.e(p)%></option><% } %></select></div>
<div class="field wide"><label for="q">Tên khóa học</label><input id="q" name="q" value="<%=Html.val(request,"q","")%>" maxlength="120" type="search"></div>
<button>Tìm khóa học</button><a href="<%=Html.e(Html.url(request,active))%>">Bỏ lọc</a></form>
<p class="muted">Học phí tính cho toàn khóa. Xem lịch trước khi đăng ký; ghi mong muốn học khác lịch hoặc giảm học phí trong hồ sơ.</p>
<div class="table-wrap"><table><thead><tr><th>Khóa học</th><th>Khai giảng</th><th>Lịch học</th><th>Học phí</th><th><%=managing?"Trạng thái":"Đăng ký"%></th></tr></thead><tbody>
<% if(list.isEmpty()) { %><tr><td colspan="5" class="empty">Không tìm thấy khóa học phù hợp.</td></tr><% } %>
<% for(Course c:list) { %><tr><td><strong><%=Html.e(c.getName())%></strong><span class="cell-sub"><%=Html.e(c.getProgram())%> · <%=Html.e(c.getAudience())%></span><% if(c.getDescription()!=null&&!c.getDescription().isBlank()) { %><details><summary>Thông tin khóa học</summary><div class="text"><%=Html.e(c.getDescription())%></div></details><% } %></td>
<td class="nowrap"><%=Html.date(c.getStartDate())%></td><td><%=Html.days(c.getDays())%><span class="cell-sub"><%=Html.e(c.getTime())%></span></td><td class="nowrap"><%=Html.money(c.getFee())%></td>
<td><% if(managing) { %><span class="cell-sub"><%=c.getOpen()?"Đang tuyển sinh":"Đã đóng"%></span><a href="<%=Html.e(Html.url(request,"courseForm","id",String.valueOf(c.getId())))%>">Sửa</a>
<% } else if(current==null||!current.isStaff()) { %><a href="<%=Html.e(Html.url(request,current==null?"login":"apply","course",String.valueOf(c.getId())))%>">Đăng ký học</a><% } else { %>Đang tuyển sinh<% } %></td></tr><% } %>
</tbody></table></div><p class="muted"><%=list.size()%> khóa học.</p>
<%@ include file="footer.jspf" %>
