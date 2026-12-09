package com.campus.lostfound.dao;

import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.ClaimAnswer;
import com.campus.lostfound.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for claims and claim_answers.
 */
public class ClaimDAO {

    private static final String BASE_SELECT =
            "SELECT c.id, c.found_item_id, c.lost_item_id, c.claimant_id, "
          + "u.name AS claimant_name, u.roll_no AS claimant_roll_no, u.email AS claimant_email, u.phone AS claimant_phone, "
          + "fi.title AS found_item_title, fi.category AS found_item_category, fi.location AS found_item_location, "
          + "fi.kept_at AS found_item_kept_at, fi.status AS found_item_status, "
          + "c.attempt_number, c.status, c.verification_score, c.correct_count, c.total_questions, "
          + "c.admin_remark, c.reviewed_by, r.name AS reviewer_name, c.reviewed_at, c.created_at, c.updated_at "
          + "FROM claims c "
          + "JOIN users u ON c.claimant_id = u.id "
          + "JOIN items fi ON c.found_item_id = fi.id "
          + "LEFT JOIN users r ON c.reviewed_by = r.id ";

    public int countAttemptsByUserAndItem(int foundItemId, int claimantId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM claims WHERE found_item_id = ? AND claimant_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foundItemId);
            ps.setInt(2, claimantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countDistinctClaimantsForItem(int foundItemId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT claimant_id) FROM claims WHERE found_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foundItemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int createClaimWithAnswers(Claim claim, List<ClaimAnswer> answers) throws SQLException {
        String insertClaimSql =
                "INSERT INTO claims (found_item_id, lost_item_id, claimant_id, attempt_number, status, "
              + "verification_score, correct_count, total_questions) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String insertAnswerSql =
                "INSERT INTO claim_answers (claim_id, question_id, submitted_answer, normalized_submitted_answer, "
              + "match_type, is_correct, edit_distance) VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);
            int claimId;
            try (PreparedStatement ps = conn.prepareStatement(insertClaimSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, claim.getFoundItemId());
                if (claim.getLostItemId() != null) {
                    ps.setInt(2, claim.getLostItemId());
                } else {
                    ps.setNull(2, Types.INTEGER);
                }
                ps.setInt(3, claim.getClaimantId());
                ps.setInt(4, claim.getAttemptNumber());
                ps.setString(5, claim.getStatus());
                ps.setDouble(6, claim.getVerificationScore());
                ps.setInt(7, claim.getCorrectCount());
                ps.setInt(8, claim.getTotalQuestions());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Failed to retrieve generated claim id.");
                    }
                    claimId = keys.getInt(1);
                    claim.setId(claimId);
                }
            }

            try (PreparedStatement psAns = conn.prepareStatement(insertAnswerSql)) {
                for (ClaimAnswer ans : answers) {
                    psAns.setInt(1, claimId);
                    psAns.setInt(2, ans.getQuestionId());
                    psAns.setString(3, ans.getSubmittedAnswer());
                    psAns.setString(4, ans.getNormalizedSubmittedAnswer());
                    psAns.setString(5, ans.getMatchType());
                    psAns.setBoolean(6, ans.isCorrect());
                    psAns.setInt(7, ans.getEditDistance());
                    psAns.addBatch();
                }
                psAns.executeBatch();
            }

