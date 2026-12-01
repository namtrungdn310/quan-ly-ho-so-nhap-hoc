package model.dao;

import java.sql.*;
import java.util.*;
import model.bean.User;

public class UserDAO {
    private User row(ResultSet r) throws SQLException {
        User u = new User();
        u.setId(r.getInt("id")); u.setUsername(r.getString("username")); u.setPassword(r.getString("password"));
        u.setLastname(r.getString("lastname")); u.setFirstname(r.getString("firstname")); u.setEmail(r.getString("email"));
        u.setPhone(r.getString("phone")); u.setRole(r.getString("role")); u.setActive(r.getBoolean("active")); return u;
    }
    public User find(int id) throws SQLException { return lookup("id", id); }
    public User find(String username) throws SQLException { return lookup("username", username); }
    private User lookup(String column, Object value) throws SQLException {
        try(Connection c=Database.open(); PreparedStatement s=c.prepareStatement("SELECT * FROM users WHERE "+column+"=?")) {
            s.setObject(1,value); try(ResultSet r=s.executeQuery()) { return r.next()?row(r):null; }
        }
    }
    public List<User> list() throws SQLException {
        List<User> list=new ArrayList<>();
        try(Connection c=Database.open(); PreparedStatement s=c.prepareStatement("SELECT * FROM users ORDER BY id"); ResultSet r=s.executeQuery()) {
            while(r.next()) list.add(row(r));
        } return list;
    }
    public void insert(User u) throws SQLException {
        try(Connection c=Database.open(); PreparedStatement s=c.prepareStatement("INSERT INTO users(username,password,lastname,firstname,email,phone,role,active) VALUES(?,?,?,?,?,?,?,1)")) {
            s.setString(1,u.getUsername()); s.setString(2,u.getPassword()); s.setString(3,u.getLastname()); s.setString(4,u.getFirstname());
            s.setString(5,u.getEmail()); s.setString(6,u.getPhone()); s.setString(7,u.getRole()); s.executeUpdate();
        }
    }
    // Lock the actor and target together; never disable the acting administrator.
    public void setActive(int actorId, int targetId, boolean active) throws SQLException {
        try(Connection c=Database.open()) {
            c.setAutoCommit(false);
            try {
                try(PreparedStatement s=c.prepareStatement("SELECT id,role,active FROM users WHERE id IN (?,?) ORDER BY id FOR UPDATE")) {
                    s.setInt(1,actorId); s.setInt(2,targetId);
                    boolean permitted=false, found=false;
                    try(ResultSet r=s.executeQuery()) { while(r.next()) {
                        if(r.getInt(1)==actorId) permitted=r.getBoolean(3)&&"ADMIN".equals(r.getString(2));
                        if(r.getInt(1)==targetId) found=true;
                    }}
                    if(!permitted || !found || actorId==targetId) throw new IllegalArgumentException("Không thể thay đổi tài khoản này.");
                }
                try(PreparedStatement s=c.prepareStatement("UPDATE users SET active=? WHERE id=?")) { s.setBoolean(1,active); s.setInt(2,targetId); s.executeUpdate(); }
                c.commit();
            } catch(SQLException|RuntimeException e) { c.rollback(); throw e; }
        }
    }
}
