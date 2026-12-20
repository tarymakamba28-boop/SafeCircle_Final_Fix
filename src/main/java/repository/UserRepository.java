package repository;

import model.User;
import util.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (name, gender, birthday, phone) VALUES (?, ?, ?, ?)";
        try (Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,user.getName()); p.setString(2,user.getGender());
            p.setString(3,user.getBirthday()); p.setString(4,user.getPhone());
            return p.executeUpdate()>0;
        } catch(SQLException e) { System.err.println("Add user error: "+e.getMessage()); return false; }
    }

    // Include account data so administrators can identify registered accounts and roles.
    public List<User> getAllUsers() {
        List<User> users=new ArrayList<>();
        String sql="""
            SELECT u.id,u.name,u.gender,u.birthday,u.phone,a.username,a.email,a.role
            FROM users u LEFT JOIN accounts a ON a.user_id=u.id ORDER BY u.id
            """;
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            while(r.next()) {
                User u=new User(); u.setId(r.getInt("id")); u.setName(r.getString("name"));
                u.setGender(r.getString("gender")); u.setBirthday(r.getString("birthday"));
                u.setPhone(r.getString("phone")); u.setUsername(r.getString("username"));
                u.setEmail(r.getString("email")); u.setRole(r.getString("role")); users.add(u);
            }
        } catch(SQLException e) { System.err.println("Get users error: "+e.getMessage()); }
        return users;
    }
    public boolean exists(int id) {
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement("SELECT id FROM users WHERE id=?")) {
            p.setInt(1,id); try(ResultSet r=p.executeQuery()){return r.next();}
        } catch(SQLException e){System.err.println("Check user error: "+e.getMessage());return false;}
    }
    public boolean updateUser(User u) {
        String sql="UPDATE users SET name=?,gender=?,birthday=?,phone=?,updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,u.getName());p.setString(2,u.getGender());p.setString(3,u.getBirthday());p.setString(4,u.getPhone());p.setInt(5,u.getId());return p.executeUpdate()>0;
        } catch(SQLException e){System.err.println("Update user error: "+e.getMessage());return false;}
    }
    public boolean deleteUser(int id) {
        try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement("DELETE FROM users WHERE id=?")) {
            p.setInt(1,id);return p.executeUpdate()>0;
        } catch(SQLException e){System.err.println("Delete user error: "+e.getMessage());return false;}
    }
}
