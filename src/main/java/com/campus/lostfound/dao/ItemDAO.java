package com.campus.lostfound.dao;

import com.campus.lostfound.model.Item;
import com.campus.lostfound.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Data Access Object for items (both LOST and FOUND).
 */
public class ItemDAO {

    private static final String BASE_SELECT =
            "SELECT i.id, i.user_id, u.name AS reporter_name, u.roll_no AS reporter_roll_no, "
          + "u.email AS reporter_email, i.type, i.title, i.category, i.description, i.location, "
          + "i.item_date, i.kept_at, i.image_path, i.status, i.handed_over_to, i.returned_at, "
          + "i.created_at, i.updated_at "
          + "FROM items i JOIN users u ON i.user_id = u.id ";

    public int create(Item item) throws SQLException {
        String sql = "INSERT INTO items (user_id, type, title, category, description, location, "
                   + "item_date, kept_at, image_path, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getUserId());
            ps.setString(2, item.getType());
            ps.setString(3, item.getTitle());
            ps.setString(4, item.getCategory());
            ps.setString(5, item.getDescription());
            ps.setString(6, item.getLocation());
            ps.setDate(7, item.getItemDate());
            ps.setString(8, item.getKeptAt());
            ps.setString(9, item.getImagePath());
            ps.setString(10, item.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    item.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public Item findById(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE i.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public List<Item> findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE i.user_id = ? ORDER BY i.created_at DESC";
        return queryList(sql, ps -> ps.setInt(1, userId));
    }

    public List<Item> findMatchableFoundItems() throws SQLException {
        String sql = BASE_SELECT
                   + "WHERE i.type = 'FOUND' AND i.status IN ('AVAILABLE', 'CLAIM_PENDING', 'UNDER_REVIEW') "
                   + "ORDER BY i.item_date DESC, i.created_at DESC";
        return queryList(sql, ps -> {});
    }

    public List<Item> findMatchableLostItems() throws SQLException {
        String sql = BASE_SELECT
                   + "WHERE i.type = 'LOST' AND i.status IN ('OPEN', 'MATCHED') "
                   + "ORDER BY i.item_date DESC, i.created_at DESC";
        return queryList(sql, ps -> {});
    }

    public List<Item> findAllForAdmin(String typeFilter, String statusFilter) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (typeFilter != null && !typeFilter.isEmpty()) {
            sql.append("AND i.type = ? ");
            params.add(typeFilter);
        }
        if (statusFilter != null && !statusFilter.isEmpty()) {
            sql.append("AND i.status = ? ");
            params.add(statusFilter);
        }
        sql.append("ORDER BY i.created_at DESC");
        return queryList(sql.toString(), ps -> bindParams(ps, params));
    }

    public boolean update(Item item) throws SQLException {
        String sql = "UPDATE items SET title = ?, category = ?, description = ?, location = ?, "
                   + "item_date = ?, kept_at = ?, image_path = COALESCE(?, image_path) WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getTitle());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getDescription());
            ps.setString(4, item.getLocation());
            ps.setDate(5, item.getItemDate());
            ps.setString(6, item.getKeptAt());
            ps.setString(7, item.getImagePath());
            ps.setInt(8, item.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE items SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean markReturned(int id, String handedOverTo) throws SQLException {
        String sql = "UPDATE items SET status = 'RETURNED', handed_over_to = ?, returned_at = CURRENT_TIMESTAMP "
                   + "WHERE id = ? AND type = 'FOUND'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, handedOverTo);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Marks FOUND items older than `days` (default 30) as UNCLAIMED if still AVAILABLE.
     */
    public List<Integer> findStaleAvailableFoundItemIds(int days) throws SQLException {
        String sql = "SELECT id FROM items WHERE type = 'FOUND' AND status = 'AVAILABLE' "
                   + "AND item_date < DATE_SUB(CURDATE(), INTERVAL ? DAY)";
        List<Integer> ids = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                }
            }
        }
        return ids;
    }

    public int archiveStaleFoundItems(int days) throws SQLException {
        String sql = "UPDATE items SET status = 'UNCLAIMED' "
                   + "WHERE type = 'FOUND' AND status = 'AVAILABLE' "
                   + "AND item_date < DATE_SUB(CURDATE(), INTERVAL ? DAY)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            return ps.executeUpdate();
        }
    }

