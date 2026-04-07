package com.resumescreener.dao;

import com.resumescreener.model.AnalysisResult;
import com.resumescreener.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class AnalysisResultDao {
    public void save(AnalysisResult result) {
        String sql = "INSERT INTO analysis_results(score, keyword_coverage, fit_level, missing_skills, matched_skills, recommendations, summary) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, result.getScore());
            ps.setInt(2, result.getKeyword_coverage());
            ps.setString(3, result.getFit_level());
            ps.setString(4, String.join(",", result.getMissing_skills()));
            ps.setString(5, String.join(",", result.getMatched_skills()));
            ps.setString(6, String.join(" | ", result.getRecommendations()));
            ps.setString(7, result.getSummary());
            ps.executeUpdate();
        } catch (Exception ignored) {
            // Do not fail API response if DB save fails.
        }
    }
}
