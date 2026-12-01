<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<% Course c=(Course)request.getAttribute("course"); %>
<h1><%=Html.e(pageTitle)%></h1><form method="post" action="<%=Html.e(Html.url(request,"courseSave"))%>" class="panel"><%=Html.csrf(request)%><%=Html.hidden("id",c.getId())%><div class="fields">
<div class="field full"><label for="name">Tên khóa học *</label><input id="name" name="name" value="<%=Html.val(request,"name",c.getName())%>" required maxlength="150"></div>
<div class="field"><label for="program">Chương trình *</label><select id="program" name="program"><% for(String p:(String[])request.getAttribute("programOptions")) { %><option<%=Html.sel(p,Objects.toString(request.getParameter("program"),c.getProgram()))%>><%=Html.e(p)%></option><% } %></select></div>
<div class="field"><label for="courseAudience">Đối tượng *</label><select id="courseAudience" name="audience"><% for(String t:(String[])request.getAttribute("audienceOptions")) { %><option<%=Html.sel(t,Objects.toString(request.getParameter("audience"),c.getAudience()))%>><%=Html.e(t)%></option><% } %></select></div>
<div class="field"><label for="fee">Học phí toàn khóa (đồng) *</label><input id="fee" name="fee" type="number" min="0" max="999999999" step="1" value="<%=Html.val(request,"fee",c.getFee())%>" required></div>
<div class="field"><label for="startDate">Ngày khai giảng *</label><input id="startDate" name="startDate" type="date" value="<%=Html.val(request,"startDate",c.getStartDate())%>" required></div>
<fieldset class="full"><legend>Ngày học *</legend><%=Html.dayChecks("courseDays","2,3,4,5,6,7,8",request.getParameterValues("courseDays")!=null?String.join(",",request.getParameterValues("courseDays")):c.getDays()==null?"2,4,6":c.getDays())%></fieldset>
<div class="field"><label for="time">Giờ học *</label><input id="time" name="time" value="<%=Html.val(request,"time",c.getTime()==null?"18:00 - 19:30":c.getTime())%>" required placeholder="18:00 - 19:30" pattern="[0-2][0-9]:[0-5][0-9] - [0-2][0-9]:[0-5][0-9]"></div>
<div class="field"><label for="open">Tuyển sinh *</label><select id="open" name="open"><option value="1"<%=Html.sel("1",Objects.toString(request.getParameter("open"),c.getId()==0||c.getOpen()?"1":"0"))%>>Đang tuyển sinh</option><option value="0"<%=Html.sel("0",Objects.toString(request.getParameter("open"),c.getId()!=0&&!c.getOpen()?"0":"1"))%>>Đã đóng</option></select></div>
<div class="field full"><label for="description">Mô tả</label><textarea id="description" name="description" maxlength="2000"><%=Html.val(request,"description",c.getDescription())%></textarea></div>
</div><div class="actions"><button>Lưu khóa học</button><a href="<%=Html.e(Html.url(request,"coursesAdmin"))%>">Quay lại</a></div></form>
<p class="muted">Chỉnh sửa khóa học không thay đổi học phí và lịch đã lưu trong các hồ sơ trước đó.</p><%@ include file="footer.jspf" %>
