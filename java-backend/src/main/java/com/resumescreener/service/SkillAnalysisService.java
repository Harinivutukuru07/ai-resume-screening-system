package com.resumescreener.service;

import com.resumescreener.model.AnalysisResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class SkillAnalysisService {
    private static final List<String> SKILLS = Arrays.asList(
            "python", "java", "javascript", "react", "node", "sql", "mysql", "mongodb",
            "machine learning", "deep learning", "nlp", "docker", "kubernetes", "aws",
            "azure", "git", "agile", "spring", "spring boot", "django", "flask",
            "marketing", "campaign", "content", "seo", "analytics", "communication"
    );

    public AnalysisResult analyze(String resumeText, String jobDescription) {
        String resume = resumeText == null ? "" : resumeText.toLowerCase(Locale.ROOT);
        String jd = jobDescription == null ? "" : jobDescription.toLowerCase(Locale.ROOT);

        List<String> requiredSkills = SKILLS.stream().filter(jd::contains).collect(Collectors.toList());
        List<String> matchedSkills = requiredSkills.stream().filter(resume::contains).collect(Collectors.toList());
        List<String> missingSkills = new ArrayList<>(requiredSkills);
        missingSkills.removeAll(matchedSkills);

        int keywordCoverage = requiredSkills.isEmpty()
                ? 50
                : (int) Math.round((matchedSkills.size() * 100.0) / requiredSkills.size());

        int experienceBoost = detectExperienceBoost(resume, jd);
        int score = clamp(keywordCoverage + experienceBoost, 0, 100);

        String fitLevel;
        String summary;
        if (score >= 80) {
            fitLevel = "high";
            summary = "Excellent match. Candidate aligns strongly with role expectations.";
        } else if (score >= 60) {
            fitLevel = "good";
            summary = "Good match. Profile covers many required skills with manageable gaps.";
        } else if (score >= 40) {
            fitLevel = "moderate";
            summary = "Moderate match. Candidate may require targeted upskilling.";
        } else {
            fitLevel = "low";
            summary = "Low match. Several core requirements are currently missing.";
        }

        List<String> recommendations = buildRecommendations(missingSkills);
        return new AnalysisResult(score, missingSkills, summary, matchedSkills, keywordCoverage, fitLevel, recommendations);
    }

    private int detectExperienceBoost(String resume, String jd) {
        List<String> experienceTokens = Arrays.asList("3+ years", "4+ years", "5+ years", "experienced", "senior", "lead");
        boolean jdWantsExperience = experienceTokens.stream().anyMatch(jd::contains);
        boolean resumeShowsExperience = experienceTokens.stream().anyMatch(resume::contains);
        if (jdWantsExperience && resumeShowsExperience) {
            return 8;
        }
        if (jdWantsExperience) {
            return -6;
        }
        return 0;
    }

    private List<String> buildRecommendations(List<String> missingSkills) {
        Set<String> recs = new LinkedHashSet<>();
        for (String skill : missingSkills) {
            recs.add("Improve proficiency in " + skill + ".");
            if (recs.size() >= 3) {
                break;
            }
        }
        if (recs.isEmpty()) {
            recs.add("Candidate profile is well aligned. Proceed to interview round.");
        }
        return new ArrayList<>(recs);
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