            conn.commit();
            return claimId;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }

    public List<Claim> findByClaimantId(int claimantId) throws SQLException {
        String sql = BASE_SELECT + "WHERE c.claimant_id = ? ORDER BY c.created_at DESC";
        return queryClaims(sql, claimantId);
    }

    public List<Claim> findByFoundItemId(int foundItemId) throws SQLException {
        String sql = BASE_SELECT + "WHERE c.found_item_id = ? ORDER BY c.created_at DESC";
        return queryClaims(sql, foundItemId);
    }

    public List<Claim> findDisputedAndReviewClaims() throws SQLException {
        String sql = BASE_SELECT
                   + "WHERE c.status = 'DISPUTED' OR (fi.status = 'UNDER_REVIEW' AND c.status IN ('APPROVED_PENDING_HANDOVER', 'DISPUTED')) "
                   + "ORDER BY c.created_at DESC";
        List<Claim> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapClaimRow(rs));
            }
        }
        return list;
    }

    public Claim findByIdWithAnswers(int claimId) throws SQLException {
        String sql = BASE_SELECT + "WHERE c.id = ?";
        Claim claim = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    claim = mapClaimRow(rs);
                }
            }
        }
        if (claim != null) {
            claim.setAnswers(findAnswersByClaimId(claimId));
        }
        return claim;
    }

    public List<ClaimAnswer> findAnswersByClaimId(int claimId) throws SQLException {
        String sql = "SELECT ca.id, ca.claim_id, ca.question_id, vq.question_text, vq.normalized_answer, "
                   + "ca.submitted_answer, ca.normalized_submitted_answer, ca.match_type, ca.is_correct, ca.edit_distance "
                   + "FROM claim_answers ca "
                   + "JOIN verification_questions vq ON ca.question_id = vq.id "
                   + "WHERE ca.claim_id = ? ORDER BY vq.question_order ASC";
        List<ClaimAnswer> answers = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClaimAnswer a = new ClaimAnswer();
                    a.setId(rs.getInt("id"));
                    a.setClaimId(rs.getInt("claim_id"));
                    a.setQuestionId(rs.getInt("question_id"));
                    a.setQuestionText(rs.getString("question_text"));
                    a.setExpectedNormalizedAnswer(rs.getString("normalized_answer"));
                    a.setSubmittedAnswer(rs.getString("submitted_answer"));
                    a.setNormalizedSubmittedAnswer(rs.getString("normalized_submitted_answer"));
                    a.setMatchType(rs.getString("match_type"));
                    a.setCorrect(rs.getBoolean("is_correct"));
                    a.setEditDistance(rs.getInt("edit_distance"));
                    answers.add(a);
                }
            }
        }
        return answers;
    }

    public boolean updateAdminReview(int claimId, String newStatus, String remark, int adminId) throws SQLException {
        String sql = "UPDATE claims SET status = ?, admin_remark = ?, reviewed_by = ?, reviewed_at = CURRENT_TIMESTAMP "
                   + "WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, remark);
            ps.setInt(3, adminId);
            ps.setInt(4, claimId);
            return ps.executeUpdate() > 0;
        }
    }

    public void markCompletedForFoundItem(int foundItemId) throws SQLException {
        String sql = "UPDATE claims SET status = 'COMPLETED' "
                   + "WHERE found_item_id = ? AND status IN ('APPROVED_PENDING_HANDOVER', 'APPROVED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foundItemId);
            ps.executeUpdate();
        }
    }

    public int countActiveClaimsForFoundItem(int foundItemId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM claims WHERE found_item_id = ? "
                   + "AND status IN ('APPROVED_PENDING_HANDOVER', 'DISPUTED', 'APPROVED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, foundItemId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private List<Claim> queryClaims(String sql, int idParam) throws SQLException {
        List<Claim> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idParam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapClaimRow(rs));
                }
            }
        }
        return list;
    }

    private Claim mapClaimRow(ResultSet rs) throws SQLException {
        Claim c = new Claim();
        c.setId(rs.getInt("id"));
        c.setFoundItemId(rs.getInt("found_item_id"));
        int lostId = rs.getInt("lost_item_id");
        c.setLostItemId(rs.wasNull() ? null : lostId);
        c.setClaimantId(rs.getInt("claimant_id"));
        c.setClaimantName(rs.getString("claimant_name"));
        c.setClaimantRollNo(rs.getString("claimant_roll_no"));
        c.setClaimantEmail(rs.getString("claimant_email"));
        c.setClaimantPhone(rs.getString("claimant_phone"));
        c.setFoundItemTitle(rs.getString("found_item_title"));
        c.setFoundItemCategory(rs.getString("found_item_category"));
        c.setFoundItemLocation(rs.getString("found_item_location"));
        c.setFoundItemKeptAt(rs.getString("found_item_kept_at"));
        c.setFoundItemStatus(rs.getString("found_item_status"));
        c.setAttemptNumber(rs.getInt("attempt_number"));
        c.setStatus(rs.getString("status"));
        c.setVerificationScore(rs.getDouble("verification_score"));
        c.setCorrectCount(rs.getInt("correct_count"));
        c.setTotalQuestions(rs.getInt("total_questions"));
        c.setAdminRemark(rs.getString("admin_remark"));
        int revBy = rs.getInt("reviewed_by");
        c.setReviewedBy(rs.wasNull() ? null : revBy);
        c.setReviewerName(rs.getString("reviewer_name"));
        c.setReviewedAt(rs.getTimestamp("reviewed_at"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));
        return c;
    }
}
