
package com.nhom.cinema.view;

import com.nhom.cinema.model.Room;
import com.nhom.cinema.model.Seat;
import com.nhom.cinema.dao.RoomDAO;
import com.nhom.cinema.dao.SeatDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SeatPanel extends JPanel {

    private JComboBox<Room> cboRoom;

    private JTable table;
    private DefaultTableModel tableModel;

    private final RoomDAO roomDAO = new RoomDAO();
    private final SeatDAO seatDAO = new SeatDAO();

    private boolean loadingRooms = false;

    public SeatPanel() {

        setLayout(new BorderLayout(10, 10));

        // Chọn phòng chiếu
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        topPanel.add(new JLabel("Chọn phòng chiếu:"));

        cboRoom = new JComboBox<>();

        // Hiển thị tên phòng thay vì địa chỉ đối tượng Room
        cboRoom.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
            ) {

                super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof Room) {
                    setText(((Room) value).getName());
                }

                return this;
            }
        });

        cboRoom.addActionListener(e -> {

            if (!loadingRooms) {
                loadSeats();
            }
        });

        topPanel.add(cboRoom);

        add(topPanel, BorderLayout.NORTH);

        // Bảng danh sách ghế
        String[] columns = {
            "Mã ghế",
            "Phòng chiếu",
            "Hàng ghế",
            "Số ghế",
            "Loại ghế"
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

        JScrollPane scrollPane = new JScrollPane(table);

        add(scrollPane, BorderLayout.CENTER);

        // Các nút chức năng
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        JButton btnGenerate = new JButton("Tạo sơ đồ ghế");
        JButton btnRefresh = new JButton("Làm mới");
        JButton btnChangeType = new JButton("Đổi loại ghế");
        JButton btnDelete = new JButton("Xóa ghế");

        buttonPanel.add(btnGenerate);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnChangeType);
        buttonPanel.add(btnDelete);

        add(buttonPanel, BorderLayout.SOUTH);

        // Sự kiện
        btnGenerate.addActionListener(e -> generateSeats());

        btnRefresh.addActionListener(e -> loadRooms());

        btnChangeType.addActionListener(e -> changeSeatType());

        btnDelete.addActionListener(e -> deleteSeat());

        loadRooms();
    }

    // Lấy phòng đang được chọn
    private Room getSelectedRoom() {

        return (Room) cboRoom.getSelectedItem();
    }

    // Tải danh sách phòng
    private void loadRooms() {

        Room oldRoom = getSelectedRoom();

        Integer oldRoomId = oldRoom == null
            ? null : oldRoom.getId();

        try {

            loadingRooms = true;

            cboRoom.removeAllItems();

            List<Room> rooms = roomDAO.getAll();

            for (Room room : rooms) {
                cboRoom.addItem(room);
            }

            // Giữ lại phòng đã chọn trước khi làm mới
            if (oldRoomId != null) {

                for (int i = 0; i < cboRoom.getItemCount(); i++) {

                    Room room = cboRoom.getItemAt(i);

                    if (room.getId() == oldRoomId) {
                        cboRoom.setSelectedIndex(i);
                        break;
                    }
                }
            }

        } catch (SQLException e) {

            showError(
                "Không thể tải danh sách phòng:\n"
                + e.getMessage()
            );

        } finally {

            loadingRooms = false;
        }

        loadSeats();
    }

    // Tải danh sách ghế theo phòng
    private void loadSeats() {

        tableModel.setRowCount(0);

        Room room = getSelectedRoom();

        if (room == null) {
            return;
        }

        try {

            List<Seat> seats = seatDAO.getByRoom(room.getId());

            for (Seat seat : seats) {

                tableModel.addRow(new Object[]{
                    seat.getId(),
                    room.getName(),
                    seat.getRowLabel(),
                    seat.getSeatNumber(),
                    seat.getSeatType()
                });
            }

        } catch (SQLException e) {

            showError(
                "Không thể tải danh sách ghế:\n"
                + e.getMessage()
            );
        }
    }

    // Đồng bộ sơ đồ ghế
    private void generateSeats() {

        Room room = getSelectedRoom();

        if (room == null) {
            showError("Bạn chưa chọn phòng chiếu!");
            return;
        }

        if (room.getRowCount() <= 0
                || room.getRowCount() > 26
                || room.getColCount() <= 0) {

            showError("Số hàng hoặc số cột không hợp lệ!");
            return;
        }

        int totalSeats =
            room.getRowCount() * room.getColCount();

        int confirm = JOptionPane.showConfirmDialog(
            this,

            "Bạn muốn đồng bộ sơ đồ ghế phòng "
            + room.getName() + "?\n\n"
            + "Số hàng: " + room.getRowCount() + "\n"
            + "Số cột: " + room.getColCount() + "\n"
            + "Tổng số ghế dự kiến: " + totalSeats
            + "\n\nGhế thừa chưa sử dụng có thể bị xóa."
            + "\nGhế đã có vé sẽ được bảo vệ.",

            "Xác nhận đồng bộ",

            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            int[] result = seatDAO.synchronizeSeats(
                room.getId(),
                room.getRowCount(),
                room.getColCount()
            );

            loadSeats();

            JOptionPane.showMessageDialog(
                this,

                "Đồng bộ sơ đồ ghế thành công!\n\n"
                + "Số ghế đã thêm: " + result[0] + "\n"
                + "Số ghế đã xóa: " + result[1] + "\n"
                + "Tổng số ghế dự kiến: " + totalSeats,

                "Thông báo",

                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {

            loadSeats();

            showError(
                "Không thể đồng bộ sơ đồ ghế:\n"
                + e.getMessage()
            );
        }
    }

    // Đổi loại ghế NORMAL / VIP
    private void changeSeatType() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            showError("Vui lòng chọn ghế cần thay đổi!");
            return;
        }

        int modelRow =
            table.convertRowIndexToModel(selectedRow);

        int id = Integer.parseInt(
            tableModel.getValueAt(modelRow, 0).toString()
        );

        String currentType =
            tableModel.getValueAt(modelRow, 4).toString();

        String newType = currentType.equalsIgnoreCase("VIP")
            ? "NORMAL" : "VIP";

        int confirm = JOptionPane.showConfirmDialog(
            this,

            "Bạn muốn đổi loại ghế thành " + newType + "?",

            "Xác nhận",

            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        Room room = getSelectedRoom();

        if (room == null) {
            showError("Không tìm thấy phòng chiếu!");
            return;
        }

        try {

            String rowLabel =
                tableModel.getValueAt(modelRow, 2).toString();

            int seatNumber = Integer.parseInt(
                tableModel.getValueAt(modelRow, 3).toString()
            );

            Seat seat = new Seat(
                id,
                room.getId(),
                rowLabel,
                seatNumber,
                newType
            );

            boolean success = seatDAO.update(seat);

            if (success) {

                loadSeats();

                JOptionPane.showMessageDialog(
                    this,
                    "Đã cập nhật loại ghế thành " + newType + "!"
                );

            } else {

                showError("Không tìm thấy ghế để cập nhật!");
            }

        } catch (SQLException e) {

            showError(
                "Không thể cập nhật ghế:\n"
                + e.getMessage()
            );
        }
    }

    // Xóa ghế
    private void deleteSeat() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            showError("Vui lòng chọn ghế cần xóa!");
            return;
        }

        int modelRow =
            table.convertRowIndexToModel(selectedRow);

        int id = Integer.parseInt(
            tableModel.getValueAt(modelRow, 0).toString()
        );

        String seatInfo =
            tableModel.getValueAt(modelRow, 2).toString()
            + tableModel.getValueAt(modelRow, 3).toString();

        int confirm = JOptionPane.showConfirmDialog(
            this,

            "Bạn có chắc chắn muốn xóa ghế "
            + seatInfo + "?",

            "Xác nhận xóa",

            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean success = seatDAO.delete(id);

            if (success) {

                loadSeats();

                JOptionPane.showMessageDialog(
                    this,
                    "Đã xóa ghế thành công!"
                );

            } else {

                showError("Không tìm thấy ghế để xóa!");
            }

        } catch (SQLException e) {

            showError(
                "Không thể xóa ghế. "
                + "Có thể ghế đang được sử dụng trong vé.\n"
                + e.getMessage()
            );
        }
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
