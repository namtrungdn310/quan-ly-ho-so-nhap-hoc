package model.dao;

import java.sql.*;
import java.util.*;
import model.bean.*;

public class AdmissionDAO {
    private Admission row(ResultSet r) throws SQLException {
        Admission a=new Admission();
        a.setId(r.getInt("id")); a.setUserId(r.getInt("user_id")); a.setCourseId(r.getInt("course_id")); a.setVersion(r.getInt("version"));
        a.setLastname(r.getString("lastname")); a.setFirstname(r.getString("firstname")); a.setBirthday(r.getString("birthday"));
        a.setAudience(r.getString("audience")); a.setSchool(r.getString("school")); a.setSchoolClass(r.getString("school_class"));
        a.setPhone(r.getString("phone")); a.setEmail(r.getString("email")); a.setNotes(r.getString("notes")); a.setRequestedDays(r.getString("requested_days"));
        a.setStatus(r.getString("status")); a.setCreatedAt(r.getString("created_at")); a.setUpdatedAt(r.getString("updated_at"));
        a.setCourseName(r.getString("course_name")); a.setOriginalFee(r.getBigDecimal("original_fee")); a.setOriginalDays(r.getString("original_days")); a.setOriginalTime(r.getString("original_time"));
        a.setOriginalStartDate(r.getString("original_start_date"));
        a.setAttachmentKey(r.getString("attachment_key")); a.setAttachmentName(r.getString("attachment_name")); a.setAttachmentType(r.getString("attachment_type")); return a;
    }
    private Proposal proposal(Connection c, int id) throws SQLException {
        try(PreparedStatement s=c.prepareStatement("SELECT p.*,s.username staff_name,u.username admin_name FROM special_requests p JOIN users s ON s.id=p.staff_id LEFT JOIN users u ON u.id=p.admin_id WHERE p.application_id=? ORDER BY p.id DESC LIMIT 1")) {
            s.setInt(1,id); try(ResultSet r=s.executeQuery()) {
                if(!r.next()) return null;
                Proposal p=new Proposal(); p.setId(r.getInt("id")); p.setAdmissionId(id); p.setStaffId(r.getInt("staff_id"));
                p.setReason(r.getString("reason")); p.setRequestedDays(r.getString("requested_days")); p.setStatus(r.getString("status"));
                p.setDecisionNote(r.getString("decision_note")); p.setDays(r.getString("approved_days")); p.setFee(r.getBigDecimal("approved_fee"));
                p.setCreatedAt(r.getString("created_at")); p.setDecidedAt(r.getString("decided_at")); p.setStaffName(r.getString("staff_name")); p.setAdminName(r.getString("admin_name")); return p;
            }
        }
    }
    public Admission find(int id) throws SQLException {
        try(Connection c=Database.open(); PreparedStatement s=c.prepareStatement("SELECT * FROM applications WHERE id=?")) {
            s.setInt(1,id); try(ResultSet r=s.executeQuery()) { if(!r.next()) return null; Admission a=row(r); a.setProposal(proposal(c,id)); return a; }
        }
    }
    public List<Admission> list(int owner, String status, String keyword, int courseId) throws SQLException {
        List<Admission> list=new ArrayList<>();
        try(Connection c=Database.open(); PreparedStatement s=c.prepareStatement("SELECT * FROM applications WHERE (?=0 OR user_id=?) AND (?='' OR status=?) AND (?=0 OR course_id=?) AND (CONCAT(lastname,' ',firstname) LIKE ? OR phone LIKE ? OR CAST(id AS CHAR)=?) ORDER BY id DESC")) {
            s.setInt(1,owner); s.setInt(2,owner); s.setString(3,status); s.setString(4,status); s.setInt(5,courseId); s.setInt(6,courseId);
            s.setString(7,"%"+keyword+"%"); s.setString(8,"%"+keyword+"%"); s.setString(9,keyword);
            try(ResultSet r=s.executeQuery()) { while(r.next()) list.add(row(r)); }
        } return list;
    }
    public List<History> history(int id) throws SQLException {
        List<History> list=new ArrayList<>();
        try(Connection c=Database.open(); PreparedStatement s=c.prepareStatement("SELECT h.*,u.username FROM application_history h JOIN users u ON h.actor_id=u.id WHERE application_id=? ORDER BY h.id DESC")) {
            s.setInt(1,id); try(ResultSet r=s.executeQuery()) { while(r.next()) {
                History h=new History(); h.setActor(r.getString("username")); h.setAction(r.getString("action")); h.setNote(r.getString("note")); h.setCreatedAt(r.getString("created_at")); list.add(h);
            }}
        } return list;
    }
    private void actor(Connection c, User u) throws SQLException {
        try(PreparedStatement s=c.prepareStatement("SELECT role,active FROM users WHERE id=? FOR UPDATE")) {
            s.setInt(1,u.getId()); try(ResultSet r=s.executeQuery()) {
                if(!r.next() || !r.getBoolean("active") || !u.getRole().equals(r.getString("role"))) throw new IllegalArgumentException("Quyền truy cập đã thay đổi. Vui lòng đăng nhập lại.");
            }
        }
    }
    public int insert(Admission a, User u) throws SQLException {
        try(Connection c=Database.open()) {
            c.setAutoCommit(false);
            try {
                actor(c,u);
                Course course;
                try(PreparedStatement s=c.prepareStatement("SELECT * FROM courses WHERE id=? FOR UPDATE")) {
                    s.setInt(1,a.getCourseId()); try(ResultSet r=s.executeQuery()) {
                        if(!r.next() || !r.getBoolean("is_open")) throw new IllegalArgumentException("Khóa học đã đóng đăng ký.");
                        course=CourseDAO.row(r);
                    }
                }
                // The form contains a version of the price/schedule the applicant saw.
                if(a.getOriginalFee().compareTo(course.getFee())!=0 || !a.getOriginalDays().equals(course.getDays()) || !a.getOriginalTime().equals(course.getTime()) || !a.getCourseName().equals(course.getName()) || !a.getOriginalStartDate().equals(course.getStartDate()))
                    throw new IllegalArgumentException("Thông tin khóa học vừa thay đổi. Mở lại trang đăng ký để xem học phí và lịch mới.");
                try(PreparedStatement s=c.prepareStatement("SELECT id FROM applications WHERE user_id=? AND course_id=? AND status<>'CANCELLED'")) {
                    s.setInt(1,u.getId()); s.setInt(2,a.getCourseId()); try(ResultSet r=s.executeQuery()) { if(r.next()) throw new IllegalArgumentException("Bạn đã có hồ sơ cho khóa học này. Vui lòng xem trong Hồ sơ của tôi."); }
                }
                String q="INSERT INTO applications(user_id,course_id,lastname,firstname,birthday,audience,school,school_class,phone,email,notes,requested_days,course_name,original_fee,original_days,original_time,original_start_date,attachment_key,attachment_name,attachment_type,status) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,'PENDING')";
                try(PreparedStatement s=c.prepareStatement(q,Statement.RETURN_GENERATED_KEYS)) {
                    s.setInt(1,u.getId()); s.setInt(2,a.getCourseId()); bindPerson(s,a,3); s.setString(13,course.getName()); s.setBigDecimal(14,course.getFee());
                    s.setString(15,course.getDays()); s.setString(16,course.getTime()); s.setString(17,course.getStartDate()); s.setString(18,a.getAttachmentKey()); s.setString(19,a.getAttachmentName()); s.setString(20,a.getAttachmentType());
                    s.executeUpdate(); try(ResultSet r=s.getGeneratedKeys()) { r.next(); a.setId(r.getInt(1)); }
                }
                new Tx(c,a,u).history("Gửi hồ sơ", "Đã tiếp nhận hồ sơ đăng ký.");
                c.commit(); return a.getId();
            } catch(SQLException|RuntimeException e) { c.rollback(); throw e; }
        }
    }
    private void bindPerson(PreparedStatement s,Admission a,int offset) throws SQLException {
        Object[] values={a.getLastname(),a.getFirstname(),a.getBirthday(),a.getAudience(),a.getSchool(),a.getSchoolClass(),a.getPhone(),a.getEmail(),a.getNotes(),a.getRequestedDays()};
        for(int i=0;i<values.length;i++) s.setObject(offset+i,values[i]);
    }
    @FunctionalInterface public interface Work { void run(Tx tx) throws SQLException; }
    // All state transitions lock the application before checking the business rules.
    public void transition(int id, int version, User u, Work work) throws SQLException {
        try(Connection c=Database.open()) {
            c.setAutoCommit(false);
            try {
                actor(c,u); Admission a;
                try(PreparedStatement s=c.prepareStatement("SELECT * FROM applications WHERE id=? FOR UPDATE")) {
                    s.setInt(1,id); try(ResultSet r=s.executeQuery()) { if(!r.next()) throw new IllegalArgumentException("Không tìm thấy hồ sơ."); a=row(r); }
                }
                if(a.getVersion()!=version) throw new IllegalArgumentException("Hồ sơ đã được xử lý ở cửa sổ khác. Hãy tải lại trang trước khi thao tác.");
                a.setProposal(proposal(c,id));
                work.run(new Tx(c,a,u));
                try(PreparedStatement s=c.prepareStatement("UPDATE applications SET version=version+1,updated_at=CURRENT_TIMESTAMP WHERE id=?")) { s.setInt(1,id); s.executeUpdate(); }
                c.commit();
            } catch(SQLException|RuntimeException e) { c.rollback(); throw e; }
        }
    }
    public class Tx {
        private final Connection c;
        public final Admission admission;
        public final User user;
        Tx(Connection c, Admission a, User u) { this.c=c; admission=a; user=u; }
        public void status(String status) throws SQLException {
            try(PreparedStatement s=c.prepareStatement("UPDATE applications SET status=? WHERE id=?")) { s.setString(1,status); s.setInt(2,admission.getId()); s.executeUpdate(); }
        }
        public void history(String action,String note) throws SQLException {
            try(PreparedStatement s=c.prepareStatement("INSERT INTO application_history(application_id,actor_id,action,note) VALUES(?,?,?,?)")) {
                s.setInt(1,admission.getId()); s.setInt(2,user.getId()); s.setString(3,action); s.setString(4,note); s.executeUpdate();
            }
        }
        public void person(Admission a) throws SQLException {
            try(PreparedStatement s=c.prepareStatement("UPDATE applications SET lastname=?,firstname=?,birthday=?,audience=?,school=?,school_class=?,phone=?,email=?,notes=?,requested_days=?,attachment_key=?,attachment_name=?,attachment_type=? WHERE id=?")) {
                bindPerson(s,a,1); s.setString(11,a.getAttachmentKey()); s.setString(12,a.getAttachmentName()); s.setString(13,a.getAttachmentType()); s.setInt(14,admission.getId()); s.executeUpdate();
            }
        }
        public void propose(String reason,String days) throws SQLException {
            try(PreparedStatement s=c.prepareStatement("INSERT INTO special_requests(application_id,staff_id,reason,requested_days,status) VALUES(?,?,?,?,'PENDING')")) {
                s.setInt(1,admission.getId()); s.setInt(2,user.getId()); s.setString(3,reason); s.setString(4,days); s.executeUpdate();
            }
        }
        public void decide(boolean approved,String note,String days,java.math.BigDecimal fee) throws SQLException {
            try(PreparedStatement s=c.prepareStatement("UPDATE special_requests SET status=?,decision_note=?,approved_days=?,approved_fee=?,admin_id=?,decided_at=CURRENT_TIMESTAMP WHERE id=? AND status='PENDING'")) {
                s.setString(1,approved?"APPROVED":"REJECTED"); s.setString(2,note); s.setString(3,approved?days:null); s.setBigDecimal(4,approved?fee:null);
                s.setInt(5,user.getId()); s.setInt(6,admission.getProposal().getId());
                if(s.executeUpdate()!=1) throw new IllegalArgumentException("Đề nghị đã được xử lý.");
            }
        }
    }
}
