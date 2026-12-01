package model.bo;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import model.bean.*;
import model.dao.CourseDAO;
import static model.bo.Validation.*;

public class CourseBO {
    public static final String[] PROGRAMS={"Phổ thông","Học sinh giỏi 9","Chuyên Lê Quý Đôn","Học sinh giỏi 12","IELTS","TOEIC"};
    public static final String[] AUDIENCES={"Học sinh","Sinh viên","Người đi làm","Mọi đối tượng"};
    private final CourseDAO dao=new CourseDAO();
    public List<Course> list(boolean all,String program,String keyword) throws SQLException { return dao.list(all,program,keyword); }
    public Course find(int id) throws SQLException { Course c=dao.find(id); require(c!=null,"Không tìm thấy khóa học."); return c; }
    public void save(Course c,User actor) throws SQLException {
        require(actor.isAdmin(),"Bạn không có quyền sửa khóa học.");
        c.setName(text(c.getName(),"tên khóa học",150,true)); c.setDescription(text(c.getDescription(),"mô tả",2000,false));
        require(Arrays.asList(PROGRAMS).contains(c.getProgram()),"Chương trình không hợp lệ.");
        require(Arrays.asList(AUDIENCES).contains(c.getAudience()),"Đối tượng không hợp lệ.");
        c.setDays(days(c.getDays())); c.setFee(fee(c.getFee()==null?null:c.getFee().toPlainString()));
        require(c.getTime()!=null&&c.getTime().matches("([01][0-9]|2[0-3]):[0-5][0-9] - ([01][0-9]|2[0-3]):[0-5][0-9]"),"Giờ học có dạng 18:00 - 19:30.");
        require(c.getTime().substring(0,5).compareTo(c.getTime().substring(8))<0,"Giờ kết thúc phải sau giờ bắt đầu.");
        try { c.setStartDate(LocalDate.parse(c.getStartDate()).toString()); } catch(Exception e) { throw new IllegalArgumentException("Ngày khai giảng không hợp lệ."); }
        dao.save(c);
    }
}
