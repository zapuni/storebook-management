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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import com.storebook.controller.BookDAO;
import com.storebook.controller.OrderDAO;
import com.storebook.controller.AddressDAO;
import com.storebook.model.Book;
import com.storebook.model.Order;
import com.storebook.model.OrderList;
import com.storebook.model.Account;
import com.storebook.model.Customer;
import com.storebook.model.Address;

@WebServlet({"/cart", "/add-to-cart", "/remove-from-cart", "/checkout", "/create-order", "/my-orders"})
public class OrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private BookDAO bookDAO;
    private OrderDAO orderDAO;
    private AddressDAO addressDAO;

    public void init() {
        bookDAO = new BookDAO();
        orderDAO = new OrderDAO();
        addressDAO = new AddressDAO();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Check authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("account") == null) {
            response.sendRedirect("login");
            return;
        }

        String action = request.getServletPath();

        try {
            switch (action) {
                case "/cart":
                    showCart(request, response);
                    break;
                case "/checkout":
                    showCheckout(request, response);
                    break;
                case "/my-orders":
                    showMyOrders(request, response);
                    break;
                default:
                    response.sendRedirect("books");
                    break;
            }
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getServletPath();

        try {
            switch (action) {
                case "/add-to-cart":
                    addToCart(request, response);
                    break;
                case "/remove-from-cart":
                    removeFromCart(request, response);
                    break;
                case "/create-order":
                    createOrder(request, response);
                    break;
                case "/my-orders":
                    showMyOrders(request, response);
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

    @SuppressWarnings("unchecked")
    private void addToCart(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {

        String bookId = request.getParameter("bookId");
        int quantity = Integer.parseInt(request.getParameter("quantity"));

        HttpSession session = request.getSession();
        Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");

        if (cart == null) {
            cart = new HashMap<>();
        }

        cart.put(bookId, cart.getOrDefault(bookId, 0) + quantity);
        session.setAttribute("cart", cart);

        response.sendRedirect("books");
    }

    @SuppressWarnings("unchecked")
    private void removeFromCart(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String bookId = request.getParameter("bookId");

        HttpSession session = request.getSession();
        Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");

        if (cart != null) {
            cart.remove(bookId);
            session.setAttribute("cart", cart);
        }

        response.sendRedirect("cart");
    }

    @SuppressWarnings("unchecked")
    private void showCart(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        HttpSession session = request.getSession();
        Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");

        List<OrderList> cartItems = new ArrayList<>();
        double totalAmount = 0;

        if (cart != null && !cart.isEmpty()) {
            for (Map.Entry<String, Integer> entry : cart.entrySet()) {
                String bookId = entry.getKey();
                int quantity = entry.getValue();

                Book book = bookDAO.findById(bookId);
                if (book != null) {
                    OrderList item = new OrderList();
                    item.setBookId(bookId);
                    item.setQuantity(quantity);
                    item.setSubtotal(book.getPrice() * quantity);
                    item.setBook(book);

                    cartItems.add(item);
                    totalAmount += item.getSubtotal();
                }
            }
        }

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("totalAmount", totalAmount);
        RequestDispatcher dispatcher = request.getRequestDispatcher("cart.jsp");
        dispatcher.forward(request, response);
    }

    @SuppressWarnings("unchecked")
    private void showCheckout(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        HttpSession session = request.getSession();
        Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            response.sendRedirect("cart");
            return;
        }

        Account account = (Account) session.getAttribute("account");
        List<Address> addresses = addressDAO.findByAccountId(account.getId());

        // Calculate order summary
        List<OrderList> OrderLists = new ArrayList<>();
        double totalAmount = 0;

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String bookId = entry.getKey();
            int quantity = entry.getValue();

            Book book = bookDAO.findById(bookId);
            if (book != null) {
                OrderList item = new OrderList();
                item.setBookId(bookId);
                item.setQuantity(quantity);
                item.setSubtotal(book.getPrice() * quantity);
                item.setBook(book);

                OrderLists.add(item);
                totalAmount += item.getSubtotal();
            }
        }

        request.setAttribute("addresses", addresses);
        request.setAttribute("orderItems", OrderLists);
        request.setAttribute("totalAmount", totalAmount);
        RequestDispatcher dispatcher = request.getRequestDispatcher("checkout.jsp");
        dispatcher.forward(request, response);
    }

    @SuppressWarnings("unchecked")
    private void createOrder(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        HttpSession session = request.getSession();
        Map<String, Integer> cart = (Map<String, Integer>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            response.sendRedirect("cart");
            return;
        }

        String addressId = request.getParameter("addressId");
        String note = request.getParameter("note");

        if (addressId == null || addressId.trim().isEmpty()) {
            request.setAttribute("error", "Please select a delivery address.");
            showCheckout(request, response);
            return;
        }

        Customer customer = (Customer) session.getAttribute("customer");

        // Calculate order items and total
        List<OrderList> OrderLists = new ArrayList<>();
        double totalAmount = 0;

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            String bookId = entry.getKey();
            int quantity = entry.getValue();

            Book book = bookDAO.findById(bookId);
            if (book != null) {
                OrderList item = new OrderList(null, bookId, quantity, book.getPrice() * quantity);
                OrderLists.add(item);
                totalAmount += item.getSubtotal();
            }
        }

        // Create order
        Order order = new Order(customer.getId(), addressId, "CREATED", totalAmount, note);

        boolean success = orderDAO.createOrder(order, OrderLists);

        if (success) {
            // Clear cart
            session.removeAttribute("cart");
            session.setAttribute("message", "Order placed successfully!");
            response.sendRedirect("my-orders");
        } else {
            request.setAttribute("error", "An error occurred while placing the order!");
            showCheckout(request, response);
        }
    }

    private void showMyOrders(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {

        HttpSession session = request.getSession();
        Customer customer = (Customer) session.getAttribute("customer");

        // Check for success message from session
        String message = (String) session.getAttribute("message");
        if (message != null) {
            request.setAttribute("message", message);
            session.removeAttribute("message"); // Remove after use
        }

        List<Order> orders = orderDAO.findByCustomerId(customer.getId());

        request.setAttribute("orders", orders);
        RequestDispatcher dispatcher = request.getRequestDispatcher("order-list.jsp");
        dispatcher.forward(request, response);
    }
}
