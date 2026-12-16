
package com.nhom.cinema.view;

import com.nhom.cinema.model.Movie;
import com.nhom.cinema.model.Showtime;
import com.nhom.cinema.model.Room;
import com.nhom.cinema.model.Seat;
import com.nhom.cinema.model.Customer;
import com.nhom.cinema.model.Product;
import com.nhom.cinema.model.SaleItem;

import com.nhom.cinema.dao.MovieDAO;
import com.nhom.cinema.dao.ShowtimeDAO;
import com.nhom.cinema.dao.RoomDAO;
import com.nhom.cinema.dao.SeatDAO;
import com.nhom.cinema.dao.CustomerDAO;
import com.nhom.cinema.dao.TicketDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class TicketPanel extends JPanel {

    private final int userId;

    private JComboBox<Movie> movieCombo;
    private JComboBox<Showtime> showtimeCombo;
    private JComboBox<CustomerOption> customerCombo;

    private JTable seatTable;
    private DefaultTableModel seatModel;

    private JTable productTable;
    private DefaultTableModel productModel;

    private JTable cartTable;
    private DefaultTableModel cartModel;

    private JLabel roomLabel;
    private JLabel priceLabel;
    private JLabel totalLabel;

    private JSpinner quantitySpinner;

    private final Map<Integer, CartItem> cart = new LinkedHashMap<>();

    private List<Showtime> allShowtimes = new ArrayList<>();

    private final MovieDAO movieDAO = new MovieDAO();
    private final ShowtimeDAO showtimeDAO = new ShowtimeDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final SeatDAO seatDAO = new SeatDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final TicketDAO ticketDAO = new TicketDAO();

    private final NumberFormat moneyFormat =
            NumberFormat.getInstance(new Locale("vi", "VN"));

    private boolean loading = false;

    public TicketPanel(int userId) {
        this.userId = userId;

        setLayout(new BorderLayout(8, 8));

        createComponents();
        loadData();
    }

    private void createComponents() {

        // KHU VỰC CHỌN THÔNG TIN
        JPanel selectionPanel = new JPanel(new GridLayout(2, 3, 8, 5));
        selectionPanel.setBorder(
                BorderFactory.createTitledBorder("Thông tin bán vé")
        );

        movieCombo = new JComboBox<>();
        showtimeCombo = new JComboBox<>();
        customerCombo = new JComboBox<>();

        roomLabel = new JLabel("Phòng chiếu: —");
        priceLabel = new JLabel("Giá vé: —");

        selectionPanel.add(createField("Phim", movieCombo));
        selectionPanel.add(createField("Suất chiếu", showtimeCombo));
        selectionPanel.add(createField("Khách hàng", customerCombo));
        selectionPanel.add(roomLabel);
        selectionPanel.add(priceLabel);
        selectionPanel.add(new JLabel(""));

        add(selectionPanel, BorderLayout.NORTH);

        // BẢNG GHẾ
        seatModel = new DefaultTableModel(
                new Object[]{"Mã ghế", "Hàng", "Số ghế", "Loại ghế"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        seatTable = new JTable(seatModel);
        seatTable.setSelectionMode(
                ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
        );
        seatTable.setAutoCreateRowSorter(true);

        JPanel seatPanel = new JPanel(new BorderLayout());
        seatPanel.setBorder(
                BorderFactory.createTitledBorder("Ghế còn trống")
        );
        seatPanel.add(new JScrollPane(seatTable), BorderLayout.CENTER);

        // BẢNG SẢN PHẨM
        productModel = new DefaultTableModel(
                new Object[]{"Mã", "Tên sản phẩm", "Giá", "Tồn kho"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(productModel);
        productTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        productTable.setAutoCreateRowSorter(true);

        JPanel productPanel = new JPanel(new BorderLayout(5, 5));
        productPanel.setBorder(
                BorderFactory.createTitledBorder("Sản phẩm")
        );
        productPanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel productControls = new JPanel(new FlowLayout(FlowLayout.LEFT));

        quantitySpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 100, 1)
        );

        JButton addProductButton = new JButton("Thêm vào giỏ");

        productControls.add(new JLabel("Số lượng:"));
        productControls.add(quantitySpinner);
        productControls.add(addProductButton);

        productPanel.add(productControls, BorderLayout.SOUTH);

        // GIỎ HÀNG
        cartModel = new DefaultTableModel(
                new Object[]{"Mã", "Sản phẩm", "Số lượng", "Thành tiền"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(cartModel);

        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(
                BorderFactory.createTitledBorder("Giỏ hàng")
        );
        cartPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JButton removeProductButton = new JButton("Bỏ sản phẩm khỏi giỏ");
        cartPanel.add(removeProductButton, BorderLayout.SOUTH);

        // CHIA KHU VỰC GHẾ VÀ SẢN PHẨM
        JSplitPane rightSplit = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                productPanel,
                cartPanel
        );
        rightSplit.setResizeWeight(0.55);

        JSplitPane mainSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                seatPanel,
                rightSplit
        );
        mainSplit.setResizeWeight(0.5);

        add(mainSplit, BorderLayout.CENTER);

        // KHU VỰC THANH TOÁN
        JPanel bottomPanel = new JPanel(new BorderLayout());

        totalLabel = new JLabel("Ghế: 0 | Tổng tiền: 0 VNĐ");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton refreshButton = new JButton("Làm mới");
        JButton sellButton = new JButton("Xác nhận thanh toán");

        buttons.add(refreshButton);
        buttons.add(sellButton);

        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(buttons, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // SỰ KIỆN
        movieCombo.addActionListener(e -> {
            if (!loading) {
                loadShowtimes();
            }
        });

        showtimeCombo.addActionListener(e -> {
            if (!loading) {
                loadSeats();
            }
        });

        addProductButton.addActionListener(e -> addProductToCart());
        removeProductButton.addActionListener(e -> removeProductFromCart());
        refreshButton.addActionListener(e -> {
            loadSeats();
            loadProducts();
        });
        sellButton.addActionListener(e -> sellTickets());
    }

    private JPanel createField(String title, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout(3, 3));
        panel.add(new JLabel(title), BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    // TẢI DỮ LIỆU BAN ĐẦU

    private void loadData() {

        loading = true;

        try {
            List<Movie> movies = movieDAO.getAll();
            List<Customer> customers = customerDAO.getAll();

            allShowtimes = showtimeDAO.getAll();

            movieCombo.removeAllItems();
            customerCombo.removeAllItems();

            for (Movie movie : movies) {
                movieCombo.addItem(movie);
            }

            customerCombo.addItem(
                    new CustomerOption(null, "Khách vãng lai")
            );

            for (Customer customer : customers) {
                customerCombo.addItem(
                        new CustomerOption(
                                customer,
                                customer.getFullName()
                                        + " - "
                                        + customer.getPhone()
                        )
                );
            }

            movieCombo.setRenderer(new DefaultListCellRenderer() {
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

                    if (value instanceof Movie) {
                        setText(((Movie) value).getTitle());
                    }

                    return this;
                }
            });

            showtimeCombo.setRenderer(new DefaultListCellRenderer() {
                private final SimpleDateFormat format =
                        new SimpleDateFormat("dd/MM/yyyy HH:mm");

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

                    if (value instanceof Showtime) {
                        Showtime s = (Showtime) value;

                        setText(
                                format.format(s.getStart())
                                + " - Phòng "
                                + s.getRoomId()
                        );
                    }

                    return this;
                }
            });

        } catch (SQLException ex) {
            showError("Không thể tải dữ liệu: " + ex.getMessage());

        } finally {
            loading = false;
        }

        loadShowtimes();
        loadProducts();
    }

    // TẢI SUẤT CHIẾU THEO PHIM

    private void loadShowtimes() {

        loading = true;
        showtimeCombo.removeAllItems();

        Movie movie = (Movie) movieCombo.getSelectedItem();

        if (movie != null) {
            for (Showtime showtime : allShowtimes) {
                if (showtime.getMovieId() == movie.getId()) {
                    showtimeCombo.addItem(showtime);
                }
            }
        }

        loading = false;
        loadSeats();
    }

    // TẢI GHẾ CÒN TRỐNG

    private void loadSeats() {

        seatModel.setRowCount(0);

        Showtime showtime =
                (Showtime) showtimeCombo.getSelectedItem();

        if (showtime == null) {
            roomLabel.setText("Phòng chiếu: —");
            priceLabel.setText("Giá vé: —");
            updateTotal();
            return;
        }

        try {
            Room room = null;

            for (Room r : roomDAO.getAll()) {
                if (r.getId() == showtime.getRoomId()) {
                    room = r;
                    break;
                }
            }

            if (room == null) {
                throw new SQLException("Không tìm thấy phòng chiếu!");
            }

            roomLabel.setText("Phòng chiếu: " + room.getName());

            priceLabel.setText(
                    "Giá vé: "
                    + moneyFormat.format(showtime.getBasePrice())
                    + " VNĐ"
            );

            List<Seat> seats = seatDAO.getByRoom(room.getId());
            Set<Integer> soldSeats = getSoldSeatIds(showtime.getId());

            for (Seat seat : seats) {
                if (!soldSeats.contains(seat.getId())) {
                    seatModel.addRow(new Object[]{
                        seat.getId(),
                        seat.getRowLabel(),
                        seat.getSeatNumber(),
                        seat.getSeatType()
                    });
                }
            }

        } catch (SQLException ex) {
            showError("Không thể tải ghế: " + ex.getMessage());
        }

        updateTotal();
    }

    private Set<Integer> getSoldSeatIds(int showtimeId)
            throws SQLException {
        return ticketDAO.getSoldSeatIds(showtimeId);
    }

    // TẢI SẢN PHẨM

    private void loadProducts() {
        productModel.setRowCount(0);

        try {
            for (Product product : ticketDAO.getProducts()) {
                productModel.addRow(new Object[]{
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    product.getStock()
                });
            }
        } catch (SQLException ex) {
            showError("Không thể tải sản phẩm: " + ex.getMessage());
        }
    }

    // THÊM SẢN PHẨM VÀO GIỎ

    private void addProductToCart() {

        int selectedRow = productTable.getSelectedRow();

        if (selectedRow < 0) {
            showError("Vui lòng chọn sản phẩm!");
            return;
        }

        int row = productTable.convertRowIndexToModel(selectedRow);

        int productId = Integer.parseInt(
                productModel.getValueAt(row, 0).toString()
        );

        String name = productModel.getValueAt(row, 1).toString();

        BigDecimal price = new BigDecimal(
                productModel.getValueAt(row, 2).toString()
        );

        int stock = Integer.parseInt(
                productModel.getValueAt(row, 3).toString()
        );

        int quantity = (Integer) quantitySpinner.getValue();

        CartItem oldItem = cart.get(productId);

        int oldQuantity = oldItem == null ? 0 : oldItem.quantity;

        if (oldQuantity + quantity > stock) {
            showError("Số lượng vượt quá tồn kho. Tồn kho: " + stock);
            return;
        }

        if (oldItem == null) {
            cart.put(
                    productId,
                    new CartItem(productId, name, price, quantity)
            );
        } else {
            oldItem.quantity += quantity;
            oldItem.price = price;
        }

        updateCartTable();
        quantitySpinner.setValue(1);
        updateTotal();
    }

    // HIỂN THỊ GIỎ HÀNG

    private void updateCartTable() {

        cartModel.setRowCount(0);

        for (CartItem item : cart.values()) {

            BigDecimal subtotal = item.price.multiply(
                    BigDecimal.valueOf(item.quantity)
            );

            cartModel.addRow(new Object[]{
                item.id,
                item.name,
                item.quantity,
                moneyFormat.format(subtotal)
            });
        }
    }

    // XÓA SẢN PHẨM KHỎI GIỎ

    private void removeProductFromCart() {

        int row = cartTable.getSelectedRow();

        if (row < 0) {
            showError("Vui lòng chọn sản phẩm muốn xóa!");
            return;
        }

        int productId = Integer.parseInt(
                cartModel.getValueAt(row, 0).toString()
        );

        cart.remove(productId);

        updateCartTable();
        updateTotal();
    }

    // LẤY DANH SÁCH GHẾ ĐANG CHỌN

    private List<Seat> getSelectedSeats() {

        List<Seat> seats = new ArrayList<>();

        int[] selectedRows = seatTable.getSelectedRows();

        for (int selectedRow : selectedRows) {

            int row = seatTable.convertRowIndexToModel(selectedRow);

            int id = Integer.parseInt(
                    seatModel.getValueAt(row, 0).toString()
            );

            String rowLabel =
                    seatModel.getValueAt(row, 1).toString();

            int seatNumber = Integer.parseInt(
                    seatModel.getValueAt(row, 2).toString()
            );

            String seatType =
                    seatModel.getValueAt(row, 3).toString();

            seats.add(
                    new Seat(
                            id,
                            0,
                            rowLabel,
                            seatNumber,
                            seatType
                    )
            );
        }

        return seats;
    }

    // TÍNH TIỀN

    private BigDecimal getTicketTotal() {

        Showtime showtime =
                (Showtime) showtimeCombo.getSelectedItem();

        if (showtime == null) {
            return BigDecimal.ZERO;
        }

        return showtime.getBasePrice().multiply(
                BigDecimal.valueOf(seatTable.getSelectedRowCount())
        );
    }

    private BigDecimal getProductTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.values()) {
            total = total.add(
                    item.price.multiply(
                            BigDecimal.valueOf(item.quantity)
                    )
            );
        }

        return total;
    }

    private BigDecimal getGrandTotal() {
        return getTicketTotal().add(getProductTotal());
    }

    private void updateTotal() {

        if (totalLabel == null) {
            return;
        }

        totalLabel.setText(
                "Ghế: " + seatTable.getSelectedRowCount()
                + " | Vé: " + moneyFormat.format(getTicketTotal())
                + " | Bắp nước: " + moneyFormat.format(getProductTotal())
                + " | Tổng: " + moneyFormat.format(getGrandTotal())
                + " VNĐ"
        );
    }

    // THANH TOÁN

    private void sellTickets() {

        if (userId <= 0) {
            showError("Không xác định được nhân viên đăng nhập!");
            return;
        }

        Showtime showtime =
                (Showtime) showtimeCombo.getSelectedItem();

        if (showtime == null) {
            showError("Vui lòng chọn suất chiếu!");
            return;
        }

        List<Seat> seats = getSelectedSeats();

        if (seats.isEmpty()) {
            showError("Vui lòng chọn ít nhất một ghế!");
            return;
        }

        CustomerOption customerOption =
                (CustomerOption) customerCombo.getSelectedItem();

        Integer customerId = null;

        if (customerOption != null && customerOption.customer != null) {
            customerId = customerOption.customer.getId();
        }

        List<SaleItem> products = new ArrayList<>();

        for (CartItem item : cart.values()) {
            products.add(
                    new SaleItem(
                            item.id,
                            item.name,
                            item.price,
                            item.quantity
                    )
            );
        }

        BigDecimal ticketTotal = getTicketTotal();
        BigDecimal productTotal = getProductTotal();
        BigDecimal grandTotal = ticketTotal.add(productTotal);

        StringBuilder seatNames = new StringBuilder();

        for (Seat seat : seats) {
            seatNames.append(seat.getRowLabel())
                    .append(seat.getSeatNumber())
                    .append(" ");
        }

        String message =
                "Suất chiếu: " + showtime.getStart()
                + "\nGhế: " + seatNames
                + "\nSố vé: " + seats.size()
                + "\nTiền vé: " + moneyFormat.format(ticketTotal)
                + " VNĐ"
                + "\nTiền bắp nước: " + moneyFormat.format(productTotal)
                + " VNĐ"
                + "\nTổng thanh toán: " + moneyFormat.format(grandTotal)
                + " VNĐ"
                + "\n\nXác nhận thanh toán?";

        int confirm = JOptionPane.showConfirmDialog(
                this,
                message,
                "Xác nhận thanh toán",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int invoiceId = ticketDAO.createSale(
                    userId,
                    showtime.getId(),
                    showtime.getRoomId(),
                    customerId,
                    seats,
                    products
            );

            cart.clear();
            updateCartTable();

            loadSeats();
            loadProducts();

            showInvoice(
                    invoiceId,
                    showtime,
                    customerOption,
                    seatNames.toString(),
                    seats.size(),
                    ticketTotal,
                    products
            );

        } catch (SQLException ex) {
            showError("Không thể thanh toán: " + ex.getMessage());
            loadSeats();
            loadProducts();
        }
    }

    // HIỂN THỊ HÓA ĐƠN

    private void showInvoice(
            int invoiceId,
            Showtime showtime,
            CustomerOption customer,
            String seats,
            int seatCount,
            BigDecimal ticketTotal,
            List<SaleItem> products
    ) {

        String customerName = customer == null
                ? "Khách vãng lai"
                : customer.name;

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("dd/MM/yyyy HH:mm");

        BigDecimal productTotal = BigDecimal.ZERO;

        StringBuilder productLines = new StringBuilder();

        for (SaleItem item : products) {

            BigDecimal subtotal = item.getPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            productTotal = productTotal.add(subtotal);

            productLines.append(item.getName())
                    .append(" x ")
                    .append(item.getQuantity())
                    .append(" = ")
                    .append(moneyFormat.format(subtotal))
                    .append(" VNĐ\n");
        }

        BigDecimal grandTotal = ticketTotal.add(productTotal);

        String receipt =
                "====================================\n"
                + "             GROUP 3 CINEMA\n"
                + "             HÓA ĐƠN THANH TOÁN\n"
                + "====================================\n"
                + "Mã hóa đơn: " + invoiceId + "\n"
                + "Ngày tạo: "
                + dateFormat.format(new Timestamp(System.currentTimeMillis()))
                + "\n"
                + "Phim: " + getMovieName(showtime.getMovieId()) + "\n"
                + "Suất chiếu: " + dateFormat.format(showtime.getStart()) + "\n"
                + "Phòng: " + getRoomName(showtime.getRoomId()) + "\n"
                + "Khách hàng: " + customerName + "\n"
                + "------------------------------------\n"
                + "VÉ XEM PHIM\n"
                + "Ghế: " + seats + "\n"
                + "Số vé: " + seatCount + "\n"
                + "Tiền vé: " + moneyFormat.format(ticketTotal) + " VNĐ\n"
                + "------------------------------------\n"
                + "BẮP NƯỚC\n"
                + (productLines.length() == 0
                        ? "Không mua bắp nước\n"
                        : productLines.toString())
                + "Tiền bắp nước: "
                + moneyFormat.format(productTotal) + " VNĐ\n"
                + "------------------------------------\n"
                + "TỔNG THANH TOÁN: "
                + moneyFormat.format(grandTotal) + " VNĐ\n"
                + "====================================\n"
                + "       CẢM ƠN QUÝ KHÁCH!\n"
                + "====================================";

        JTextArea area = new JTextArea(receipt);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(450, 420));

        Object[] options = {"In hóa đơn", "Đóng"};

        int choice = JOptionPane.showOptionDialog(
                this,
                scroll,
                "Hóa đơn #" + invoiceId,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[1]
        );

        if (choice == 0) {
            try {
                area.print();
            } catch (PrinterException ex) {
                showError("Không thể in hóa đơn: " + ex.getMessage());
            }
        }
    }

    private String getMovieName(int movieId) {
        for (int i = 0; i < movieCombo.getItemCount(); i++) {
            Movie movie = movieCombo.getItemAt(i);

            if (movie.getId() == movieId) {
                return movie.getTitle();
            }
        }

        return "Không rõ";
    }

    private String getRoomName(int roomId) {
        try {
            for (Room room : roomDAO.getAll()) {
                if (room.getId() == roomId) {
                    return room.getName();
                }
            }
        } catch (SQLException ex) {
            return "Không rõ";
        }

        return "Không rõ";
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Thông báo",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // LỚP SẢN PHẨM TRONG GIỎ

    private static class CartItem {

        private final int id;
        private String name;
        private BigDecimal price;
        private int quantity;

        public CartItem(
                int id,
                String name,
                BigDecimal price,
                int quantity
        ) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }
    }

    // LỚP KHÁCH HÀNG HIỂN THỊ TRONG COMBOBOX

    private static class CustomerOption {

        private final Customer customer;
        private final String name;

        public CustomerOption(Customer customer, String name) {
            this.customer = customer;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
