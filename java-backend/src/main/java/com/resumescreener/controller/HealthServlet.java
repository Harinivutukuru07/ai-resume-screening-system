package com.resumescreener.controller;

import com.google.gson.Gson;
import com.resumescreener.util.DatabaseUtil;

import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class HealthServlet extends HttpServlet {
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        boolean dbConnected = false;
        String dbError = null;
        try (Connection ignored = DatabaseUtil.getConnection()) {
            dbConnected = true;
        } catch (Exception ex) {
            dbConnected = false;
            dbError = ex.getMessage();
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("status", "ok");
        payload.put("mysql", dbConnected ? "connected" : "not_connected");
        if (!dbConnected && dbError != null) {
            payload.put("mysql_error", dbError);
        }
        resp.getWriter().write(gson.toJson(payload));
    }
}
