package bookshop.service;

import bookshop.dao.SupplierDAO;
import bookshop.model.Supplier;

import java.sql.SQLException;
import java.util.List;

public class SupplierService {

    private SupplierDAO supplierDAO = new SupplierDAO();

    public void addSupplier(Supplier supplier) throws SQLException {
        if (supplier.getSupplierName() == null || supplier.getSupplierName().trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier name cannot be empty.");
        }
        supplierDAO.addSupplier(supplier);
    }

    public List<Supplier> getAllSuppliers() throws SQLException {
        return supplierDAO.getAllSuppliers();
    }

    public Supplier getSupplierById(int supplierId) throws SQLException {
        return supplierDAO.getSupplierById(supplierId);
    }

    public void updateSupplier(Supplier supplier) throws SQLException {
        Supplier existing = supplierDAO.getSupplierById(supplier.getSupplierId());
        if (existing == null) {
            throw new IllegalArgumentException("Supplier ID " + supplier.getSupplierId() + " does not exist.");
        }
        supplierDAO.updateSupplier(supplier);
    }

    public void deleteSupplier(int supplierId) throws SQLException {
        Supplier existing = supplierDAO.getSupplierById(supplierId);
        if (existing == null) {
            throw new IllegalArgumentException("Supplier ID " + supplierId + " does not exist.");
        }
        supplierDAO.deleteSupplier(supplierId);
    }
}