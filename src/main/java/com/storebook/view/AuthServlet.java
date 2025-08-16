package com.storebook.view;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.storebook.model.Customer;
import com.storebook.model.Account;
import com.storebook.model.Address;
import com.storebook.controller.CustomerDAO;
import com.storebook.controller.AccountDAO;
import com.storebook.controller.AddressDAO;

@WebServlet({"/", "/register", "/login", "/logout", "/register-user", "/login-user", "/dashboard"})
public class AuthServlet extends HttpServlet {
    private  static final long serialVersionUID = 1L;

    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;
    private AddressDAO addressDAO;

    public void init() {
        customerDAO = new CustomerDAO();
        accountDAO = new AccountDAO();
        addressDAO = new AddressDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getServletPath();

        switch (action) {
            case "/register":
                showRegisterForm(request, response);
                break;
            case "/login":
                showLoginForm(request, response);
                break;
            case "/logout":
                logoutUser(request, response);
                break;
            case "/dashboard":
                showDashboard(request, response);
                break;
            default:
                response.sendRedirect("/login");
                break;
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getServletPath();

        try {
            switch (action) {
                case "/register-user":
                    registerUser(request, response);
                    break;
                case "/login-user":
                    loginUser(request, response);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                            "Method not allowed for this action: " + action);
                    break;
            }
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            response.sendRedirect("login");
            return;
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher("dashboard.jsp");
        dispatcher.forward(request, response);
    }

    private void showRegisterForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("account") != null) {
            response.sendRedirect("dashboard");
            return;
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher("register.jsp");
        dispatcher.forward(request, response);
    }

    private void showLoginForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("account") != null) {
            response.sendRedirect("dashboard");
            return;
        }
        RequestDispatcher dispatcher = request.getRequestDispatcher("login.jsp");
        dispatcher.forward(request, response);
    }

    private void logoutUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect("login");
    }

    private void registerUser(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException {

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String dobStr = request.getParameter("dob");

        String houseNo = request.getParameter("houseNo");
        String street = request.getParameter("street");
        String commune = request.getParameter("commune");
        String district = request.getParameter("district");
        String province = request.getParameter("province");

        // Validation
        if (isNullOrEmpty(fullName) || isNullOrEmpty(email) ||
                isNullOrEmpty(username) || isNullOrEmpty(password)) {

            request.setAttribute("error", "Please fill in all required fields!");
            preserveFormData(request, fullName, email, phone, username, dobStr,
                    houseNo, street, commune, district, province);
            RequestDispatcher dispatcher = request.getRequestDispatcher("register.jsp");
            dispatcher.forward(request, response);
            return;
        }

        // Check if email or username already exists
        if (customerDAO.emailExists(email)) {
            request.setAttribute("error", "Email already exists!");
            preserveFormData(request, fullName, email, phone, username, dobStr,
                    houseNo, street, commune, district, province);
            RequestDispatcher dispatcher = request.getRequestDispatcher("register.jsp");
            dispatcher.forward(request, response);
            return;
        }

        if (accountDAO.usernameExists(username)) {
            request.setAttribute("error", "Username already exists!");
            preserveFormData(request, fullName, email, phone, username, dobStr,
                    houseNo, street, commune, district, province);
            RequestDispatcher dispatcher = request.getRequestDispatcher("register.jsp");
            dispatcher.forward(request, response);
            return;
        }

        try {
            // Create customer
            LocalDate dob = null;
            if (!isNullOrEmpty(dobStr)) {
                dob = LocalDate.parse(dobStr);
            }

            Customer customer = new Customer(fullName, dob, phone, email, null);
            customerDAO.insert(customer);
            customer = customerDAO.findByEmail(email);

            // Create account
            Account account = new Account(customer.getId(), username, password);
            accountDAO.insert(account);
            account = accountDAO.findByCustomerId(customer.getId());

            // Create address if provided
            if (!isNullOrEmpty(houseNo) && !isNullOrEmpty(street) &&
                    !isNullOrEmpty(commune) && !isNullOrEmpty(district) &&
                    !isNullOrEmpty(province)) {

                Address address = new Address(account.getId(), houseNo, street,
                        commune, district, province, true);
                addressDAO.insert(address);
            }

            request.setAttribute("message", "Registration successful! Please log in.");
            RequestDispatcher dispatcher = request.getRequestDispatcher("login.jsp");
            dispatcher.forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Database error occurred", e);
        }
    }

    private void loginUser(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (isNullOrEmpty(username) || isNullOrEmpty(password)) {
            request.setAttribute("error", "Please enter both username and password!");
            request.setAttribute("username", username);
            RequestDispatcher dispatcher = request.getRequestDispatcher("login.jsp");
            dispatcher.forward(request, response);
            return;
        }

        Account account = accountDAO.login(username, password);
        if (account != null) {
            Customer customer = customerDAO.findById(account.getCustomerId());

            HttpSession session = request.getSession();
            session.setAttribute("account", account);
            session.setAttribute("customer", customer);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes

            response.sendRedirect("dashboard");
        } else {
            request.setAttribute("error", "Username or Password is incorrect!");
            request.setAttribute("username", username);
            RequestDispatcher dispatcher = request.getRequestDispatcher("login.jsp");
            dispatcher.forward(request, response);
        }
    }

    private boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    private void preserveFormData(HttpServletRequest request, String fullName, String email,
                                  String phone, String username, String dob,
                                  String houseNo, String street, String commune,
                                  String district, String province) {
        request.setAttribute("fullName", fullName);
        request.setAttribute("email", email);
        request.setAttribute("phone", phone);
        request.setAttribute("username", username);
        request.setAttribute("dob", dob);
        request.setAttribute("houseNo", houseNo);
        request.setAttribute("street", street);
        request.setAttribute("commune", commune);
        request.setAttribute("district", district);
        request.setAttribute("province", province);
    }

}