    /**
     * Queries RETURNED and UNCLAIMED items for the History page with optional filters.
     * If userIdOrNull is non-null, restricts to items reported by or claimed by that student.
     */
    public List<Item> findHistoryItems(String status, String category, Date fromDate,
                                       Date toDate, String search, Integer userIdOrNull) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE i.status IN ('RETURNED', 'UNCLAIMED') ");
        List<Object> params = new ArrayList<>();

        if (userIdOrNull != null) {
            sql.append("AND (i.user_id = ? OR EXISTS (SELECT 1 FROM claims c WHERE c.found_item_id = i.id AND c.claimant_id = ?)) ");
            params.add(userIdOrNull);
            params.add(userIdOrNull);
        }
        if (status != null && !status.isEmpty()) {
            sql.append("AND i.status = ? ");
            params.add(status);
        }
        if (category != null && !category.isEmpty()) {
            sql.append("AND i.category = ? ");
            params.add(category);
        }
        if (fromDate != null) {
            sql.append("AND i.item_date >= ? ");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append("AND i.item_date <= ? ");
            params.add(toDate);
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (i.title LIKE ? OR i.description LIKE ? OR i.location LIKE ? OR COALESCE(i.handed_over_to, '') LIKE ?) ");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("ORDER BY COALESCE(i.returned_at, i.updated_at) DESC");
        return queryList(sql.toString(), ps -> bindParams(ps, params));
    }

    public Map<String, Integer> getDashboardCounts() throws SQLException {
        Map<String, Integer> counts = new HashMap<>();
        String itemSql = "SELECT "
                + "SUM(CASE WHEN type = 'LOST' THEN 1 ELSE 0 END) AS total_lost, "
                + "SUM(CASE WHEN type = 'FOUND' THEN 1 ELSE 0 END) AS total_found, "
                + "SUM(CASE WHEN type = 'FOUND' AND status = 'RETURNED' THEN 1 ELSE 0 END) AS total_returned, "
                + "SUM(CASE WHEN type = 'FOUND' AND status = 'UNCLAIMED' THEN 1 ELSE 0 END) AS total_unclaimed, "
                + "SUM(CASE WHEN type = 'FOUND' AND status = 'AVAILABLE' THEN 1 ELSE 0 END) AS total_available "
                + "FROM items";
        String claimSql = "SELECT "
                + "SUM(CASE WHEN status = 'APPROVED_PENDING_HANDOVER' THEN 1 ELSE 0 END) AS pending_handover, "
                + "SUM(CASE WHEN status = 'DISPUTED' THEN 1 ELSE 0 END) AS disputed_claims "
                + "FROM claims";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(itemSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    counts.put("lost", rs.getInt("total_lost"));
                    counts.put("found", rs.getInt("total_found"));
                    counts.put("returned", rs.getInt("total_returned"));
                    counts.put("unclaimed", rs.getInt("total_unclaimed"));
                    counts.put("available", rs.getInt("total_available"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(claimSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    counts.put("pendingClaims", rs.getInt("pending_handover"));
                    counts.put("disputedClaims", rs.getInt("disputed_claims"));
                }
            }
        }
        return counts;
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    private List<Item> queryList(String sql, StatementBinder binder) throws SQLException {
        List<Item> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private void bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object p = params.get(i);
            if (p instanceof Integer) {
                ps.setInt(i + 1, (Integer) p);
            } else if (p instanceof Date) {
                ps.setDate(i + 1, (Date) p);
            } else {
                ps.setString(i + 1, String.valueOf(p));
            }
        }
    }

    private Item mapRow(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setId(rs.getInt("id"));
        item.setUserId(rs.getInt("user_id"));
        item.setReporterName(rs.getString("reporter_name"));
        item.setReporterRollNo(rs.getString("reporter_roll_no"));
        item.setReporterEmail(rs.getString("reporter_email"));
        item.setType(rs.getString("type"));
        item.setTitle(rs.getString("title"));
        item.setCategory(rs.getString("category"));
        item.setDescription(rs.getString("description"));
        item.setLocation(rs.getString("location"));
        item.setItemDate(rs.getDate("item_date"));
        item.setKeptAt(rs.getString("kept_at"));
        item.setImagePath(rs.getString("image_path"));
        item.setStatus(rs.getString("status"));
        item.setHandedOverTo(rs.getString("handed_over_to"));
        item.setReturnedAt(rs.getTimestamp("returned_at"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        item.setUpdatedAt(rs.getTimestamp("updated_at"));
        return item;
    }
}
