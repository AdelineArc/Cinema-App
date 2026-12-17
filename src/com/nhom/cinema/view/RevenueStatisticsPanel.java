
package com.nhom.cinema.view;

import com.nhom.cinema.dao.RevenueStatisticsDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.sql.SQLException;
import java.util.List;

public class RevenueStatisticsPanel extends JPanel {

    private JLabel totalRevenueLabel;
    private JLabel ticketRevenueLabel;
    private JLabel productRevenueLabel;
    private JLabel invoiceCountLabel;

    private DefaultTableModel dailyModel;
    private DefaultTableModel movieModel;
    private DefaultTableModel productModel;

    private final RevenueStatisticsDAO revenueDAO =
            new RevenueStatisticsDAO();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0");

    public RevenueStatisticsPanel() {

        setLayout(new BorderLayout(10, 10));

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        loadStatistics();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("THỐNG KÊ DOANH THU");

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton refreshButton = new JButton("Tải lại dữ liệu");
        JButton exportButton = new JButton("Xuất báo cáo CSV");

        refreshButton.addActionListener(e -> loadStatistics());
        exportButton.addActionListener(e -> exportReport());

        buttons.add(refreshButton);
        buttons.add(exportButton);

        panel.add(title, BorderLayout.WEST);
        panel.add(buttons, BorderLayout.EAST);

        return panel;
    }

    private JPanel createContent() {

        JPanel content = new JPanel(new BorderLayout(10, 10));

        JPanel summary = new JPanel(
                new GridLayout(1, 4, 10, 10)
        );

        totalRevenueLabel = createValueLabel();
        invoiceCountLabel = createValueLabel();
        ticketRevenueLabel = createValueLabel();
        productRevenueLabel = createValueLabel();

        summary.add(createCard("Tổng doanh thu", totalRevenueLabel));
        summary.add(createCard("Số hóa đơn", invoiceCountLabel));
        summary.add(createCard("Doanh thu vé", ticketRevenueLabel));
        summary.add(createCard("Doanh thu bắp nước", productRevenueLabel));

        JPanel tables = new JPanel(
                new GridLayout(3, 1, 10, 10)
        );

        dailyModel = createModel(
                "Ngày",
                "Số hóa đơn",
                "Doanh thu"
        );

        movieModel = createModel(
                "Tên phim",
                "Số vé bán",
                "Doanh thu vé"
        );

        productModel = createModel(
                "Sản phẩm",
                "Số lượng bán",
                "Doanh thu"
        );

        tables.add(createTablePanel("Doanh thu theo ngày", dailyModel));
        tables.add(createTablePanel("Doanh thu theo phim", movieModel));
        tables.add(createTablePanel("Doanh thu theo bắp nước", productModel));

        content.add(summary, BorderLayout.NORTH);
        content.add(tables, BorderLayout.CENTER);

        return content;
    }

    private JLabel createValueLabel() {
        return new JLabel("0");
    }

