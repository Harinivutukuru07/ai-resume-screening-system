package com.resumescreener.model;

import java.util.List;

public class AnalysisResult {
    private int score;
    private List<String> missing_skills;
    private String summary;
    private List<String> matched_skills;
    private int keyword_coverage;
    private String fit_level;
    private List<String> recommendations;

    public AnalysisResult(int score,
                          List<String> missingSkills,
                          String summary,
                          List<String> matchedSkills,
                          int keywordCoverage,
                          String fitLevel,
                          List<String> recommendations) {
        this.score = score;
        this.missing_skills = missingSkills;
        this.summary = summary;
        this.matched_skills = matchedSkills;
        this.keyword_coverage = keywordCoverage;
        this.fit_level = fitLevel;
        this.recommendations = recommendations;
    }

    public int getScore() {
        return score;
    }

    public List<String> getMissing_skills() {
        return missing_skills;
    }

    public String getSummary() {
        return summary;
    }

    public List<String> getMatched_skills() {
        return matched_skills;
    }

    public int getKeyword_coverage() {
        return keyword_coverage;
    }

    public String getFit_level() {
        return fit_level;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }
}
