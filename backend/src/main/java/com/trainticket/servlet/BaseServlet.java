package com.trainticket.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.TimeZone;

public abstract class BaseServlet extends HttpServlet {

    /** Route PATCH requests — HttpServlet doesn't have doPatch by default. */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("PATCH".equalsIgnoreCase(req.getMethod())) {
            doPatch(req, resp);
        } else {
            super.service(req, resp);
        }
    }

    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        writeError(resp, 405, "Method Not Allowed");
    }

    protected static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .setTimeZone(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));

    protected void writeJson(HttpServletResponse resp, Object data) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        MAPPER.writeValue(resp.getWriter(), data);
    }

    protected void writeJson(HttpServletResponse resp, int status, Object data) throws IOException {
        resp.setStatus(status);
        writeJson(resp, data);
    }

    protected void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        MAPPER.writeValue(resp.getWriter(), Map.of("error", message));
    }

    protected <T> T readBody(HttpServletRequest req, Class<T> type) throws IOException {
        return MAPPER.readValue(req.getReader(), type);
    }

    /** Returns path segment at position (0-based, after the servlet path). */
    protected String seg(HttpServletRequest req, int index) {
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) return null;
        String[] parts = path.split("/", -1);
        // parts[0] = "" (before leading /), parts[1] = first segment, etc.
        int i = index + 1;
        return (i < parts.length && !parts[i].isEmpty()) ? parts[i] : null;
    }

    /** Returns the full path info, normalized. */
    protected String pathInfo(HttpServletRequest req) {
        String p = req.getPathInfo();
        return p == null ? "/" : p;
    }

    protected boolean isRoot(HttpServletRequest req) {
        String p = req.getPathInfo();
        return p == null || p.isEmpty() || p.equals("/");
    }
}
