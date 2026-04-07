package com.resumescreener.controller;

import com.google.gson.Gson;
import com.resumescreener.dao.AnalysisResultDao;
import com.resumescreener.model.AnalysisResult;
import com.resumescreener.service.PdfTextExtractor;
import com.resumescreener.service.SkillAnalysisService;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@MultipartConfig(maxFileSize = 10 * 1024 * 1024)
public class AnalyzeServlet extends HttpServlet {
    private final SkillAnalysisService analysisService = new SkillAnalysisService();
    private final AnalysisResultDao dao = new AnalysisResultDao();
    private final Gson gson = new Gson();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        applyCors(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        applyCors(resp);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            Part resumePart = req.getPart("resume");
            String jobDescription = req.getParameter("jobDescription");

            if (resumePart == null || jobDescription == null || jobDescription.trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Missing input\"}");
                return;
            }

            String resumeText = PdfTextExtractor.extract(resumePart.getInputStream());
            AnalysisResult result = analysisService.analyze(resumeText, jobDescription);
            dao.save(result);

            resp.getWriter().write(gson.toJson(result));
        } catch (ServletException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid multipart request\"}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, String> err = new HashMap<>();
            err.put("error", e.getMessage() == null ? "Server error" : e.getMessage());
            resp.getWriter().write(gson.toJson(err));
        }
    }

    private void applyCors(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "http://localhost:3000");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }
}
