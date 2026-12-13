
package com.nhom.cinema.view;

import com.nhom.cinema.dao.UserManagementDAO;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class UserManagementPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;

    private final UserManagementDAO userDAO = new UserManagementDAO();

    public UserManagementPanel() {

        setLayout(new BorderLayout(10, 10));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        loadUsers();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("QUẢN LÝ TÀI KHOẢN");

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        txtSearch = new JTextField(20);

        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnAdd = new JButton("Thêm tài khoản");

        btnSearch.addActionListener(e -> searchUser());
        txtSearch.addActionListener(e -> searchUser());
        btnAdd.addActionListener(e -> addUser());

        searchPanel.add(new JLabel("Tìm theo tên hoặc username:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        panel.add(title, BorderLayout.NORTH);
        panel.add(searchPanel, BorderLayout.CENTER);
        panel.add(btnAdd, BorderLayout.EAST);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        JLabel tableTitle = new JLabel("Danh sách tài khoản");

        model = new DefaultTableModel(
                new String[]{
                    "ID",
                    "Họ tên",
                    "Username",
                    "Vai trò",
                    "Trạng thái"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setAutoCreateRowSorter(true);

        panel.add(tableTitle, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton btnRefresh = new JButton("Làm mới");
        JButton btnToggle = new JButton("Khóa / Mở khóa");

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadUsers();
        });

        btnToggle.addActionListener(e -> toggleUser());

        panel.add(btnRefresh);
        panel.add(btnToggle);

        return panel;
    }

    private void loadUsers() {

        model.setRowCount(0);

        try {
            List<Object[]> users = userDAO.getAll();

            for (Object[] user : users) {
                addUserRow(user);
            }

        } catch (Exception e) {
            showError(e);
        }
    }

    private void searchUser() {

        model.setRowCount(0);

        String keyword = txtSearch.getText().trim();

        try {
            List<Object[]> users = userDAO.search(keyword);

            for (Object[] user : users) {
                addUserRow(user);
            }

        } catch (Exception e) {
            showError(e);
        }
    }

    private void addUserRow(Object[] user) {

        boolean active = (boolean) user[4];

        model.addRow(new Object[]{
            user[0],
            user[1],
            user[2],
            user[3],
            active ? "Hoạt động" : "Đã khóa"
        });
    }

    private void addUser() {

        JTextField fullName = new JTextField(20);
        JTextField username = new JTextField(20);
        JPasswordField password = new JPasswordField(20);

        JComboBox<String> role = new JComboBox<>(
                new String[]{"STAFF", "MANAGER"}
        );

        JPanel panel = new JPanel(
                new GridLayout(0, 1, 5, 5)
        );

        panel.add(new JLabel("Họ và tên:"));
        panel.add(fullName);

        panel.add(new JLabel("Tên đăng nhập:"));
        panel.add(username);

        panel.add(new JLabel("Mật khẩu ban đầu:"));
        panel.add(password);

        panel.add(new JLabel("Vai trò:"));
        panel.add(role);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Tạo tài khoản mới",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = fullName.getText().trim();
        String user = username.getText().trim();
        String pass = new String(password.getPassword());

        if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập đầy đủ thông tin!",
                    "Thiếu thông tin",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (name.length() > 100) {
            JOptionPane.showMessageDialog(
                    this,
                    "Họ tên không được vượt quá 100 ký tự!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            fullName.requestFocusInWindow();
            return;
        }

        if (user.length() < 4 || user.length() > 50) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username phải có từ 4 đến 50 ký tự!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            username.requestFocusInWindow();
            return;
        }

        if (pass.length() < 8) {
            JOptionPane.showMessageDialog(
                    this,
                    "Mật khẩu phải có ít nhất 8 ký tự!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            password.requestFocusInWindow();
            return;
        }

        String hash = BCrypt.hashpw(
                pass,
                BCrypt.gensalt(12)
        );

        try {
            userDAO.insert(
                    user,
                    hash,
                    name,
                    (String) role.getSelectedItem()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Tạo tài khoản thành công!",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadUsers();

        } catch (SQLIntegrityConstraintViolationException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Tên đăng nhập đã tồn tại!",
                    "Lỗi",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception e) {
            showError(e);
        }
    }

    private void toggleUser() {

        int selected = table.getSelectedRow();

        if (selected == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn tài khoản!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selected);

        int id = (int) model.getValueAt(modelRow, 0);

        String username = (String) model.getValueAt(modelRow, 2);

        String currentStatus = (String) model.getValueAt(
                modelRow, 4
        );

        if ("admin".equalsIgnoreCase(username)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể khóa tài khoản admin mặc định!",
                    "Không thể thực hiện",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean newStatus = currentStatus.equals("Đã khóa");

        int confirm = JOptionPane.showConfirmDialog(
                this,
                newStatus
                        ? "Bạn muốn mở khóa tài khoản này?"
                        : "Bạn muốn khóa tài khoản này?",
                "Xác nhận",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean updated = userDAO.updateStatus(id, newStatus);

            if (updated) {
                loadUsers();

                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật trạng thái thành công!",
                        "Thành công",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception e) {
            showError(e);
        }
    }

    private void showError(Exception e) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                "Có lỗi xảy ra:\n" + e.getMessage(),
                "Lỗi",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
