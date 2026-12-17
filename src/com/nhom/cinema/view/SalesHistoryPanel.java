
package com.nhom.cinema.view;

import com.nhom.cinema.dao.SalesHistoryDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class SalesHistoryPanel extends JPanel {

    private JTable ticketTable;
    private JTable productTable;

    private DefaultTableModel ticketModel;
    private DefaultTableModel productModel;

    private JTextField searchField;

    private final SalesHistoryDAO salesHistoryDAO =
            new SalesHistoryDAO();

    private final NumberFormat currency =
            NumberFormat.getInstance(new Locale("vi", "VN"));

    public SalesHistoryPanel() {

        setLayout(new BorderLayout(10, 10));

        add(createHeader(), BorderLayout.NORTH);
        add(createTabs(), BorderLayout.CENTER);

        loadData();
    }

    // HEADER
    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("LỊCH SỬ BÁN HÀNG");

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        searchField = new JTextField(15);

        JButton searchButton = new JButton("Tìm kiếm");
        JButton refreshButton = new JButton("Tải lại");

        searchButton.addActionListener(e -> loadData());
        searchField.addActionListener(e -> loadData());

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadData();
        });

        searchPanel.add(new JLabel("Mã hóa đơn:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        header.add(title, BorderLayout.NORTH);
        header.add(searchPanel, BorderLayout.CENTER);

        return header;
    }

    // TABS
    private JTabbedPane createTabs() {

        JTabbedPane tabs = new JTabbedPane();

        ticketModel = new DefaultTableModel(
                new String[]{
                    "Mã hóa đơn",
                    "Ngày bán",
                    "Phim",
                    "Suất chiếu",
                    "Phòng",
                    "Ghế",
                    "Giá vé"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productModel = new DefaultTableModel(
                new String[]{
                    "Mã hóa đơn",
                    "Ngày bán",
                    "Sản phẩm",
                    "Số lượng",
                    "Đơn giá",
                    "Thành tiền"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ticketTable = new JTable(ticketModel);
        productTable = new JTable(productModel);

        ticketTable.setAutoCreateRowSorter(true);
        productTable.setAutoCreateRowSorter(true);

        tabs.addTab("Vé đã bán",
                new JScrollPane(ticketTable));

        tabs.addTab("Bắp nước đã bán",
                new JScrollPane(productTable));

        return tabs;
    }

    // LOAD DATA
    private void loadData() {

        ticketModel.setRowCount(0);
        productModel.setRowCount(0);

        String keyword = searchField.getText().trim();

        loadTickets(keyword);
        loadProducts(keyword);
    }

    // LOAD TICKETS
    private void loadTickets(String keyword) {

        try {
            List<Object[]> data =
                    salesHistoryDAO.getTickets(keyword);

            for (Object[] row : data) {
                ticketModel.addRow(row);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải lịch sử vé: " + e.getMessage(),
                    "Lỗi cơ sở dữ liệu",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // LOAD PRODUCTS
    private void loadProducts(String keyword) {

        try {
            List<Object[]> data =
                    salesHistoryDAO.getProducts(keyword);

            for (Object[] row : data) {
                productModel.addRow(row);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải lịch sử bắp nước: " + e.getMessage(),
                    "Lỗi cơ sở dữ liệu",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
