
package com.nhom.cinema.view;

import com.nhom.cinema.model.Product;
import com.nhom.cinema.dao.ProductDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductPanel extends JPanel {

    private final ProductDAO dao = new ProductDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtName;
    private JTextField txtPrice;
    private JTextField txtStock;
    private JTextField txtSearch;

    private int selectedId = -1;

    public ProductPanel() {

        setLayout(new BorderLayout(10, 10));

        // Tìm kiếm
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchPanel.add(new JLabel("Tìm sản phẩm:"));

        txtSearch = new JTextField(20);
        searchPanel.add(txtSearch);

        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnRefresh = new JButton("Làm mới");

        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        add(searchPanel, BorderLayout.NORTH);

        // Bảng sản phẩm
        String[] columns = {
            "Mã sản phẩm",
            "Tên sản phẩm",
            "Giá bán",
            "Tồn kho"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);

        // Form nhập liệu
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));

        formPanel.setBorder(
            BorderFactory.createTitledBorder("Thông tin sản phẩm")
        );

        txtName = new JTextField();
        txtPrice = new JTextField();
        txtStock = new JTextField();

        formPanel.add(new JLabel("Tên sản phẩm:"));
        formPanel.add(txtName);

        formPanel.add(new JLabel("Giá bán (VNĐ):"));
        formPanel.add(txtPrice);

        formPanel.add(new JLabel("Số lượng tồn:"));
        formPanel.add(txtStock);

        // Các nút chức năng
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnClear = new JButton("Xóa trắng");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Bố cục chính
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Sự kiện nút
        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearForm());

        btnSearch.addActionListener(e -> searchProducts());
        txtSearch.addActionListener(e -> searchProducts());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            clearForm();
            loadProducts();
        });

        // Chọn dòng trong bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        loadProducts();
    }

    // Tải danh sách sản phẩm
    private void loadProducts() {

        try {
            displayProducts(dao.getAll());
        } catch (SQLException e) {
            showError("Lỗi tải sản phẩm: " + e.getMessage());
        }
    }

    // Hiển thị dữ liệu lên bảng
    private void displayProducts(List<Product> products) {

        tableModel.setRowCount(0);

        for (Product p : products) {

            tableModel.addRow(new Object[]{
                p.getId(),
                p.getName(),
                p.getPrice(),
                p.getStock()
            });
        }

        selectedId = -1;
    }

    // Tìm kiếm sản phẩm
    private void searchProducts() {

        try {

            List<Product> products =
                dao.search(txtSearch.getText().trim());

            displayProducts(products);
            clearForm();

            if (products.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Không tìm thấy sản phẩm!"
                );
            }

        } catch (SQLException e) {
            showError("Lỗi tìm kiếm: " + e.getMessage());
        }
    }

    // Lấy dữ liệu từ form
    private Product readForm() {

        String name = txtName.getText().trim();
        String priceText = txtPrice.getText().trim();
        String stockText = txtStock.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
            throw new IllegalArgumentException(
                "Vui lòng nhập đầy đủ thông tin!"
            );
        }

        BigDecimal price;
        int stock;

        try {
            price = new BigDecimal(priceText);
            stock = Integer.parseInt(stockText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Giá bán và số lượng phải là số hợp lệ!"
            );
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Giá bán phải lớn hơn 0!"
            );
        }

        if (stock < 0) {
            throw new IllegalArgumentException(
                "Số lượng tồn không được âm!"
            );
        }

        return new Product(selectedId, name, price, stock);
    }

    // Thêm sản phẩm
    private void addProduct() {

        try {

            Product p = readForm();

            if (dao.insert(p)) {

                JOptionPane.showMessageDialog(
                    this, "Thêm sản phẩm thành công!"
                );

                clearForm();
                txtSearch.setText("");
                loadProducts();
            } else {
                showError("Thêm sản phẩm thất bại!");
            }

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi thêm sản phẩm: " + e.getMessage());
        }
    }

    // Sửa sản phẩm
    private void updateProduct() {

        if (selectedId == -1) {
            showError("Vui lòng chọn sản phẩm cần sửa!");
            return;
        }

        try {

            Product p = readForm();

            if (dao.update(p)) {

                JOptionPane.showMessageDialog(
                    this, "Cập nhật sản phẩm thành công!"
                );

                clearForm();
                txtSearch.setText("");
                loadProducts();
            } else {
                showError("Cập nhật sản phẩm thất bại!");
            }

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cập nhật sản phẩm: " + e.getMessage());
        }
    }

    // Xóa sản phẩm
    private void deleteProduct() {

        if (selectedId == -1) {
            showError("Vui lòng chọn sản phẩm cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa sản phẩm này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (dao.delete(selectedId)) {

                JOptionPane.showMessageDialog(
                    this, "Xóa sản phẩm thành công!"
                );

                clearForm();
                txtSearch.setText("");
                loadProducts();
            } else {
                showError("Xóa sản phẩm thất bại!");
            }

        } catch (SQLException e) {
            showError(
                "Không thể xóa sản phẩm. Có thể sản phẩm đã được sử dụng trong hóa đơn.\n"
                + e.getMessage()
            );
        }
    }

    // Đưa dữ liệu từ bảng lên form
    private void fillForm() {

        int row = table.getSelectedRow();

        if (row == -1) {
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);

        selectedId = Integer.parseInt(
            tableModel.getValueAt(modelRow, 0).toString()
        );

        txtName.setText(
            tableModel.getValueAt(modelRow, 1).toString()
        );

        txtPrice.setText(
            tableModel.getValueAt(modelRow, 2).toString()
        );

        txtStock.setText(
            tableModel.getValueAt(modelRow, 3).toString()
        );
    }

    // Xóa trắng form
    private void clearForm() {

        selectedId = -1;

        txtName.setText("");
        txtPrice.setText("");
        txtStock.setText("");

        table.clearSelection();
    }

    // Hiển thị thông báo lỗi
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Thông báo",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