    private JPanel createCard(String title, JLabel value) {

        JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));

        panel.setBorder(
                BorderFactory.createTitledBorder(title)
        );

        panel.add(value);

        return panel;
    }

    private DefaultTableModel createModel(String... columns) {

        return new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createTablePanel(
            String title,
            DefaultTableModel model
    ) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);

        JLabel label = new JLabel(title);

        panel.add(label, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // Tải toàn bộ thống kê
    private void loadStatistics() {

        loadSummary();
        loadDailyRevenue();
        loadMovieRevenue();
        loadProductRevenue();
    }

    // Tổng quan
    private void loadSummary() {

        try {
            Object[] data = revenueDAO.getSummary();

            invoiceCountLabel.setText(
                    String.valueOf(data[0])
            );

            totalRevenueLabel.setText(
                    moneyFormat.format(((Number) data[1]).doubleValue()) + " đ"
            );

            ticketRevenueLabel.setText(
                    moneyFormat.format(((Number) data[2]).doubleValue()) + " đ"
            );

            productRevenueLabel.setText(
                    moneyFormat.format(((Number) data[3]).doubleValue()) + " đ"
            );

        } catch (SQLException e) {
            showError("Không thể tải tổng quan doanh thu", e);
        }
    }

    // Doanh thu theo ngày
    private void loadDailyRevenue() {

        dailyModel.setRowCount(0);

        try {
            List<Object[]> data = revenueDAO.getDailyRevenue();

            for (Object[] row : data) {

                dailyModel.addRow(new Object[]{
                    row[0],
                    row[1],
                    moneyFormat.format(
                            ((Number) row[2]).doubleValue()
                    ) + " đ"
                });
            }

        } catch (SQLException e) {
            showError("Không thể tải doanh thu theo ngày", e);
        }
    }

    // Doanh thu theo phim
    private void loadMovieRevenue() {

        movieModel.setRowCount(0);

        try {
            List<Object[]> data = revenueDAO.getMovieRevenue();

            for (Object[] row : data) {

                movieModel.addRow(new Object[]{
                    row[0],
                    row[1],
                    moneyFormat.format(
                            ((Number) row[2]).doubleValue()
                    ) + " đ"
                });
            }

        } catch (SQLException e) {
            showError("Không thể tải doanh thu theo phim", e);
        }
    }

    // Doanh thu theo sản phẩm
    private void loadProductRevenue() {

        productModel.setRowCount(0);

        try {
            List<Object[]> data = revenueDAO.getProductRevenue();

            for (Object[] row : data) {

                productModel.addRow(new Object[]{
                    row[0],
                    row[1],
                    moneyFormat.format(
                            ((Number) row[2]).doubleValue()
                    ) + " đ"
                });
            }

        } catch (SQLException e) {
            showError("Không thể tải doanh thu bắp nước", e);
        }
    }

    // Xuất CSV
    private void exportReport() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Lưu báo cáo doanh thu");
        chooser.setSelectedFile(
                new File("Bao_cao_doanh_thu.csv")
        );

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        if (file.exists()) {

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "File đã tồn tại. Bạn có muốn ghi đè không?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(file),
                        StandardCharsets.UTF_8
                ))) {

            writer.write('\uFEFF');

            writer.write("BAO CAO DOANH THU RAP CHIEU PHIM");
            writer.newLine();
            writer.newLine();

            writer.write("TONG QUAN");
            writer.newLine();

            writeRow(writer, "Chi tieu", "Gia tri");
            writeRow(writer, "Tong doanh thu", totalRevenueLabel.getText());
            writeRow(writer, "So hoa don", invoiceCountLabel.getText());
            writeRow(writer, "Doanh thu ve", ticketRevenueLabel.getText());
            writeRow(writer, "Doanh thu bap nuoc", productRevenueLabel.getText());

            writer.newLine();

            writeModelToCSV(
                    writer,
                    "DOANH THU THEO NGAY",
                    dailyModel
            );

            writer.newLine();

            writeModelToCSV(
                    writer,
                    "DOANH THU THEO PHIM",
                    movieModel
            );

            writer.newLine();

            writeModelToCSV(
                    writer,
                    "DOANH THU THEO SAN PHAM",
                    productModel
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Xuất báo cáo thành công!\n"
                    + file.getAbsolutePath(),
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Không thể xuất báo cáo:\n" + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void writeModelToCSV(
            BufferedWriter writer,
            String title,
            DefaultTableModel model
    ) throws IOException {

        writer.write(title);
        writer.newLine();

        for (int col = 0; col < model.getColumnCount(); col++) {

            if (col > 0) {
                writer.write(",");
            }

            writer.write(escapeCSV(model.getColumnName(col)));
        }

        writer.newLine();

        for (int row = 0; row < model.getRowCount(); row++) {

            for (int col = 0; col < model.getColumnCount(); col++) {

                if (col > 0) {
                    writer.write(",");
                }

                Object value = model.getValueAt(row, col);

                writer.write(
                        escapeCSV(value == null ? "" : value.toString())
                );
            }

            writer.newLine();
        }
    }

    private void writeRow(
            BufferedWriter writer,
            String first,
            String second
    ) throws IOException {

        writer.write(escapeCSV(first));
        writer.write(",");
        writer.write(escapeCSV(second));
        writer.newLine();
    }

    private String escapeCSV(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private void showError(String message, SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                message + ":\n" + e.getMessage(),
                "Lỗi database",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
