package com.example;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.regex.Pattern;

/**
 * Servlet to handle user registration form submissions
 * Replaces the missing action_page.php functionality
 */
@WebServlet(name = "RegistrationServlet", urlPatterns = {"/register"})
public class RegistrationServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    
    // Mobile number validation pattern (10 digits)
    private static final Pattern MOBILE_PATTERN = 
        Pattern.compile("^[0-9]{10}$");
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        
        // Retrieve form parameters
        String fullName = sanitize(request.getParameter("uname"));
        String mobile = sanitize(request.getParameter("mobile"));
        String email = sanitize(request.getParameter("email"));
        String password = request.getParameter("psw");
        String confirmPassword = request.getParameter("psw-repeat");
        
        PrintWriter out = response.getWriter();
        
        try {
            // Validation
            StringBuilder errors = new StringBuilder();
            
            if (fullName == null || fullName.trim().isEmpty()) {
                errors.append("Full Name is required.<br>");
            }
            
            if (mobile == null || !MOBILE_PATTERN.matcher(mobile).matches()) {
                errors.append("Valid 10-digit Mobile Number is required.<br>");
            }
            
            if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
                errors.append("Valid Email is required.<br>");
            }
            
            if (password == null || password.length() < 8) {
                errors.append("Password must be at least 8 characters long.<br>");
            }
            
            if (password != null && !password.equals(confirmPassword)) {
                errors.append("Passwords do not match.<br>");
            }
            
            // Generate response HTML
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Registration Result</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 50px; background-color: #f4f4f4; }");
            out.println(".container { background: white; padding: 30px; border-radius: 10px; max-width: 600px; margin: auto; box-shadow: 0 0 10px rgba(0,0,0,0.1); }");
            out.println(".success { color: #28a745; }");
            out.println(".error { color: #dc3545; background: #f8d7da; padding: 15px; border-radius: 5px; border: 1px solid #f5c6cb; }");
            out.println(".info { margin: 15px 0; padding: 10px; background: #e9ecef; border-radius: 5px; }");
            out.println("h1 { color: #333; }");
            out.println("a { display: inline-block; margin-top: 20px; padding: 10px 20px; background: #007bff; color: white; text-decoration: none; border-radius: 5px; }");
            out.println("a:hover { background: #0056b3; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");
            
            if (errors.length() > 0) {
                // Display validation errors
                out.println("<h1>Registration Failed</h1>");
                out.println("<div class='error'>");
                out.println("<strong>Please correct the following errors:</strong><br><br>");
                out.println(errors.toString());
                out.println("</div>");
                out.println("<a href='javascript:history.back()'>Go Back</a>");
            } else {
                // Display success message
                out.println("<h1 class='success'>✓ Registration Successful!</h1>");
                out.println("<div class='info'>");
                out.println("<strong>Registration Details:</strong><br><br>");
                out.println("<strong>Full Name:</strong> " + escapeHtml(fullName) + "<br>");
                out.println("<strong>Mobile:</strong> " + escapeHtml(mobile) + "<br>");
                out.println("<strong>Email:</strong> " + escapeHtml(email) + "<br>");
                out.println("</div>");
                out.println("<p><em>Note: In a production environment, this data would be stored in a database.</em></p>");
                out.println("<a href='index.jsp'>Register Another User</a>");
            }
            
            out.println("</div>");
            out.println("</body>");
            out.println("</html>");
            
        } finally {
            out.close();
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Error</title></head>");
        out.println("<body>");
        out.println("<h1>Method Not Allowed</h1>");
        out.println("<p>Please use the registration form to submit data.</p>");
        out.println("<a href='index.jsp'>Go to Registration Form</a>");
        out.println("</body></html>");
    }
    
    /**
     * Sanitize input to prevent XSS attacks
     */
    private String sanitize(String input) {
        if (input == null) return null;
        return input.trim().replaceAll("[<>\"']", "");
    }
    
    /**
     * Escape HTML special characters
     */
    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
}
