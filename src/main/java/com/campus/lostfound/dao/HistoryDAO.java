package com.campus.lostfound.dao;

import com.campus.lostfound.model.ItemHistory;
import com.campus.lostfound.model.MatchResult;
import com.campus.lostfound.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for audit_log and match_cache tables.
 */
public class HistoryDAO {

    public void logAction(Integer itemId, Integer claimId, Integer actorId, String action, String details)
            throws SQLException {
        String sql = "INSERT INTO audit_log (item_id, claim_id, actor_id, action, details) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setNullableInt(ps, 1, itemId);
            setNullableInt(ps, 2, claimId);
            setNullableInt(ps, 3, actorId);
            ps.setString(4, action);
            ps.setString(5, details);
            ps.executeUpdate();
        }
    }

    /**
     * Queries audit log entries. If userIdOrNull is non-null, filters to actions by or involving that student.
     */
    public List<ItemHistory> findAuditLogs(Integer userIdOrNull, String search, Date fromDate, Date toDate)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT al.id, al.item_id, i.title AS item_title, i.type AS item_type, i.status AS item_status, "
              + "al.claim_id, al.actor_id, u.name AS actor_name, al.action, al.details, al.created_at "
              + "FROM audit_log al "
              + "LEFT JOIN items i ON al.item_id = i.id "
              + "LEFT JOIN users u ON al.actor_id = u.id "
              + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (userIdOrNull != null) {
            sql.append("AND (al.actor_id = ? OR i.user_id = ? OR EXISTS (SELECT 1 FROM claims c WHERE c.id = al.claim_id AND c.claimant_id = ?)) ");
            params.add(userIdOrNull);
            params.add(userIdOrNull);
            params.add(userIdOrNull);
        }
        if (fromDate != null) {
            sql.append("AND DATE(al.created_at) >= ? ");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append("AND DATE(al.created_at) <= ? ");
            params.add(toDate);
        }
        if (search != null && !search.trim().isEmpty()) {
            sql.append("AND (al.action LIKE ? OR COALESCE(al.details, '') LIKE ? OR COALESCE(i.title, '') LIKE ?) ");
            String like = "%" + search.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("ORDER BY al.created_at DESC LIMIT 200");

        List<ItemHistory> logs = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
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
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemHistory h = new ItemHistory();
                    h.setId(rs.getInt("id"));
                    int itemId = rs.getInt("item_id");
                    h.setItemId(rs.wasNull() ? null : itemId);
                    h.setItemTitle(rs.getString("item_title"));
                    h.setItemType(rs.getString("item_type"));
                    h.setItemStatus(rs.getString("item_status"));
                    int claimId = rs.getInt("claim_id");
                    h.setClaimId(rs.wasNull() ? null : claimId);
                    int actorId = rs.getInt("actor_id");
                    h.setActorId(rs.wasNull() ? null : actorId);
                    h.setActorName(rs.getString("actor_name"));
                    h.setAction(rs.getString("action"));
                    h.setDetails(rs.getString("details"));
                    h.setCreatedAt(rs.getTimestamp("created_at"));
                    logs.add(h);
                }
            }
        }
        return logs;
    }

    public void upsertMatchCache(MatchResult mr) throws SQLException {
        String sql = "INSERT INTO match_cache (lost_item_id, found_item_id, total_score, category_score, "
                   + "location_score, text_score, date_score, explanation) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE total_score = VALUES(total_score), "
                   + "category_score = VALUES(category_score), location_score = VALUES(location_score), "
                   + "text_score = VALUES(text_score), date_score = VALUES(date_score), "
                   + "explanation = VALUES(explanation), computed_at = CURRENT_TIMESTAMP";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mr.getLostItemId());
            ps.setInt(2, mr.getFoundItemId());
            ps.setInt(3, mr.getTotalScore());
            ps.setInt(4, mr.getCategoryScore());
            ps.setInt(5, mr.getLocationScore());
            ps.setInt(6, mr.getTextScore());
            ps.setInt(7, mr.getDateScore());
            ps.setString(8, mr.getExplanation());
            ps.executeUpdate();
        }
    }

    public void deleteMatchesForItem(int itemId) throws SQLException {
        String sql = "DELETE FROM match_cache WHERE lost_item_id = ? OR found_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value != null) {
            ps.setInt(index, value);
        } else {
            ps.setNull(index, Types.INTEGER);
        }
    }
}
