<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<% Admission a=(Admission)request.getAttribute("admission"); Proposal proposal=a.getProposal(); List<History> history=(List<History>)request.getAttribute("history");
String id=String.valueOf(a.getId()); String stateFields=Html.csrf(request)+Html.hidden("id",a.getId())+Html.hidden("version",a.getVersion()); %>
<div class="title-row"><h1>Hồ sơ #<%=a.getId()%></h1><span class="status"><%=Html.status(a.getStatus())%></span></div>
<p><a href="<%=Html.e(Html.url(request,current.isStaff()?"manage":"mine"))%>">Quay lại danh sách</a><span class="muted"> · Gửi lúc <%=Html.date(a.getCreatedAt())%></span></p>
<% if("NEEDS_INFO".equals(a.getStatus())) { %><div class="notice"><strong>Hồ sơ cần bổ sung</strong><p class="text"><%=history.isEmpty()?"":Html.e(history.get(0).getNote())%></p>
<% if(!current.isStaff()) { %><a class="button" href="<%=Html.e(Html.url(request,"edit","id",id))%>">Bổ sung thông tin</a><% } %></div><% } %>
<% if("WAITING_CONFIRMATION".equals(a.getStatus())) { %><div class="notice">Đang chờ nhân viên xác nhận lại với người học về lịch học và học phí áp dụng. Hồ sơ chưa được duyệt nhập học.</div><% } %>
<div class="split"><section class="panel"><h2 class="panel-title">Thông tin người học</h2><dl class="facts">
<div><dt>Họ và tên</dt><dd><%=Html.e(a.getFullname())%></dd></div><div><dt>Ngày sinh</dt><dd><%=Html.date(a.getBirthday())%></dd></div>
<div><dt>Đối tượng</dt><dd><%=Html.e(a.getAudience())%></dd></div><div><dt>Trường / lớp</dt><dd><%=a.getSchool().isEmpty()?"—":Html.e(a.getSchool())+" / "+Html.e(a.getSchoolClass())%></dd></div>
<div><dt>Số điện thoại</dt><dd><%=Html.e(a.getPhone())%></dd></div><div><dt>Email</dt><dd><%=Html.e(a.getEmail())%></dd></div>
<div class="full"><dt>Ghi chú / nguyện vọng</dt><dd class="text"><%=a.getNotes().isEmpty()?"Không có":Html.e(a.getNotes())%></dd></div>
<div class="full"><dt>Tệp đính kèm</dt><dd><% if(a.getAttachmentKey()==null) { %>Không có<% } else { %><a href="<%=Html.e(Html.url(request,"download","id",id))%>"><%=Html.e(a.getAttachmentName())%></a><% } %></dd></div>
</dl></section><section class="panel"><h2 class="panel-title">Khóa học đăng ký</h2><dl class="facts">
<div class="full"><dt>Khóa học</dt><dd><strong><%=Html.e(a.getCourseName())%></strong></dd></div><div><dt>Học phí gốc</dt><dd><%=Html.money(a.getOriginalFee())%></dd></div>
<div><dt>Giờ học</dt><dd><%=Html.e(a.getOriginalTime())%></dd></div><div><dt>Khai giảng</dt><dd><%=Html.date(a.getOriginalStartDate())%></dd></div><div class="full"><dt>Lịch gốc</dt><dd><%=Html.days(a.getOriginalDays())%></dd></div>
<div class="full"><dt>Ngày người học mong muốn</dt><dd><%=Html.days(a.getRequestedDays())%></dd></div>
<div><dt>Học phí áp dụng</dt><dd><strong><%=Html.money(a.getAppliedFee())%></strong></dd></div><div><dt>Ngày học áp dụng</dt><dd><strong><%=Html.days(a.getAppliedDays())%></strong></dd></div>
</dl></section></div>
<% if(proposal!=null) { %><section class="panel"><h2 class="panel-title">Đề nghị đặc biệt gần nhất · <%=Html.proposalStatus(proposal.getStatus())%></h2>
<dl class="facts"><div><dt>Người chuyển</dt><dd><%=Html.e(proposal.getStaffName())%> · <%=Html.date(proposal.getCreatedAt())%></dd></div><div><dt>Ngày đề nghị</dt><dd><%=Html.days(proposal.getRequestedDays())%></dd></div>
<div class="full"><dt>Nội dung đề nghị</dt><dd class="text"><%=Html.e(proposal.getReason())%></dd></div>
<% if(!"PENDING".equals(proposal.getStatus())) { %><div><dt>Người xét duyệt</dt><dd><%=Html.e(proposal.getAdminName())%> · <%=Html.date(proposal.getDecidedAt())%></dd></div>
<div><dt>Kết quả</dt><dd><%=Html.proposalStatus(proposal.getStatus())%></dd></div><div class="full"><dt>Ý kiến quản trị viên</dt><dd class="text"><%=Html.e(proposal.getDecisionNote())%></dd></div><% } %></dl>
<% if("REJECTED".equals(proposal.getStatus())) { %><p class="muted">Đề nghị bị từ chối. Áp dụng học phí và lịch gốc; nhân viên xác nhận lại trước khi duyệt hoặc hủy hồ sơ.</p><% } else if("PENDING".equals(proposal.getStatus())) { %><p class="muted">Học phí và ngày học hiển thị phía trên chưa phải kết quả xét duyệt đề nghị.</p><% } %>
</section><% } %>
<% if(current.isAdmin()&&"WAITING_ADMIN".equals(a.getStatus())) { %>
<section class="panel"><h2 class="panel-title">Xét duyệt đề nghị</h2><form method="post" action="<%=Html.e(Html.url(request,"decision"))%>"><%=stateFields%><div class="stack">
<fieldset><legend>Kết quả xét duyệt</legend><div class="radio-options"><label><input type="radio" name="decision" value="approve" checked> Chấp thuận đề nghị</label><label><input type="radio" name="decision" value="reject"> Từ chối đề nghị</label></div></fieldset>
<div class="fields" data-approval><div class="field"><label for="fee">Học phí được duyệt (đồng) *</label><input id="fee" name="fee" type="number" min="0" max="<%=a.getOriginalFee().toPlainString()%>" step="1" value="<%=a.getOriginalFee().toPlainString()%>" required></div>
<fieldset><legend>Ngày học được duyệt *</legend><%=Html.dayChecks("approvedDays",a.getOriginalDays(),proposal.getRequestedDays())%></fieldset></div>
<div class="field"><label for="decisionNote">Ý kiến / lý do xét duyệt *</label><textarea id="decisionNote" name="note" required maxlength="2000"></textarea></div></div>
<div class="actions"><button>Lưu kết quả xét duyệt</button></div></form></section><% } %>
<% if(current.isStaff()&&!a.isFinal()) { %>
<% if("PENDING".equals(a.getStatus())) { %>
<section class="panel"><h2 class="panel-title">Kiểm tra hồ sơ</h2><p>Kiểm tra thông tin và nguyện vọng trước khi xác nhận. Mong muốn thay đổi lịch hoặc học phí phải chuyển cho quản trị viên.</p>
<% if(a.getRequestedDays().equals(a.getOriginalDays())) { %>
<form method="post" action="<%=Html.e(Html.url(request,"ready"))%>"><%=stateFields%><button>Đủ thông tin, chuyển chờ xác nhận</button></form></section>
<% } else { %><p><strong>Người học muốn học khác lịch gốc.</strong> Hãy chuyển đề nghị bên dưới để xét duyệt lịch và học phí phù hợp.</p></section><% } %>
<details><summary>Yêu cầu người đăng ký bổ sung</summary><form method="post" action="<%=Html.e(Html.url(request,"needsinfo"))%>"><%=stateFields%><div class="field"><label for="infoNote">Thông tin cần bổ sung *</label><textarea id="infoNote" name="note" required maxlength="2000"></textarea></div><div class="actions"><button>Gửi yêu cầu bổ sung</button></div></form></details><% } %>
<% if(Set.of("PENDING","WAITING_CONFIRMATION").contains(a.getStatus())) { %>
<details <%=!a.getRequestedDays().equals(a.getOriginalDays())&&"PENDING".equals(a.getStatus())?"open":""%>><summary><%=proposal==null?"Chuyển đề nghị về học phí / lịch học":"Chuyển đề nghị xét lại theo nguyện vọng mới"%></summary><form method="post" action="<%=Html.e(Html.url(request,"escalate"))%>"><%=stateFields%><div class="stack">
<div class="field"><label for="proposalNote">Nguyện vọng và lý do đề nghị *</label><textarea id="proposalNote" name="note" required maxlength="2000"></textarea></div>
<fieldset><legend>Ngày học đề nghị *</legend><%=Html.dayChecks("proposalDays",a.getOriginalDays(),a.getRequestedDays())%></fieldset></div><div class="actions"><button>Chuyển quản trị viên</button></div></form></details><% } %>
<% if("WAITING_CONFIRMATION".equals(a.getStatus())) { %><section class="panel"><h2 class="panel-title">Xác nhận với người học</h2><p>Liên hệ qua số điện thoại hoặc email trong hồ sơ. Ghi nhận sự đồng ý với <strong><%=Html.money(a.getAppliedFee())%></strong>, lịch <strong><%=Html.days(a.getAppliedDays())%></strong>.</p>
<form method="post" action="<%=Html.e(Html.url(request,"confirm"))%>"><%=stateFields%><div class="field"><label for="confirmNote">Ghi nhận xác nhận đồng ý *</label><textarea id="confirmNote" name="note" required maxlength="2000"></textarea></div><div class="actions"><button>Xác nhận đồng ý và duyệt hồ sơ</button></div></form></section><% } %>
<% if(!"WAITING_ADMIN".equals(a.getStatus())) { %><details><summary>Hủy hồ sơ</summary><p>Hủy khi người học không tiếp tục đăng ký hoặc không đồng ý với lịch và học phí.</p><form method="post" action="<%=Html.e(Html.url(request,"cancel"))%>" data-confirm="Hủy hồ sơ này? Lịch sử vẫn được lưu."><%=stateFields%><div class="field"><label for="cancelNote">Lý do hủy *</label><textarea id="cancelNote" name="note" required maxlength="2000"></textarea></div><div class="actions"><button>Hủy hồ sơ</button></div></form></details><% } %>
<% } else if(!current.isStaff()&&Set.of("PENDING","NEEDS_INFO").contains(a.getStatus())) { %>
<details><summary>Hủy đăng ký hồ sơ này</summary><form method="post" action="<%=Html.e(Html.url(request,"cancelOwn"))%>" data-confirm="Bạn muốn hủy hồ sơ đăng ký này?"><%=stateFields%><div class="field"><label for="cancelOwnNote">Lý do hủy *</label><textarea id="cancelOwnNote" name="note" required maxlength="2000"></textarea></div><div class="actions"><button>Hủy đăng ký</button></div></form></details><% } %>
<section class="panel"><h2 class="panel-title">Lịch sử xử lý</h2><ul class="history"><% for(History h:history) { %><li><strong><%=Html.e(h.getAction())%></strong><small><%=Html.date(h.getCreatedAt())%> · <%=Html.e(h.getActor())%></small><p class="text"><%=Html.e(h.getNote())%></p></li><% } %></ul></section>
<%@ include file="footer.jspf" %>
