package com.shadsluiter.ordersapp.data;

import com.shadsluiter.ordersapp.exceptions.DataAccessException;
import com.shadsluiter.ordersapp.models.OrderEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
public class OrdersDAO {

    private static final Logger logger = LoggerFactory.getLogger(OrdersDAO.class);

    private final DataSource dataSource;

    public OrdersDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<OrderEntity> findAll() {
        List<OrderEntity> orders = new ArrayList<>();
        String sql = "SELECT id, date, customerid, notes FROM orders";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                orders.add(mapRow(rs));
            }
            return orders;

        } catch (SQLException e) {
            logger.error("Database error while retrieving all orders", e);
            throw new DataAccessException("Unable to retrieve orders.", e);
        }
    }

    public OrderEntity findById(Long id) {
        String sql = "SELECT id, date, customerid, notes FROM orders WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }

            return null;

        } catch (SQLException e) {
            logger.error("Database error while retrieving order with id {}", id, e);
            throw new DataAccessException("Unable to retrieve order.", e);
        }
    }

    public OrderEntity save(OrderEntity order) {
        String sql = "INSERT INTO orders (date, customerid, notes) VALUES (?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setDate(1, new Date(order.getDate().getTime()));
            pstmt.setLong(2, order.getCustomerid());
            pstmt.setString(3, order.getNotes());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 1) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        order.setId(rs.getLong(1));
                    }
                }
                return order;
            }

            throw new DataAccessException("Order was not saved.", null);

        } catch (SQLException e) {
            logger.error("Database error while saving order for customer {}", order.getCustomerid(), e);
            throw new DataAccessException("Unable to save order.", e);
        }
    }

    public void update(OrderEntity order) {
        String sql = "UPDATE orders SET date = ?, customerid = ?, notes = ? WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, new Date(order.getDate().getTime()));
            pstmt.setLong(2, order.getCustomerid());
            pstmt.setString(3, order.getNotes());
            pstmt.setLong(4, order.getId());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new DataAccessException("Order not found for update.", null);
            }

        } catch (SQLException e) {
            logger.error("Database error while updating order with id {}", order.getId(), e);
            throw new DataAccessException("Unable to update order.", e);
        }
    }

    public void delete(Long id) {
        String sql = "DELETE FROM orders WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new DataAccessException("Order not found for delete.", null);
            }

        } catch (SQLException e) {
            logger.error("Database error while deleting order with id {}", id, e);
            throw new DataAccessException("Unable to delete order.", e);
        }
    }

    public List<OrderEntity> findByCustomerId(Long id) {
        List<OrderEntity> orders = new ArrayList<>();
        String sql = "SELECT id, date, customerid, notes FROM orders WHERE customerid = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }

            return orders;

        } catch (SQLException e) {
            logger.error("Database error while retrieving orders for customer {}", id, e);
            throw new DataAccessException("Unable to retrieve customer orders.", e);
        }
    }

    public List<OrderEntity> findBySearch(String search) {
        List<OrderEntity> orders = new ArrayList<>();
        String sql = "SELECT id, date, customerid, notes FROM orders WHERE notes LIKE ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + search + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }

            return orders;

        } catch (SQLException e) {
            logger.error("Database error while searching orders with term '{}'", search, e);
            throw new DataAccessException("Unable to search orders.", e);
        }
    }

    private OrderEntity mapRow(ResultSet rs) throws SQLException {
        OrderEntity order = new OrderEntity();
        order.setId(rs.getLong("id"));
        order.setDate(rs.getDate("date"));
        order.setCustomerid(rs.getLong("customerid"));
        order.setNotes(rs.getString("notes"));
        return order;
    }
}