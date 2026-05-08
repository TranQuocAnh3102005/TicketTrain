package com.trainticket.servlet;

import com.trainticket.factory.ServiceFactory;
import com.trainticket.service.TaiKhoanService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/auth/*")
public class AuthServlet extends BaseServlet {
    private final TaiKhoanService service;

    public AuthServlet(ServiceFactory sf) { this.service = sf.getTaiKhoanService(); }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = pathInfo(req);
        if (path.equals("/login")) {
            @SuppressWarnings("unchecked")
            Map<String, String> body = readBody(req, Map.class);
            String email = body.get("email"), password = body.get("password");
            if (email == null || password == null) {
                writeError(resp, 400, "email and password required"); return;
            }
            service.findByEmailAndPassword(email, password).ifPresentOrElse(
                tk -> { try { writeJson(resp, tk); } catch (IOException e) { throw new RuntimeException(e); } },
                () -> { try { writeError(resp, 401, "Invalid credentials"); } catch (IOException e) { throw new RuntimeException(e); } }
            );
        } else {
            writeError(resp, 404, "Not found");
        }
    }
}
