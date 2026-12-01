<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<% boolean logging="login".equals(active); boolean staffForm="staffForm".equals(active); %>
<section class="auth <%=logging?"":"wide"%>"><h1><%=Html.e(pageTitle)%></h1>
<form method="post" action="<%=Html.e(Html.url(request,logging?"login":staffForm?"staffSave":"register"))%>" class="panel">
<%=Html.csrf(request)%><%=Html.hidden("course",Objects.toString(request.getParameter("course"),""))%>
<% if(!logging) { %><p class="required-help">Các trường có dấu * cần được điền đầy đủ.</p><% } %>
<div class="<%=logging?"stack":"fields"%>">
<div class="field <%=logging?"":"full"%>"><label for="username">Tên đăng nhập<%=logging?"":" *"%></label><input id="username" name="username" value="<%=Html.val(request,"username","")%>" required maxlength="40" <%=logging?"":"minlength=\"4\" pattern=\"[A-Za-z0-9._-]{4,40}\""%> autocomplete="username"><% if(!logging) { %><small>4–40 ký tự chữ, số, dấu chấm, gạch ngang hoặc gạch dưới.</small><% } %></div>
<div class="field"><label for="password">Mật khẩu<%=logging?"":" *"%></label><input id="password" type="password" name="password" required <%=logging?"":"minlength=\"8\" maxlength=\"72\""%> autocomplete="<%=logging?"current-password":"new-password"%>"><% if(!logging) { %><small>Từ 8 đến 72 ký tự.</small><% } %></div>
<% if(!logging) { %>
<div class="field"><label for="confirmPassword">Nhập lại mật khẩu *</label><input id="confirmPassword" name="confirmPassword" type="password" required minlength="8" maxlength="72" autocomplete="new-password"></div>
<div class="field"><label for="lastname">Họ và tên đệm *</label><input id="lastname" name="lastname" value="<%=Html.val(request,"lastname","")%>" required maxlength="80" autocomplete="family-name"></div>
<div class="field"><label for="firstname">Tên *</label><input id="firstname" name="firstname" value="<%=Html.val(request,"firstname","")%>" required maxlength="40" autocomplete="given-name"></div>
<div class="field"><label for="email">Email *</label><input id="email" name="email" type="email" value="<%=Html.val(request,"email","")%>" required maxlength="120" autocomplete="email"></div>
<div class="field"><label for="phone">Số điện thoại *</label><input id="phone" name="phone" type="tel" value="<%=Html.val(request,"phone","")%>" required maxlength="20" autocomplete="tel"></div>
<% } %></div><div class="actions"><button type="submit"><%=logging?"Đăng nhập":staffForm?"Tạo nhân viên":"Đăng ký"%></button><% if(staffForm) { %><a href="<%=Html.e(Html.url(request,"users"))%>">Quay lại</a><% } %></div></form>
<% if(logging) { %><p>Chưa có tài khoản? <a href="<%=Html.e(Html.url(request,"register","course",Objects.toString(request.getParameter("course"),"")))%>">Đăng ký tài khoản</a></p><% } else if(!staffForm) { %><p>Đã có tài khoản? <a href="<%=Html.e(Html.url(request,"login","course",Objects.toString(request.getParameter("course"),"")))%>">Đăng nhập</a></p><% } %>
</section><%@ include file="footer.jspf" %>
