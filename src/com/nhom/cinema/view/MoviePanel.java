
package com.nhom.cinema.view;

import com.nhom.cinema.model.Movie;
import com.nhom.cinema.dao.MovieDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class MoviePanel extends JPanel {

    private final MovieDAO movieDAO = new MovieDAO();

    private JTextField txtTitle;
    private JTextField txtGenre;
    private JTextField txtDuration;
    private JTextField txtAge;
    private JTextField txtDate;
    private JTextField txtSearch;

    private JComboBox<String> cboStatus;

    private JTable table;
    private DefaultTableModel tableModel;

    private int selectedId = -1;

    public MoviePanel() {

        setLayout(new BorderLayout(10, 10));

        // Phần tìm kiếm
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchPanel.add(new JLabel("Tìm tên phim:"));

        txtSearch = new JTextField(20);
        searchPanel.add(txtSearch);

        JButton btnSearch = new JButton("Tìm kiếm");
        JButton btnRefresh = new JButton("Làm mới");

        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        add(searchPanel, BorderLayout.NORTH);

        btnSearch.addActionListener(e -> searchMovies());
        txtSearch.addActionListener(e -> searchMovies());

        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            clearForm();
            loadMovies();
        });

        // Bảng phim
        String[] columns = {
            "Mã phim",
            "Tên phim",
            "Thể loại",
            "Thời lượng",
            "Độ tuổi",
            "Ngày khởi chiếu",
            "Trạng thái"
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

        // Form nhập thông tin
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 8));

        txtTitle = new JTextField();
        txtGenre = new JTextField();
        txtDuration = new JTextField();
        txtAge = new JTextField();
        txtDate = new JTextField();

        cboStatus = new JComboBox<>(new String[]{
            "SHOWING",
            "COMING_SOON",
            "STOPPED"
        });

        formPanel.setBorder(
            BorderFactory.createTitledBorder("Thông tin phim")
        );

        formPanel.add(new JLabel("Tên phim:"));
        formPanel.add(txtTitle);

        formPanel.add(new JLabel("Thể loại:"));
        formPanel.add(txtGenre);

        formPanel.add(new JLabel("Thời lượng (phút):"));
        formPanel.add(txtDuration);

        formPanel.add(new JLabel("Giới hạn độ tuổi:"));
        formPanel.add(txtAge);

        formPanel.add(new JLabel("Ngày khởi chiếu (yyyy-MM-dd):"));
        formPanel.add(txtDate);

        formPanel.add(new JLabel("Trạng thái:"));
        formPanel.add(cboStatus);

        // Nút chức năng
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
        btnAdd.addActionListener(e -> addMovie());
        btnUpdate.addActionListener(e -> updateMovie());
        btnDelete.addActionListener(e -> deleteMovie());
        btnClear.addActionListener(e -> clearForm());

        // Chọn dòng trong bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        loadMovies();
    }

    // Tải danh sách phim
    private void loadMovies() {

        try {
            displayMovies(movieDAO.getAll());
        } catch (SQLException ex) {
            showError("Lỗi tải danh sách phim: " + ex.getMessage());
        }
    }

    // Hiển thị dữ liệu lên JTable
    private void displayMovies(List<Movie> movies) {

        tableModel.setRowCount(0);

        for (Movie movie : movies) {

            tableModel.addRow(new Object[]{
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getDurationMin(),
                movie.getAgeRating(),
                movie.getReleaseDate(),
                movie.getStatus()
            });
        }
    }

    // Tìm kiếm phim
    private void searchMovies() {

        try {

            List<Movie> movies =
                movieDAO.searchByTitle(txtSearch.getText().trim());

            displayMovies(movies);
            clearForm();

            if (movies.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Không tìm thấy phim!"
                );
            }

        } catch (SQLException ex) {
            showError("Lỗi tìm kiếm: " + ex.getMessage());
        }
    }

    // Đọc dữ liệu từ form
    private Movie readForm() {

        String title = txtTitle.getText().trim();

        if (title.isEmpty()) {
            txtTitle.requestFocus();
            throw new IllegalArgumentException(
                "Tên phim không được để trống!"
            );
        }

        String durationText = txtDuration.getText().trim();

        if (durationText.isEmpty()) {
            txtDuration.requestFocus();
            throw new IllegalArgumentException(
                "Vui lòng nhập thời lượng phim!"
            );
        }

        int duration;

        try {
            duration = Integer.parseInt(durationText);
        } catch (NumberFormatException ex) {
            txtDuration.requestFocus();
            throw new IllegalArgumentException(
                "Thời lượng phải là số nguyên!"
            );
        }

        if (duration <= 0) {
            txtDuration.requestFocus();
            throw new IllegalArgumentException(
                "Thời lượng phải lớn hơn 0!"
            );
        }

        Date releaseDate = null;

        String dateText = txtDate.getText().trim();

        if (!dateText.isEmpty()) {
            try {
                releaseDate = Date.valueOf(dateText);
            } catch (IllegalArgumentException ex) {
                txtDate.requestFocus();
                throw new IllegalArgumentException(
                    "Ngày phải có dạng yyyy-MM-dd!"
                );
            }
        }

        Movie movie = new Movie();

        movie.setTitle(title);
        movie.setGenre(emptyToNull(txtGenre.getText()));
        movie.setDurationMin(duration);
        movie.setAgeRating(emptyToNull(txtAge.getText()));
        movie.setReleaseDate(releaseDate);
        movie.setStatus((String) cboStatus.getSelectedItem());

        return movie;
    }

    // Chuyển chuỗi rỗng thành null
    private String emptyToNull(String value) {

        value = value.trim();

        return value.isEmpty() ? null : value;
    }

    // Thêm phim
    private void addMovie() {

        try {

            Movie movie = readForm();

            if (movieDAO.insert(movie)) {

                JOptionPane.showMessageDialog(
                    this, "Thêm phim thành công!"
                );

                clearForm();
                loadMovies();

            } else {
                showError("Thêm phim thất bại!");
            }

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError("Lỗi thêm phim: " + ex.getMessage());
        }
    }

    // Sửa phim
    private void updateMovie() {

        if (selectedId == -1) {
            showError("Vui lòng chọn phim cần sửa!");
            return;
        }

        try {

            Movie movie = readForm();
            movie.setId(selectedId);

            if (movieDAO.update(movie)) {

                JOptionPane.showMessageDialog(
                    this, "Cập nhật phim thành công!"
                );

                clearForm();
                loadMovies();

            } else {
                showError("Cập nhật phim thất bại!");
            }

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError("Lỗi cập nhật phim: " + ex.getMessage());
        }
    }

    // Xóa phim
    private void deleteMovie() {

        if (selectedId == -1) {
            showError("Vui lòng chọn phim cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa phim này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (movieDAO.delete(selectedId)) {

                JOptionPane.showMessageDialog(
                    this, "Xóa phim thành công!"
                );

                clearForm();
                loadMovies();

            } else {
                showError("Xóa phim thất bại!");
            }

        } catch (SQLException ex) {
            showError(
                "Không thể xóa phim. Có thể phim đã có suất chiếu.\n"
                + ex.getMessage()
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

        txtTitle.setText(getValue(modelRow, 1));
        txtGenre.setText(getValue(modelRow, 2));
        txtDuration.setText(getValue(modelRow, 3));
        txtAge.setText(getValue(modelRow, 4));
        txtDate.setText(getValue(modelRow, 5));

        cboStatus.setSelectedItem(
            tableModel.getValueAt(modelRow, 6)
        );
    }

    private String getValue(int row, int column) {

        Object value = tableModel.getValueAt(row, column);

        return value == null ? "" : value.toString();
    }

    // Xóa trắng form
    private void clearForm() {

        selectedId = -1;

        txtTitle.setText("");
        txtGenre.setText("");
        txtDuration.setText("");
        txtAge.setText("");
        txtDate.setText("");

        cboStatus.setSelectedIndex(0);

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
