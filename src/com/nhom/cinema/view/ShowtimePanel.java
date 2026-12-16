
package com.nhom.cinema.view;

import com.nhom.cinema.model.Showtime;
import com.nhom.cinema.dao.ShowtimeDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public class ShowtimePanel extends JPanel {

    private JComboBox<ChoiceItem> cboMovie;
    private JComboBox<ChoiceItem> cboRoom;

    private JTextField txtStart;
    private JTextField txtBasePrice;
    private JTextField txtSearch;

    private JTable table;
    private DefaultTableModel tableModel;

    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();

    private static class ChoiceItem {

        int id;
        String name;

        ChoiceItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public ShowtimePanel() {

        setLayout(new BorderLayout(10, 10));

        createHeader();
        createTable();
        createButtons();

        loadMovies();
        loadRooms();
        loadShowtimes();
    }

    // Khu vực tìm kiếm
    private void createHeader() {

        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        panel.add(new JLabel("Tìm kiếm:"));

        txtSearch = new JTextField(20);
        panel.add(txtSearch);

        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnRefresh = new JButton("Làm mới");

        panel.add(btnSearch);
        panel.add(btnRefresh);

        btnSearch.addActionListener(e -> searchShowtimes());
        txtSearch.addActionListener(e -> searchShowtimes());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadMovies();
            loadRooms();
            loadShowtimes();
            clearForm();
        });

        add(panel, BorderLayout.NORTH);
    }

    // Bảng và form thông tin
    private void createTable() {

        String[] columns = {
            "Mã suất chiếu",
            "Mã phim",
            "Mã phòng",
            "Tên phim",
            "Phòng chiếu",
            "Thời gian",
            "Giá vé"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setAutoCreateRowSorter(true);

        // Ẩn hai cột mã phim và mã phòng
        table.removeColumn(
            table.getColumnModel().getColumn(2)
        );

        table.removeColumn(
            table.getColumnModel().getColumn(1)
        );

        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel formPanel = new JPanel(
            new GridLayout(2, 4, 8, 8)
        );

        formPanel.setBorder(
            BorderFactory.createTitledBorder(
                "Thông tin suất chiếu"
            )
        );

        cboMovie = new JComboBox<>();
        cboRoom = new JComboBox<>();

        txtStart = new JTextField();
        txtBasePrice = new JTextField();

        formPanel.add(new JLabel("Chọn phim:"));
        formPanel.add(cboMovie);

        formPanel.add(new JLabel("Chọn phòng:"));
        formPanel.add(cboRoom);

        formPanel.add(new JLabel("Thời gian:"));
        formPanel.add(txtStart);

        formPanel.add(new JLabel("Giá vé:"));
        formPanel.add(txtBasePrice);

        JPanel centerPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    // Các nút chức năng
    private void createButtons() {

        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Sửa");
        JButton btnDelete = new JButton("Xóa");
        JButton btnClear = new JButton("Xóa trắng");

        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);

        btnAdd.addActionListener(e -> addShowtime());
        btnUpdate.addActionListener(e -> updateShowtime());
        btnDelete.addActionListener(e -> deleteShowtime());
        btnClear.addActionListener(e -> clearForm());

        add(panel, BorderLayout.SOUTH);
    }

    // Tải danh sách phim đang chiếu từ DAO
    private void loadMovies() {

        cboMovie.removeAllItems();

        try {

            List<Object[]> list = showtimeDAO.getShowingMovies();

            for (Object[] item : list) {
                cboMovie.addItem(
                    new ChoiceItem(
                        (Integer) item[0],
                        (String) item[1]
                    )
                );
            }

        } catch (SQLException e) {

            showError(
                "Không thể tải danh sách phim:\n"
                + e.getMessage()
            );
        }
    }

    // Tải danh sách phòng từ DAO
    private void loadRooms() {

        cboRoom.removeAllItems();

        try {

            List<Object[]> list = showtimeDAO.getRooms();

            for (Object[] item : list) {
                cboRoom.addItem(
                    new ChoiceItem(
                        (Integer) item[0],
                        (String) item[1]
                    )
                );
            }

        } catch (SQLException e) {

            showError(
                "Không thể tải danh sách phòng:\n"
                + e.getMessage()
            );
        }
    }

    // Thêm một dòng vào bảng
    private void addTableRow(Showtime s) throws SQLException {

        Object[] names = showtimeDAO.getMovieAndRoomNames(
            s.getMovieId(),
            s.getRoomId()
        );

        String movieName = (String) names[0];
        String roomName = (String) names[1];

        tableModel.addRow(new Object[]{
            s.getId(),
            s.getMovieId(),
            s.getRoomId(),
            movieName,
            roomName,
            s.getStart(),
            s.getBasePrice()
        });
    }

    // Tải danh sách suất chiếu
    private void loadShowtimes() {

        tableModel.setRowCount(0);

        try {

            List<Showtime> list = showtimeDAO.getAll();

            for (Showtime s : list) {
                addTableRow(s);
            }

        } catch (SQLException e) {

            showError(
                "Không thể tải danh sách suất chiếu:\n"
                + e.getMessage()
            );
        }
    }

    // Tìm kiếm suất chiếu
    private void searchShowtimes() {

        tableModel.setRowCount(0);

        try {

            List<Showtime> list =
                showtimeDAO.search(txtSearch.getText().trim());

            for (Showtime s : list) {
                addTableRow(s);
            }

            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Không tìm thấy suất chiếu!"
                );
            }

        } catch (SQLException e) {

            showError(
                "Lỗi tìm kiếm:\n" + e.getMessage()
            );
        }
    }

    // Lấy dữ liệu từ form
    private Showtime getFormData() {

        ChoiceItem movie =
            (ChoiceItem) cboMovie.getSelectedItem();

        ChoiceItem room =
            (ChoiceItem) cboRoom.getSelectedItem();

        if (movie == null || room == null) {
            throw new IllegalArgumentException(
                "Vui lòng chọn phim và phòng chiếu!"
            );
        }

        String startText = txtStart.getText().trim();
        String priceText = txtBasePrice.getText().trim();

        if (startText.isEmpty() || priceText.isEmpty()) {
            throw new IllegalArgumentException(
                "Vui lòng nhập đầy đủ thời gian và giá vé!"
            );
        }

        Timestamp start;

        try {

            start = Timestamp.valueOf(startText);

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                "Thời gian phải có dạng yyyy-MM-dd HH:mm:ss!"
            );
        }

        BigDecimal price;

        try {

            price = new BigDecimal(priceText);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                "Giá vé phải là số hợp lệ!"
            );
        }

        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Giá vé phải lớn hơn 0!"
            );
        }

        return new Showtime(
            0,
            movie.id,
            room.id,
            start,
            price
        );
    }

    // Thêm suất chiếu
    private void addShowtime() {

        try {

            Showtime s = getFormData();

            if (showtimeDAO.insert(s)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Thêm suất chiếu thành công!"
                );

                clearForm();
                loadShowtimes();
            }

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError(
                "Không thể thêm suất chiếu:\n"
                + e.getMessage()
            );
        }
    }

    // Sửa suất chiếu
    private void updateShowtime() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showError("Vui lòng chọn suất chiếu cần sửa!");
            return;
        }

        try {

            int modelRow = table.convertRowIndexToModel(row);

            int id = Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString()
            );

            Showtime s = getFormData();
            s.setId(id);

            if (showtimeDAO.update(s)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Cập nhật suất chiếu thành công!"
                );

                clearForm();
                loadShowtimes();
            }

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError(
                "Không thể cập nhật suất chiếu:\n"
                + e.getMessage()
            );
        }
    }

    // Xóa suất chiếu
    private void deleteShowtime() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showError("Vui lòng chọn suất chiếu cần xóa!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);

        int id = Integer.parseInt(
            tableModel.getValueAt(modelRow, 0).toString()
        );

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa suất chiếu này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (showtimeDAO.delete(id)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Xóa suất chiếu thành công!"
                );

                clearForm();
                loadShowtimes();
            }

        } catch (SQLException e) {

            showError(
                "Không thể xóa suất chiếu. "
                + "Có thể suất chiếu đã có vé liên kết.\n"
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

        int movieId = Integer.parseInt(
            tableModel.getValueAt(modelRow, 1).toString()
        );

        int roomId = Integer.parseInt(
            tableModel.getValueAt(modelRow, 2).toString()
        );

        selectComboItem(cboMovie, movieId);
        selectComboItem(cboRoom, roomId);

        txtStart.setText(
            tableModel.getValueAt(modelRow, 5).toString()
        );

        txtBasePrice.setText(
            tableModel.getValueAt(modelRow, 6).toString()
        );
    }

    // Chọn phần tử trong ComboBox theo ID
    private void selectComboItem(
        JComboBox<ChoiceItem> combo,
        int id
    ) {

        for (int i = 0; i < combo.getItemCount(); i++) {

            if (combo.getItemAt(i).id == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // Xóa trắng form
    private void clearForm() {

        if (cboMovie.getItemCount() > 0) {
            cboMovie.setSelectedIndex(0);
        }

        if (cboRoom.getItemCount() > 0) {
            cboRoom.setSelectedIndex(0);
        }

        txtStart.setText("");
        txtBasePrice.setText("");

        table.clearSelection();
    }

    // Hiển thị lỗi
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Thông báo lỗi",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
