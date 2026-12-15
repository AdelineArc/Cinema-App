
package com.nhom.cinema.view;

import com.nhom.cinema.model.Customer;
import com.nhom.cinema.dao.CustomerDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerPanel extends JPanel {

    private final CustomerDAO dao = new CustomerDAO();

    private JTextField txtName;
    private JTextField txtPhone;
    private JTextField txtPoints;
    private JTextField txtSearch;

    private JTable table;
    private DefaultTableModel model;

    private JLabel lblError;

    private int selectedId = -1;

    public CustomerPanel() {

        setLayout(new BorderLayout(10, 10));

        // ================= TÌM KIẾM =================

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchPanel.add(new JLabel("Tìm tên hoặc số điện thoại:"));

        txtSearch = new JTextField(20);
        searchPanel.add(txtSearch);

        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnRefresh = new JButton("Làm mới");

        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        add(searchPanel, BorderLayout.NORTH);

        // ================= BẢNG KHÁCH HÀNG =================

        String[] columns = {
            "Mã khách hàng",
            "Họ và tên",
            "Số điện thoại",
            "Điểm tích lũy"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);

        // ================= FORM NHẬP LIỆU =================

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));

        formPanel.setBorder(
            BorderFactory.createTitledBorder("Thông tin khách hàng")
        );

        txtName = new JTextField();
        txtPhone = new JTextField();
        txtPoints = new JTextField("0");

        formPanel.add(new JLabel("Họ và tên:"));
        formPanel.add(txtName);

        formPanel.add(new JLabel("Số điện thoại:"));
        formPanel.add(txtPhone);

        formPanel.add(new JLabel("Điểm tích lũy:"));
        formPanel.add(txtPoints);

        // ================= THÔNG BÁO LỖI TRÊN FORM =================

        lblError = new JLabel(" ");
        lblError.setForeground(new Color(200, 40, 40));
        lblError.setFont(new Font("Arial", Font.PLAIN, 13));

        JPanel errorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        errorPanel.add(lblError);

        // ================= NÚT CHỨC NĂNG =================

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
        bottomPanel.add(errorPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // ================= SỰ KIỆN =================

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearForm());

        btnSearch.addActionListener(e -> searchCustomers());
        txtSearch.addActionListener(e -> searchCustomers());

        btnRefresh.addActionListener(e -> {
            clearError();
            txtSearch.setText("");
            clearForm();
            loadCustomers();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        // Xóa thông báo lỗi khi người dùng sửa dữ liệu
        txtName.addActionListener(e -> clearError());
        txtPhone.addActionListener(e -> clearError());
        txtPoints.addActionListener(e -> clearError());

        loadCustomers();
    }

    // ================= TẢI DỮ LIỆU =================

    private void loadCustomers() {

        try {
            displayCustomers(dao.getAll());
        } catch (SQLException e) {
            showError("Lỗi tải khách hàng: " + e.getMessage(), null);
        }
    }

    private void displayCustomers(List<Customer> customers) {

        model.setRowCount(0);

        for (Customer customer : customers) {
            model.addRow(new Object[]{
                customer.getId(),
                customer.getFullName(),
                customer.getPhone(),
                customer.getPoints()
            });
        }

        selectedId = -1;
    }

    // ================= TÌM KIẾM =================

    private void searchCustomers() {

        clearError();

        try {
            List<Customer> customers =
                dao.search(txtSearch.getText().trim());

            displayCustomers(customers);
            clearForm();

            if (customers.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Không tìm thấy khách hàng!"
                );
            }

        } catch (SQLException e) {
            showError("Lỗi tìm kiếm: " + e.getMessage(), null);
        }
    }

    // ================= KIỂM TRA DỮ LIỆU =================

    private Customer readForm() {

        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String pointsText = txtPoints.getText().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                "Họ và tên không được để trống!"
            );
        }

        if (name.length() > 100) {
            throw new IllegalArgumentException(
                "Họ tên không được vượt quá 100 ký tự!"
            );
        }

        if (phone.length() > 15) {
            throw new IllegalArgumentException(
                "Số điện thoại không được vượt quá 15 ký tự!"
            );
        }

        if (!phone.isEmpty() && !phone.matches("[0-9]+")) {
            throw new IllegalArgumentException(
                "Số điện thoại chỉ được chứa chữ số!"
            );
        }

        int points;

        try {
            points = Integer.parseInt(pointsText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Điểm tích lũy phải là số nguyên!"
            );
        }

        if (points < 0) {
            throw new IllegalArgumentException(
                "Điểm tích lũy không được âm!"
            );
        }

        Customer customer = new Customer();

        customer.setFullName(name);
        customer.setPhone(phone.isEmpty() ? null : phone);
        customer.setPoints(points);

        return customer;
    }

    // ================= XÁC ĐỊNH Ô LỖI =================

    private JTextField getErrorField(String message) {

        if (message.contains("Họ và tên")
                || message.contains("Họ tên")) {
            return txtName;
        }

        if (message.contains("Số điện thoại")) {
            return txtPhone;
        }

        if (message.contains("Điểm tích lũy")) {
            return txtPoints;
        }

        return null;
    }

    // ================= HIỂN THỊ LỖI TRÊN FORM =================

    private void showError(String message, JTextField errorField) {

        lblError.setText(message);
        lblError.setVisible(true);

        revalidate();
        repaint();

        if (errorField != null) {
            errorField.requestFocusInWindow();
            errorField.selectAll();
        }
    }

    private void clearError() {

        lblError.setText(" ");
        lblError.setVisible(true);
    }

    // ================= THÊM KHÁCH HÀNG =================

    private void addCustomer() {

        clearError();

        try {
            Customer customer = readForm();

            dao.insert(customer);

            JOptionPane.showMessageDialog(
                this,
                "Thêm khách hàng thành công!"
            );

            clearForm();
            txtSearch.setText("");
            loadCustomers();

        } catch (IllegalArgumentException e) {
            showError(e.getMessage(), getErrorField(e.getMessage()));
        } catch (SQLException e) {
            showError("Lỗi thêm khách hàng: " + e.getMessage(), null);
        }
    }

    // ================= SỬA KHÁCH HÀNG =================

    private void updateCustomer() {

        clearError();

        if (selectedId == -1) {
            showError("Vui lòng chọn khách hàng cần sửa!", null);
            return;
        }

        try {
            Customer customer = readForm();
            customer.setId(selectedId);

            dao.update(customer);

            JOptionPane.showMessageDialog(
                this,
                "Cập nhật khách hàng thành công!"
            );

            clearForm();
            txtSearch.setText("");
            loadCustomers();

        } catch (IllegalArgumentException e) {
            showError(e.getMessage(), getErrorField(e.getMessage()));
        } catch (SQLException e) {
            showError("Lỗi cập nhật khách hàng: " + e.getMessage(), null);
        }
    }

    // ================= XÓA KHÁCH HÀNG =================

    private void deleteCustomer() {

        clearError();

        if (selectedId == -1) {
            showError("Vui lòng chọn khách hàng cần xóa!", null);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa khách hàng này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.delete(selectedId);

            JOptionPane.showMessageDialog(
                this,
                "Xóa khách hàng thành công!"
            );

            clearForm();
            txtSearch.setText("");
            loadCustomers();

        } catch (SQLException e) {
            showError(
                "Không thể xóa khách hàng. Có thể khách hàng đã có hóa đơn. "
                + e.getMessage(),
                null
            );
        }
    }

    // ================= ĐỔ DỮ LIỆU LÊN FORM =================

    private void fillForm() {

        int row = table.getSelectedRow();

        if (row == -1) {
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);

        selectedId = Integer.parseInt(
            model.getValueAt(modelRow, 0).toString()
        );

        txtName.setText(
            model.getValueAt(modelRow, 1).toString()
        );

        Object phone = model.getValueAt(modelRow, 2);

        txtPhone.setText(
            phone == null ? "" : phone.toString()
        );

        txtPoints.setText(
            model.getValueAt(modelRow, 3).toString()
        );

        clearError();
    }

    // ================= XÓA TRẮNG FORM =================

    private void clearForm() {

        selectedId = -1;

        txtName.setText("");
        txtPhone.setText("");
        txtPoints.setText("0");

        table.clearSelection();
        clearError();
    }
}
