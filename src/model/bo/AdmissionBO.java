package model.bo;

import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.*;
import model.bean.*;
import model.dao.AdmissionDAO;
import static model.bo.Validation.*;

public class AdmissionBO {
    private final AdmissionDAO dao=new AdmissionDAO();
    public Admission find(int id,User u) throws SQLException {
        Admission a=dao.find(id); require(a!=null,"Không tìm thấy hồ sơ.");
        require(u.isStaff()||u.getId()==a.getUserId(),"Bạn không có quyền xem hồ sơ này."); return a;
    }
    public List<Admission> list(User u,String status,String keyword,int courseId) throws SQLException {
        return dao.list(u.isStaff()?0:u.getId(),text(status,"trạng thái",30,false),text(keyword,"từ khóa",120,false),courseId);
    }
    public List<History> history(int id,User u) throws SQLException { find(id,u); return dao.history(id); }
    private void person(Admission a,String originalDays) {
        a.setLastname(text(a.getLastname(),"họ",80,true)); a.setFirstname(text(a.getFirstname(),"tên",40,true)); a.setBirthday(birthday(a.getBirthday()));
        require(List.of("Học sinh","Sinh viên","Người đi làm").contains(a.getAudience()),"Chọn đối tượng học viên.");
        boolean studying=!"Người đi làm".equals(a.getAudience());
        a.setSchool(text(a.getSchool(),"trường đang học",150,studying)); a.setSchoolClass(text(a.getSchoolClass(),"lớp",80,studying));
        if(!studying) { a.setSchool(""); a.setSchoolClass(""); }
        a.setEmail(email(a.getEmail())); a.setPhone(phone(a.getPhone())); a.setNotes(text(a.getNotes(),"ghi chú",2000,false));
        a.setRequestedDays(subset(a.getRequestedDays(),originalDays));
    }
    public int submit(Admission a,User u,Course c) throws SQLException {
        require(!u.isStaff(),"Vui lòng dùng tài khoản người đăng ký để gửi hồ sơ.");
        require(c.getId()==a.getCourseId(),"Khóa học không hợp lệ."); person(a,c.getDays());
        require(c.getOpen(),"Khóa học đã đóng đăng ký.");
        // Snapshot values are loaded server-side. The controller checks the form fingerprint.
        a.setOriginalFee(c.getFee()); a.setOriginalDays(c.getDays()); a.setOriginalTime(c.getTime()); a.setCourseName(c.getName());
        a.setOriginalStartDate(c.getStartDate());
        return dao.insert(a,u);
    }
    public void resubmit(int id,int version,User u,Admission updated) throws SQLException {
        dao.transition(id,version,u,tx->{ Admission a=tx.admission;
            require(u.getId()==a.getUserId()&&!u.isStaff(),"Bạn không có quyền bổ sung hồ sơ này.");
            require("NEEDS_INFO".equals(a.getStatus()),"Chỉ bổ sung khi nhân viên yêu cầu."); person(updated,a.getOriginalDays());
            if(updated.getAttachmentKey()==null) { updated.setAttachmentKey(a.getAttachmentKey()); updated.setAttachmentName(a.getAttachmentName()); updated.setAttachmentType(a.getAttachmentType()); }
            tx.person(updated); tx.status("PENDING"); tx.history("Bổ sung hồ sơ","Người đăng ký đã gửi lại thông tin để kiểm tra.");
        });
    }
    public void staffAction(int id,int version,User u,String action,String note,String requestedDays) throws SQLException {
        dao.transition(id,version,u,tx->{ Admission a=tx.admission;
            require(u.isStaff(),"Chỉ nhân viên hoặc quản trị viên được xử lý hồ sơ."); require(!a.isFinal(),"Hồ sơ đã kết thúc xử lý.");
            switch(action) {
            case "needsinfo":
                require("PENDING".equals(a.getStatus()),"Chỉ yêu cầu bổ sung hồ sơ đang chờ kiểm tra.");
                tx.status("NEEDS_INFO"); tx.history("Yêu cầu bổ sung",text(note,"nội dung cần bổ sung",2000,true)); break;
            case "escalate":
                require(List.of("PENDING","WAITING_CONFIRMATION").contains(a.getStatus()),"Chưa thể chuyển đề nghị ở trạng thái này.");
                String reason=text(note,"nội dung đề nghị và lý do",2000,true); String days=subset(requestedDays,a.getOriginalDays());
                tx.propose(reason,days); tx.status("WAITING_ADMIN"); tx.history("Chuyển đề nghị",reason+"; Ngày đề nghị: "+days); break;
            case "ready":
                require("PENDING".equals(a.getStatus()),"Hồ sơ chưa ở trạng thái chờ kiểm tra.");
                require(a.getRequestedDays().equals(a.getOriginalDays()),"Hồ sơ có mong muốn học khác lịch. Hãy chuyển đề nghị cho quản trị viên.");
                tx.status("WAITING_CONFIRMATION"); tx.history("Chờ xác nhận","Áp dụng lịch và học phí gốc. Nhân viên cần xác nhận lại với người học."); break;
            case "confirm":
                require("WAITING_CONFIRMATION".equals(a.getStatus()),"Phải hoàn tất kiểm tra/đề nghị trước khi xác nhận nhập học.");
                tx.status("APPROVED"); tx.history("Duyệt hồ sơ",text(note,"ghi nhận xác nhận đồng ý của người học",2000,true)+"; Học phí: "+a.getAppliedFee().toPlainString()+"; Ngày học: "+a.getAppliedDays()); break;
            case "cancel":
                require(!"WAITING_ADMIN".equals(a.getStatus()),"Đang chờ quản trị viên xử lý đề nghị. Vui lòng hoàn tất đề nghị trước.");
                tx.status("CANCELLED"); tx.history("Hủy hồ sơ",text(note,"lý do hủy",2000,true)); break;
            default: throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
        });
    }
    public void cancelOwn(int id,int version,User u,String reason) throws SQLException {
        dao.transition(id,version,u,tx->{ Admission a=tx.admission;
            require(u.getId()==a.getUserId()&&!u.isStaff(),"Bạn không có quyền hủy hồ sơ này.");
            require(List.of("PENDING","NEEDS_INFO").contains(a.getStatus()),"Hồ sơ đang được xử lý. Vui lòng liên hệ nhân viên để hủy.");
            tx.status("CANCELLED"); tx.history("Người đăng ký hủy hồ sơ",text(reason,"lý do hủy",2000,true));
        });
    }
    public void decide(int id,int version,User u,boolean approved,String note,String days,String fee) throws SQLException {
        dao.transition(id,version,u,tx->{ Admission a=tx.admission;
            require(u.isAdmin(),"Chỉ quản trị viên được xét duyệt đề nghị.");
            require("WAITING_ADMIN".equals(a.getStatus())&&a.getProposal()!=null&&"PENDING".equals(a.getProposal().getStatus()),"Không có đề nghị đang chờ duyệt.");
            String reason=text(note,approved?"nội dung phê duyệt":"lý do từ chối",2000,true);
            BigDecimal amount=null; String selected=null;
            if(approved) { amount=fee(fee); require(amount.compareTo(a.getOriginalFee())<=0,"Học phí đề nghị không được cao hơn học phí gốc."); selected=subset(days,a.getOriginalDays()); }
            tx.decide(approved,reason,selected,amount); tx.status("WAITING_CONFIRMATION");
            tx.history(approved?"Chấp thuận đề nghị":"Từ chối đề nghị",reason+(approved?"; Học phí: "+amount.toPlainString()+"; Ngày học: "+selected:"; Áp dụng học phí và lịch gốc. Hồ sơ chưa bị hủy."));
        });
    }
}
