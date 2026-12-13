
package com.nhom.cinema.view;

import com.nhom.cinema.model.Room;
import com.nhom.cinema.dao.RoomDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class RoomPanel extends JPanel {

    private final RoomDAO dao = new RoomDAO();

    private JTextField txtName;
    private JTextField txtRows;
    private JTextField txtCols;
    private JTextField txtSearch;

    private JTable table;
    private DefaultTableModel model;

    private int selectedId = -1;

    public RoomPanel() {

        setLayout(new BorderLayout(10, 10));

        // Tìm kiếm
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchPanel.add(new JLabel("Tìm tên phòng:"));

        txtSearch = new JTextField(20);
        searchPanel.add(txtSearch);

        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnRefresh = new JButton("Làm mới");

        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        add(searchPanel, BorderLayout.NORTH);

        // Bảng phòng chiếu
        String[] columns = {
            "Mã phòng",
            "Tên phòng",
            "Số hàng ghế",
            "Số cột ghế",
            "Tổng số ghế"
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

        // Form nhập liệu
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));

        formPanel.setBorder(
            BorderFactory.createTitledBorder("Thông tin phòng chiếu")
        );

        txtName = new JTextField();
        txtRows = new JTextField();
        txtCols = new JTextField();

        formPanel.add(new JLabel("Tên phòng:"));
        formPanel.add(txtName);

        formPanel.add(new JLabel("Số hàng ghế:"));
        formPanel.add(txtRows);

        formPanel.add(new JLabel("Số cột ghế:"));
        formPanel.add(txtCols);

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
        btnAdd.addActionListener(e -> addRoom());
        btnUpdate.addActionListener(e -> updateRoom());
        btnDelete.addActionListener(e -> deleteRoom());
        btnClear.addActionListener(e -> clearForm());

        btnSearch.addActionListener(e -> searchRooms());
        txtSearch.addActionListener(e -> searchRooms());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            clearForm();
            loadRooms();
        });

        // Chọn dòng trong bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        loadRooms();
    }

    // Tải danh sách phòng
    private void loadRooms() {

        try {
            displayRooms(dao.getAll());
        } catch (SQLException e) {
            showError("Lỗi tải danh sách phòng: " + e.getMessage());
        }
    }

    // Hiển thị dữ liệu lên bảng
    private void displayRooms(List<Room> rooms) {

        model.setRowCount(0);

        for (Room room : rooms) {

            int totalSeats =
                room.getRowCount() * room.getColCount();

            model.addRow(new Object[]{
                room.getId(),
                room.getName(),
                room.getRowCount(),
                room.getColCount(),
                totalSeats
            });
        }

        selectedId = -1;
    }

    // Tìm kiếm phòng
    private void searchRooms() {

        try {

            List<Room> rooms =
                dao.search(txtSearch.getText().trim());

            displayRooms(rooms);
            clearForm();

            if (rooms.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Không tìm thấy phòng chiếu!"
                );
            }

        } catch (SQLException e) {
            showError("Lỗi tìm kiếm: " + e.getMessage());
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
            model.getValueAt(modelRow, 0).toString()
        );

        txtName.setText(
            model.getValueAt(modelRow, 1).toString()
        );

        txtRows.setText(
            model.getValueAt(modelRow, 2).toString()
        );

        txtCols.setText(
            model.getValueAt(modelRow, 3).toString()
        );
    }

    // Lấy và kiểm tra dữ liệu form
    private Room readForm() {

        String name = txtName.getText().trim();
        String rowsText = txtRows.getText().trim();
        String colsText = txtCols.getText().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                "Vui lòng nhập tên phòng!"
            );
        }

        if (name.length() > 50) {
            throw new IllegalArgumentException(
                "Tên phòng không được vượt quá 50 ký tự!"
            );
        }

        int rows;
        int cols;

        try {
            rows = Integer.parseInt(rowsText);
            cols = Integer.parseInt(colsText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Số hàng và số cột phải là số nguyên!"
            );
        }

        if (rows <= 0 || rows > 26) {
            throw new IllegalArgumentException(
                "Số hàng phải từ 1 đến 26!"
            );
        }

        if (cols <= 0) {
            throw new IllegalArgumentException(
                "Số cột phải lớn hơn 0!"
            );
        }

        Room room = new Room();

        room.setName(name);
        room.setRowCount(rows);
        room.setColCount(cols);

        return room;
    }

    // Thêm phòng
    private void addRoom() {

        try {

            Room room = readForm();

            dao.insert(room);

            JOptionPane.showMessageDialog(
                this, "Thêm phòng chiếu thành công!"
            );

            clearForm();
            txtSearch.setText("");
            loadRooms();

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi thêm phòng: " + e.getMessage());
        }
    }

    // Sửa phòng
    private void updateRoom() {

        if (selectedId == -1) {
            showError("Vui lòng chọn phòng cần sửa!");
            return;
        }

        try {

            Room room = readForm();
            room.setId(selectedId);

            dao.update(room);

            JOptionPane.showMessageDialog(
                this, "Cập nhật phòng chiếu thành công!"
            );

            clearForm();
            txtSearch.setText("");
            loadRooms();

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Lỗi cập nhật phòng: " + e.getMessage());
        }
    }

    // Xóa phòng
    private void deleteRoom() {

        if (selectedId == -1) {
            showError("Vui lòng chọn phòng cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa phòng này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            dao.delete(selectedId);

            JOptionPane.showMessageDialog(
                this, "Xóa phòng chiếu thành công!"
            );

            clearForm();
            txtSearch.setText("");
            loadRooms();

        } catch (SQLException e) {
            showError(
                "Không thể xóa phòng. Phòng có thể đang chứa ghế hoặc suất chiếu.\n"
                + e.getMessage()
            );
        }
    }

    // Xóa trắng form
    private void clearForm() {

        selectedId = -1;

        txtName.setText("");
        txtRows.setText("");
        txtCols.setText("");

        table.clearSelection();
    }

    // Hiển thị lỗi
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Thông báo",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
