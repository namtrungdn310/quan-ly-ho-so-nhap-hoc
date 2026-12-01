package controller;

import javax.servlet.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import model.bean.*;
import model.bo.*;
import static model.bo.Validation.*;

@WebServlet("/app")
@MultipartConfig(fileSizeThreshold=1048576,maxFileSize=5242880,maxRequestSize=6291456)
public class AppServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private final UserBO users=new UserBO();
    private final CourseBO courses=new CourseBO();
    private final AdmissionBO admissions=new AdmissionBO();

    @Override protected void service(HttpServletRequest r,HttpServletResponse s) throws ServletException,IOException {
        r.setCharacterEncoding("UTF-8"); s.setContentType("text/html;charset=UTF-8");
        s.setHeader("Cache-Control","no-store"); s.setHeader("X-Content-Type-Options","nosniff"); s.setHeader("X-Frame-Options","DENY");
        s.setHeader("Content-Security-Policy","default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self'; form-action 'self'; frame-ancestors 'none'; base-uri 'self'");
        try {
            HttpSession session=r.getSession(); if(session.getAttribute("csrf")==null) session.setAttribute("csrf",UUID.randomUUID().toString());
            User u=null;
            if(session.getAttribute("userId") instanceof Integer) {
                u=users.current((Integer)session.getAttribute("userId"));
                if(u==null) { session.removeAttribute("userId"); session.setAttribute("flash","Tài khoản đã bị khóa. Vui lòng liên hệ trung tâm."); }
            }
            r.setAttribute("currentUser",u);
            r.setAttribute("programOptions",CourseBO.PROGRAMS);
            r.setAttribute("audienceOptions",CourseBO.AUDIENCES);
            String action=p(r,"action"); if(action.isEmpty()) action=u==null?"courses":u.isStaff()?"manage":"mine";
            r.setAttribute("action",action);
            boolean publicPage=Set.of("courses","login","register").contains(action);
            if(!publicPage&&u==null) { redirect(r,s,"login"); return; }
            if("POST".equals(r.getMethod())) {
                require(Objects.equals(session.getAttribute("csrf"),r.getParameter("csrf")),"Phiên thao tác đã hết hạn. Tải lại trang và thử lại.");
                post(r,s,action,u);
            } else if("GET".equals(r.getMethod())) {
                Object flash=session.getAttribute("flash"); session.removeAttribute("flash"); r.setAttribute("message",flash);
                get(r,s,action,u);
            } else s.sendError(405);
        } catch(IllegalArgumentException|IllegalStateException e) {
            s.setStatus(400); String msg=e instanceof IllegalStateException?"Tệp quá lớn. Chọn tệp tối đa 5 MB rồi thử lại.":e.getMessage();
            r.setAttribute("error",msg);
            if(!recoverForm(r,s)) { r.setAttribute("title","Kiểm tra thông tin"); view(r,s,"error"); }
        } catch(Exception e) {
            getServletContext().log("Không xử lý được yêu cầu",e); s.setStatus(500);
            r.setAttribute("error","Không xử lý được yêu cầu. Kiểm tra MySQL đang chạy và cấu hình kết nối, hoặc thử lại sau."); r.setAttribute("title","Chưa thể xử lý"); view(r,s,"error");
        }
    }
    private String p(HttpServletRequest r,String name) { String v=r.getParameter(name); return v==null?"":v.trim(); }
    private int num(HttpServletRequest r,String name) { try { return Integer.parseInt(p(r,name)); } catch(Exception e) { throw new IllegalArgumentException("Mã dữ liệu không hợp lệ."); } }
    private int optionalNum(HttpServletRequest r,String name) { return p(r,name).isEmpty()?0:num(r,name); }
    private String days(HttpServletRequest r,String name) { String[] a=r.getParameterValues(name); return a==null?"":String.join(",",a); }
    private void admin(User u) { require(u!=null&&u.isAdmin(),"Chỉ quản trị viên có quyền thực hiện."); }
    private void staff(User u) { require(u!=null&&u.isStaff(),"Chỉ nhân viên hoặc quản trị viên có quyền thực hiện."); }
    private void view(HttpServletRequest r,HttpServletResponse s,String file) throws ServletException,IOException { r.getRequestDispatcher("/WEB-INF/views/"+file+".jsp").forward(r,s); }
    private void redirect(HttpServletRequest r,HttpServletResponse s,String action,String... pairs) throws IOException { s.sendRedirect(view.Html.url(r,action,pairs)); }
    private void flash(HttpServletRequest r,String value) { r.getSession().setAttribute("flash",value); }
    private static String stamp(Course c) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((c.getId()+"|"+c.getName()+"|"+c.getFee().toPlainString()+"|"+c.getDays()+"|"+c.getTime()+"|"+c.getStartDate()).getBytes(StandardCharsets.UTF_8))); }
        catch(Exception e) { throw new RuntimeException(e); }
    }
    private boolean recoverForm(HttpServletRequest r,HttpServletResponse s) {
        try {
            if(!"POST".equals(r.getMethod())) return false;
            User u=(User)r.getAttribute("currentUser"); if(u==null) return false;
            String action=p(r,"action");
            if("submit".equals(action)&&!u.isStaff()) {
                Course c=courses.find(num(r,"course"));
                r.setAttribute("course",c); r.setAttribute("stamp",stamp(c)); r.setAttribute("action","apply");
                r.setAttribute("title","Đăng ký nhập học"); view(r,s,"application-form"); return true;
            }
            if("resubmit".equals(action)&&!u.isStaff()) {
                Admission a=admissions.find(num(r,"id"),u);
                if(!"NEEDS_INFO".equals(a.getStatus())) return false;
                r.setAttribute("admission",a); r.setAttribute("history",admissions.history(a.getId(),u)); r.setAttribute("action","edit");
                r.setAttribute("title","Bổ sung hồ sơ"); view(r,s,"application-form"); return true;
            }
            if("courseSave".equals(action)&&u.isAdmin()) {
                int id=optionalNum(r,"id"); Course c=id==0?new Course():courses.find(id);
                r.setAttribute("course",c); r.setAttribute("action","courseForm"); r.setAttribute("title",id==0?"Thêm khóa học":"Sửa khóa học");
                view(r,s,"course-form"); return true;
            }
        } catch(Exception ignored) { }
        return false;
    }
    private void get(HttpServletRequest r,HttpServletResponse s,String action,User u) throws Exception {
        switch(action) {
        case "login": case "register":
            if(u!=null) { redirect(r,s,u.isStaff()?"manage":"mine"); return; }
            r.setAttribute("title",action.equals("login")?"Đăng nhập":"Đăng ký tài khoản"); view(r,s,"auth"); break;
        case "courses": case "coursesAdmin":
            if(action.equals("coursesAdmin")) admin(u);
            r.setAttribute("courses",courses.list(action.equals("coursesAdmin"),p(r,"program"),p(r,"q")));
            r.setAttribute("title",action.equals("coursesAdmin")?"Quản lý khóa học":"Khóa học đang tuyển sinh"); view(r,s,"courses"); break;
        case "mine": case "manage": case "requests":
            if(!action.equals("mine")) staff(u);
            if(action.equals("requests")) admin(u);
            String status=action.equals("requests")?"WAITING_ADMIN":p(r,"status");
            r.setAttribute("admissions",admissions.list(u,status,p(r,"q"),optionalNum(r,"course")));
            r.setAttribute("courses",courses.list(true,"",""));
            r.setAttribute("title",action.equals("mine")?"Hồ sơ của tôi":action.equals("requests")?"Đề nghị chờ xét duyệt":"Quản lý hồ sơ"); view(r,s,"admissions"); break;
        case "apply":
            require(!u.isStaff(),"Dùng tài khoản người đăng ký để gửi hồ sơ.");
            Course c=courses.find(num(r,"course")); require(c.getOpen(),"Khóa học đã đóng đăng ký.");
            r.setAttribute("course",c); r.setAttribute("stamp",stamp(c)); r.setAttribute("title","Đăng ký nhập học"); view(r,s,"application-form"); break;
        case "edit": case "detail":
            Admission a=admissions.find(num(r,"id"),u);
            r.setAttribute("admission",a); r.setAttribute("history",admissions.history(a.getId(),u));
            if(action.equals("edit")) require(a.getUserId()==u.getId()&&!u.isStaff()&&"NEEDS_INFO".equals(a.getStatus()),"Hồ sơ chưa có yêu cầu bổ sung.");
            r.setAttribute("title",action.equals("edit")?"Bổ sung hồ sơ":"Hồ sơ #"+a.getId()); view(r,s,action.equals("edit")?"application-form":"detail"); break;
        case "download":
            Admission d=admissions.find(num(r,"id"),u); Path path=Attachments.path(d.getAttachmentKey());
            if(!Files.isRegularFile(path)) { s.sendError(404,"Không tìm thấy tệp."); return; }
            s.setContentType(d.getAttachmentType()); s.setHeader("Content-Disposition","attachment; filename=\"attachment\"; filename*=UTF-8''"+java.net.URLEncoder.encode(d.getAttachmentName(),StandardCharsets.UTF_8).replace("+","%20"));
            s.setContentLengthLong(Files.size(path)); Files.copy(path,s.getOutputStream()); break;
        case "courseForm":
            admin(u); r.setAttribute("course",p(r,"id").isEmpty()?new Course():courses.find(num(r,"id"))); r.setAttribute("title",p(r,"id").isEmpty()?"Thêm khóa học":"Sửa khóa học"); view(r,s,"course-form"); break;
        case "users":
            admin(u); r.setAttribute("users",users.list(u)); r.setAttribute("title","Quản lý tài khoản"); view(r,s,"users"); break;
        case "staffForm":
            admin(u); r.setAttribute("title","Tạo tài khoản nhân viên"); view(r,s,"auth"); break;
        default: s.sendError(404);
        }
    }
    private User userInput(HttpServletRequest r) {
        User u=new User(); u.setUsername(p(r,"username")); u.setPassword(r.getParameter("password")); u.setLastname(p(r,"lastname")); u.setFirstname(p(r,"firstname")); u.setEmail(p(r,"email")); u.setPhone(p(r,"phone")); return u;
    }
    private Admission admissionInput(HttpServletRequest r) {
        Admission a=new Admission(); a.setLastname(p(r,"lastname")); a.setFirstname(p(r,"firstname")); a.setBirthday(p(r,"birthday")); a.setAudience(p(r,"audience"));
        a.setSchool(p(r,"school")); a.setSchoolClass(p(r,"schoolClass")); a.setEmail(p(r,"email")); a.setPhone(p(r,"phone")); a.setNotes(p(r,"notes")); a.setRequestedDays(days(r,"requestedDays")); return a;
    }
    private void post(HttpServletRequest r,HttpServletResponse s,String action,User u) throws Exception {
        switch(action) {
        case "login":
            try {
                User logged=users.login(p(r,"username"),r.getParameter("password")); r.changeSessionId();
                r.getSession().setAttribute("userId",logged.getId()); r.getSession().setAttribute("csrf",UUID.randomUUID().toString());
                String returnCourse=p(r,"course");
                if(!logged.isStaff()&&returnCourse.matches("[1-9][0-9]{0,8}")) redirect(r,s,"apply","course",returnCourse);
                else redirect(r,s,logged.isStaff()?"manage":"mine");
            } catch(IllegalArgumentException e) { r.setAttribute("error",e.getMessage()); r.setAttribute("title","Đăng nhập"); view(r,s,"auth"); } break;
        case "register": case "staffSave":
            if(action.equals("staffSave")) admin(u);
            User newUser=userInput(r); newUser.setRole(action.equals("staffSave")?"STAFF":"APPLICANT");
            try { users.register(newUser,r.getParameter("confirmPassword"),action.equals("staffSave")?u:null); }
            catch(IllegalArgumentException e) { r.setAttribute("error",e.getMessage()); r.setAttribute("action",action.equals("staffSave")?"staffForm":"register"); r.setAttribute("title",action.equals("staffSave")?"Tạo tài khoản nhân viên":"Đăng ký tài khoản"); view(r,s,"auth"); return; }
            flash(r,action.equals("staffSave")?"Đã tạo tài khoản nhân viên.":"Đăng ký thành công. Bạn có thể đăng nhập.");
            if(action.equals("staffSave")) redirect(r,s,"users"); else redirect(r,s,"login","course",p(r,"course")); break;
        case "logout": r.getSession().invalidate(); redirect(r,s,"login"); break;
        case "submit": case "resubmit":
            Admission input=admissionInput(r); boolean editing=action.equals("resubmit"); Admission old=editing?admissions.find(num(r,"id"),u):null;
            Course selected=null;
            if(!editing) { input.setCourseId(num(r,"course")); selected=courses.find(input.getCourseId()); require(stamp(selected).equals(p(r,"stamp")),"Khóa học vừa thay đổi học phí hoặc lịch. Mở lại trang đăng ký trước khi gửi."); }
            else require(old.getUserId()==u.getId()&&!u.isStaff()&&"NEEDS_INFO".equals(old.getStatus()),"Không thể bổ sung hồ sơ này.");
            try {
                Part part=r.getContentType()!=null&&r.getContentType().toLowerCase(Locale.ROOT).startsWith("multipart/")?r.getPart("attachment"):null;
                Attachments.save(part,input);
                if(editing) { admissions.resubmit(old.getId(),num(r,"version"),u,input); if(input.getAttachmentKey()!=null&&!Objects.equals(input.getAttachmentKey(),old.getAttachmentKey())) Attachments.delete(old.getAttachmentKey()); input.setId(old.getId()); }
                else input.setId(admissions.submit(input,u,selected));
            } catch(Exception e) { if(old==null||!Objects.equals(input.getAttachmentKey(),old.getAttachmentKey())) Attachments.delete(input.getAttachmentKey()); throw e; }
            flash(r,editing?"Đã gửi thông tin bổ sung.":"Đã gửi hồ sơ đăng ký."); redirect(r,s,"detail","id",String.valueOf(input.getId())); break;
        case "needsinfo": case "escalate": case "ready": case "confirm": case "cancel":
            staff(u); admissions.staffAction(num(r,"id"),num(r,"version"),u,action,p(r,"note"),days(r,"proposalDays"));
            flash(r,"Đã cập nhật hồ sơ."); redirect(r,s,"detail","id",p(r,"id")); break;
        case "cancelOwn":
            admissions.cancelOwn(num(r,"id"),num(r,"version"),u,p(r,"note")); flash(r,"Đã hủy hồ sơ."); redirect(r,s,"detail","id",p(r,"id")); break;
        case "decision":
            admin(u); require(Set.of("approve","reject").contains(p(r,"decision")),"Chọn kết quả xét duyệt.");
            admissions.decide(num(r,"id"),num(r,"version"),u,"approve".equals(p(r,"decision")),p(r,"note"),days(r,"approvedDays"),p(r,"fee"));
            flash(r,"Đã xét duyệt đề nghị. Nhân viên cần xác nhận lại với người học."); redirect(r,s,"detail","id",p(r,"id")); break;
        case "courseSave":
            admin(u); Course course=new Course(); course.setId(optionalNum(r,"id")); course.setName(p(r,"name")); course.setProgram(p(r,"program")); course.setAudience(p(r,"audience"));
            course.setDays(days(r,"courseDays")); course.setTime(p(r,"time")); course.setStartDate(p(r,"startDate")); course.setDescription(p(r,"description")); course.setFee(Validation.fee(p(r,"fee"))); course.setOpen("1".equals(p(r,"open")));
            courses.save(course,u); flash(r,"Đã lưu khóa học. Các hồ sơ cũ vẫn giữ lịch và học phí lúc đăng ký."); redirect(r,s,"coursesAdmin"); break;
        case "userActive":
            admin(u); users.setActive(u,num(r,"id"),"1".equals(p(r,"active"))); flash(r,"Đã cập nhật trạng thái tài khoản."); redirect(r,s,"users"); break;
        default: s.sendError(405);
        }
    }
}
