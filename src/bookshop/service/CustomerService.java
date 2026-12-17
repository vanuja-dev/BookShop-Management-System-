package bookshop.service;

import bookshop.dao.CustomerDAO;
import bookshop.model.Customer;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {

    private CustomerDAO customerDAO = new CustomerDAO();

    public void addCustomer(Customer customer) throws SQLException {
        if (customer.getCustomerName() == null || customer.getCustomerName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty.");
        }
        customerDAO.addCustomer(customer);
    }

    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.getAllCustomers();
    }

    public Customer getCustomerById(int customerId) throws SQLException {
        return customerDAO.getCustomerById(customerId);
    }

    public void updateCustomer(Customer customer) throws SQLException {
        Customer existing = customerDAO.getCustomerById(customer.getCustomerId());
        if (existing == null) {
            throw new IllegalArgumentException("Customer ID " + customer.getCustomerId() + " does not exist.");
        }
        customerDAO.updateCustomer(customer);
    }

    public void deleteCustomer(int customerId) throws SQLException {
        Customer existing = customerDAO.getCustomerById(customerId);
        if (existing == null) {
            throw new IllegalArgumentException("Customer ID " + customerId + " does not exist.");
        }
        customerDAO.deleteCustomer(customerId);
    }
}