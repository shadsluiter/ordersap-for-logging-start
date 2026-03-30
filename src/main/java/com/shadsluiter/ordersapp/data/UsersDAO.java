package com.shadsluiter.ordersapp.data;

import com.shadsluiter.ordersapp.exceptions.DataAccessException;
import com.shadsluiter.ordersapp.models.UserEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class UsersDAO {

    private static final Logger logger = LoggerFactory.getLogger(UsersDAO.class);

    private final DataSource dataSource;

    public UsersDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<UserEntity> findAll() {
        List<UserEntity> users = new ArrayList<>();
        String sql = "SELECT id, login_name, password FROM users";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                users.add(mapRow(rs));
            }
            return users;

        } catch (SQLException e) {
            logger.error("Database error while retrieving all users", e);
            throw new DataAccessException("Unable to retrieve users.", e);
        }
    }

    public UserEntity findById(Long id) {
        String sql = "SELECT id, login_name, password FROM users WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            logger.error("Database error while retrieving user with id {}", id, e);
            throw new DataAccessException("Unable to retrieve user.", e);
        }
    }

    public UserEntity findByLoginName(String loginName) {
        String sql = "SELECT id, login_name, password FROM users WHERE login_name = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, loginName);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            logger.error("Database error while retrieving user with login name {}", loginName, e);
            throw new DataAccessException("Unable to retrieve user by login name.", e);
        }
    }

    public void save(UserEntity user) {
        String sql = "INSERT INTO users (login_name, password) VALUES (?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getLoginName());
            stmt.setString(2, user.getPassword());
            stmt.executeUpdate();

        } catch (SQLException e) {
            logger.error("Database error while saving user {}", user.getLoginName(), e);
            throw new DataAccessException("Unable to save user.", e);
        }
    }

    public void update(UserEntity user) {
        String sql = "UPDATE users SET login_name = ?, password = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getLoginName());
            stmt.setString(2, user.getPassword());
            stmt.setLong(3, user.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new DataAccessException("User not found for update.", null);
            }

        } catch (SQLException e) {
            logger.error("Database error while updating user id {}", user.getId(), e);
            throw new DataAccessException("Unable to update user.", e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new DataAccessException("User not found for delete.", null);
            }

        } catch (SQLException e) {
            logger.error("Database error while deleting user id {}", id, e);
            throw new DataAccessException("Unable to delete user.", e);
        }
    }

    private UserEntity mapRow(ResultSet rs) throws SQLException {
        UserEntity user = new UserEntity();
        user.setId(rs.getLong("id"));
        user.setLoginName(rs.getString("login_name"));
        user.setPassword(rs.getString("password"));
        return user;
    }
}