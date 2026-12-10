package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import business.User;



public class UserDB {

    private static boolean tableChecked = false;

   
    private static synchronized void ensureTable(Connection connection) {
        if (tableChecked) {
            return;
        }
        String sql = "CREATE TABLE IF NOT EXISTS users ("
                + " user_id SERIAL PRIMARY KEY,"
                + " email VARCHAR(100) NOT NULL UNIQUE,"
                + " first_name VARCHAR(50),"
                + " last_name VARCHAR(50))";
        Statement s = null;
        try {
            s = connection.createStatement();
            s.executeUpdate(sql);
            tableChecked = true;
        } catch (SQLException e) {
            System.out.println(e);
        } finally {
            DBUtil.closeStatement(s);
        }
    }

    public static int insert(User user) {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        if (connection == null) {
            return 0;
        }
        ensureTable(connection);

        PreparedStatement ps = null;
        String query = "INSERT INTO users (email, first_name, last_name) VALUES (?, ?, ?)";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getFirstName());
            ps.setString(3, user.getLastName());
            return ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e);
            return 0;
        } finally {
            DBUtil.closePreparedStatement(ps);
            pool.freeConnection(connection);
        }
    }

    public static boolean emailExists(String email) {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        if (connection == null) {
            return false;
        }
        ensureTable(connection);

        PreparedStatement ps = null;
        ResultSet rs = null;
        String query = "SELECT email FROM users WHERE LOWER(email) = LOWER(?)";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, email);
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println(e);
            return false;
        } finally {
            DBUtil.closeResultSet(rs);
            DBUtil.closePreparedStatement(ps);
            pool.freeConnection(connection);
        }
    }
}
