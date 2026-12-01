package model.dao;

import java.sql.*;
import java.util.*;
import model.bean.Course;

public class CourseDAO {
    static Course row(ResultSet r) throws SQLException {
        Course x=new Course(); x.setId(r.getInt("id")); x.setName(r.getString("name")); x.setProgram(r.getString("program"));
        x.setAudience(r.getString("audience")); x.setDays(r.getString("days")); x.setTime(r.getString("lesson_time"));
        x.setStartDate(r.getString("start_date")); x.setDescription(r.getString("description")); x.setFee(r.getBigDecimal("fee")); x.setOpen(r.getBoolean("is_open")); return x;
    }
    public Course find(int id) throws SQLException {
        try(Connection c=Database.open(); PreparedStatement s=c.prepareStatement("SELECT * FROM courses WHERE id=?")) {
            s.setInt(1,id); try(ResultSet r=s.executeQuery()) { return r.next()?row(r):null; }
        }
    }
    public List<Course> list(boolean all, String program, String keyword) throws SQLException {
        List<Course> list=new ArrayList<>();
        try(Connection c=Database.open(); PreparedStatement s=c.prepareStatement("SELECT * FROM courses WHERE (?=1 OR is_open=1) AND (?='' OR program=?) AND name LIKE ? ORDER BY id")) {
            s.setBoolean(1,all); s.setString(2,program); s.setString(3,program); s.setString(4,"%"+keyword+"%");
            try(ResultSet r=s.executeQuery()) { while(r.next()) list.add(row(r)); }
        } return list;
    }
    public void save(Course x) throws SQLException {
        String q=x.getId()==0?"INSERT INTO courses(name,program,audience,days,lesson_time,start_date,description,fee,is_open) VALUES(?,?,?,?,?,?,?,?,?)":
                "UPDATE courses SET name=?,program=?,audience=?,days=?,lesson_time=?,start_date=?,description=?,fee=?,is_open=? WHERE id=?";
        try(Connection c=Database.open(); PreparedStatement s=c.prepareStatement(q)) {
            s.setString(1,x.getName()); s.setString(2,x.getProgram()); s.setString(3,x.getAudience()); s.setString(4,x.getDays());
            s.setString(5,x.getTime()); s.setString(6,x.getStartDate()); s.setString(7,x.getDescription()); s.setBigDecimal(8,x.getFee()); s.setBoolean(9,x.getOpen());
            if(x.getId()!=0) s.setInt(10,x.getId());
            if(s.executeUpdate()!=1) throw new IllegalArgumentException("Không tìm thấy khóa học.");
        }
    }
}
