package model.bo;

import java.sql.SQLException;
import java.util.List;
import model.bean.User;
import model.dao.*;
import static model.bo.Validation.*;

public class UserBO {
    private final UserDAO dao=new UserDAO();
    public User login(String username,String password) throws SQLException {
        User u=dao.find(text(username,"tên đăng nhập",40,true));
        require(u!=null && u.getActive() && PasswordUtil.matches(password,u.getPassword()),"Tên đăng nhập hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa."); return u;
    }
    public User current(int id) throws SQLException { User u=dao.find(id); return u!=null&&u.getActive()?u:null; }
    public void register(User u,String confirm,User actor) throws SQLException {
        u.setUsername(text(u.getUsername(),"tên đăng nhập",40,true));
        require(u.getUsername().matches("[A-Za-z0-9._-]{4,40}"),"Tên đăng nhập gồm 4–40 ký tự chữ, số, dấu chấm, gạch ngang hoặc gạch dưới.");
        require(u.getPassword()!=null && u.getPassword().length()>=8 && u.getPassword().length()<=72,"Mật khẩu cần từ 8 đến 72 ký tự.");
        require(u.getPassword().equals(confirm),"Mật khẩu nhập lại chưa khớp.");
        u.setLastname(text(u.getLastname(),"họ",80,true)); u.setFirstname(text(u.getFirstname(),"tên",40,true));
        u.setEmail(email(u.getEmail())); u.setPhone(phone(u.getPhone()));
        if(actor==null) u.setRole("APPLICANT");
        else { require(actor.isAdmin(),"Bạn không có quyền tạo nhân viên."); require("STAFF".equals(u.getRole()),"Chỉ tạo tài khoản nhân viên tại đây."); }
        u.setPassword(PasswordUtil.hash(u.getPassword()));
        try { dao.insert(u); } catch(SQLException e) { if(e.getErrorCode()==1062) throw new IllegalArgumentException("Tên đăng nhập đã tồn tại."); throw e; }
    }
    public List<User> list(User actor) throws SQLException { require(actor.isAdmin(),"Bạn không có quyền xem tài khoản."); return dao.list(); }
    public void setActive(User actor,int id,boolean active) throws SQLException {
        require(actor.isAdmin(),"Bạn không có quyền quản lý tài khoản."); require(actor.getId()!=id,"Không thể khóa tài khoản đang đăng nhập."); dao.setActive(actor.getId(),id,active);
    }
}
