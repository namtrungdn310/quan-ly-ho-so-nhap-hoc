<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<% Admission a=(Admission)request.getAttribute("admission"); boolean editing=a!=null; Course c=(Course)request.getAttribute("course");
String available=editing?a.getOriginalDays():c.getDays();
String chosen=request.getParameterValues("requestedDays")==null?(editing?a.getRequestedDays():available):String.join(",",request.getParameterValues("requestedDays"));
String audience=Objects.toString(request.getParameter("audience"),editing?a.getAudience():"Học sinh"); %>
<h1><%=Html.e(pageTitle)%></h1>
<section class="panel"><h2><%=Html.e(editing?a.getCourseName():c.getName())%></h2>
<p><strong><%=Html.money(editing?a.getOriginalFee():c.getFee())%> / khóa</strong> · <%=Html.days(available)%> · <%=Html.e(editing?a.getOriginalTime():c.getTime())%> · Khai giảng <%=Html.date(editing?a.getOriginalStartDate():c.getStartDate())%></p>
<p class="muted">Một hồ sơ cho một khóa học. Mong muốn thay đổi lịch hoặc học phí cần được trung tâm xét duyệt.</p>
<% if(editing) { List<History> h=(List<History>)request.getAttribute("history"); if(h!=null&&!h.isEmpty()) { %><div class="notice"><strong>Nội dung cần bổ sung</strong><div class="text"><%=Html.e(h.get(0).getNote())%></div></div><% } } %></section>
<form method="post" action="<%=Html.e(Html.url(request,editing?"resubmit":"submit"))%>" enctype="multipart/form-data" class="panel">
<%=Html.csrf(request)%><% if(editing) { %><%=Html.hidden("id",a.getId())%><%=Html.hidden("version",a.getVersion())%><% } else { %><%=Html.hidden("course",c.getId())%><%=Html.hidden("stamp",request.getAttribute("stamp"))%><% } %>
<h2>Thông tin người học</h2><p class="required-help">Các trường có dấu * là bắt buộc.</p><div class="fields">
<div class="field"><label for="lastname">Họ và tên đệm *</label><input id="lastname" name="lastname" value="<%=Html.val(request,"lastname",editing?a.getLastname():current.getLastname())%>" required maxlength="80" autocomplete="family-name"></div>
<div class="field"><label for="firstname">Tên *</label><input id="firstname" name="firstname" value="<%=Html.val(request,"firstname",editing?a.getFirstname():current.getFirstname())%>" required maxlength="40" autocomplete="given-name"></div>
<div class="field"><label for="birthday">Ngày sinh *</label><input id="birthday" name="birthday" type="date" value="<%=Html.val(request,"birthday",editing?a.getBirthday():"")%>" min="1900-01-01" max="<%=java.time.LocalDate.now().minusDays(1)%>" required autocomplete="bday"></div>
<div class="field"><label for="audience">Đối tượng *</label><select id="audience" name="audience"><% for(String type:List.of("Học sinh","Sinh viên","Người đi làm")) { %><option<%=Html.sel(type,audience)%>><%=type%></option><% } %></select></div>
<div class="field" data-school><label for="school">Trường đang học *</label><input id="school" name="school" value="<%=Html.val(request,"school",editing?a.getSchool():"")%>" required maxlength="150"></div>
<div class="field" data-school><label for="schoolClass">Lớp *</label><input id="schoolClass" name="schoolClass" value="<%=Html.val(request,"schoolClass",editing?a.getSchoolClass():"")%>" required maxlength="80"></div>
<div class="field"><label for="phone">Số điện thoại liên hệ *</label><input id="phone" name="phone" type="tel" value="<%=Html.val(request,"phone",editing?a.getPhone():current.getPhone())%>" required maxlength="20" autocomplete="tel"><small>Có thể dùng số của phụ huynh.</small></div>
<div class="field"><label for="email">Email liên hệ *</label><input id="email" name="email" type="email" value="<%=Html.val(request,"email",editing?a.getEmail():current.getEmail())%>" required maxlength="120" autocomplete="email"></div>
<fieldset class="full"><legend>Ngày mong muốn theo học *</legend><%=Html.dayChecks("requestedDays",available,chosen)%><small>Giữ đủ các ngày nếu học theo lịch của khóa.</small></fieldset>
<div class="field full"><label for="notes">Ghi chú / nguyện vọng</label><textarea id="notes" name="notes" maxlength="2000" rows="4"><%=Html.val(request,"notes",editing?a.getNotes():"")%></textarea><small>Ghi rõ mong muốn giảm học phí, học ít buổi hơn hoặc thông tin cần trung tâm hỗ trợ.</small></div>
<div class="field full"><label for="attachment">Tệp đính kèm (không bắt buộc)</label><input id="attachment" name="attachment" type="file" accept=".pdf,.jpg,.jpeg,.png"><small>PDF, JPG hoặc PNG; tối đa 5 MB.<%=editing&&a.getAttachmentKey()!=null?" Chọn tệp mới để thay thế tệp hiện có.":""%><%=request.getAttribute("error")!=null?" Vui lòng chọn lại tệp nếu cần gửi kèm.":""%></small>
<% if(editing&&a.getAttachmentKey()!=null) { %><a href="<%=Html.e(Html.url(request,"download","id",String.valueOf(a.getId())))%>"><%=Html.e(a.getAttachmentName())%></a><% } %></div>
</div><div class="actions"><button type="submit"><%=editing?"Gửi lại hồ sơ":"Gửi hồ sơ"%></button><a href="<%=Html.e(Html.url(request,editing?"detail":"courses",editing?"id":"course",String.valueOf(editing?a.getId():c.getId())))%>">Quay lại</a></div></form>
<%@ include file="footer.jspf" %>
