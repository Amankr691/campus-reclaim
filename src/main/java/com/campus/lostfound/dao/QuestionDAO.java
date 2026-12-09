package com.campus.lostfound.dao;

import com.campus.lostfound.model.VerificationQuestion;
import com.campus.lostfound.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for verification_questions.
 */
public class QuestionDAO {

    public void insertQuestions(int itemId, List<VerificationQuestion> questions) throws SQLException {
        String sql = "INSERT INTO verification_questions (item_id, question_order, question_text, normalized_answer) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < questions.size(); i++) {
                VerificationQuestion q = questions.get(i);
                ps.setInt(1, itemId);
                ps.setInt(2, i + 1);
                ps.setString(3, q.getQuestionText());
                ps.setString(4, q.getNormalizedAnswer());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /**
     * Loads ONLY question metadata for the claimant UI. Answers are never selected or exposed.
     */
    public List<VerificationQuestion> findByItemIdForClaimant(int itemId) throws SQLException {
        String sql = "SELECT id, item_id, question_order, question_text "
                   + "FROM verification_questions WHERE item_id = ? ORDER BY question_order ASC";
        List<VerificationQuestion> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VerificationQuestion q = new VerificationQuestion();
                    q.setId(rs.getInt("id"));
                    q.setItemId(rs.getInt("item_id"));
                    q.setQuestionOrder(rs.getInt("question_order"));
                    q.setQuestionText(rs.getString("question_text"));
                    list.add(q);
                }
            }
        }
        return list;
    }

    /**
     * Loads questions WITH normalized answers. Strictly for VerificationService and Admin review.
     */
    public List<VerificationQuestion> findByItemIdWithAnswers(int itemId) throws SQLException {
        String sql = "SELECT id, item_id, question_order, question_text, normalized_answer, created_at "
                   + "FROM verification_questions WHERE item_id = ? ORDER BY question_order ASC";
        List<VerificationQuestion> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VerificationQuestion q = new VerificationQuestion();
                    q.setId(rs.getInt("id"));
                    q.setItemId(rs.getInt("item_id"));
                    q.setQuestionOrder(rs.getInt("question_order"));
                    q.setQuestionText(rs.getString("question_text"));
                    q.setNormalizedAnswer(rs.getString("normalized_answer"));
                    q.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(q);
                }
            }
        }
        return list;
    }
}
