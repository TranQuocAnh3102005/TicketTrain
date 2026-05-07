package panel_shared;

import dao.*;
import entity.*;
import panel_employee.Panel_QuanLyInVeTau;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.util.List;
import java.util.stream.Collectors;

public class Panel_TraCuu extends JPanel {

    private JPanel contentPanel;
    private CardLayout cardLayout;

    public Panel_TraCuu() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(10, 20, 20, 20));

        contentPanel.add(new PanelLichSuBanVe(), "LichSu");
        add(contentPanel, BorderLayout.CENTER);
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setRowHeight(26);
        table.setGridColor(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(215, 230, 255));
        table.getTableHeader().setBackground(new Color(245, 247, 250));
    }

    // =====================================================================
    // PANEL LỊCH SỬ BÁN VÉ
    class PanelLichSuBanVe extends JPanel {

        private JTable table;
        private List<VeTau> danhSachVe;
        private JTextField txtSearch;

        public PanelLichSuBanVe() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);

            // ================================
            // TOP BAR
            // ================================
            JPanel topBar = new JPanel(new BorderLayout());
            topBar.setBackground(Color.WHITE);

            txtSearch = new JTextField();
            txtSearch.setPreferredSize(new Dimension(250, 45));
            txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            // FIX: Border gọn – không che vùng click
            txtSearch.setBorder(BorderFactory.createTitledBorder(
                    new LineBorder(Color.GRAY, 1),
                    "Tìm theo mã vé",
                    TitledBorder.LEFT,
                    TitledBorder.TOP,
                    new Font("Segoe UI", Font.PLAIN, 12),
                    Color.GRAY
            ));

            JButton btnFilter = new JButton("Lọc");
            JButton btnReset = new JButton("Làm mới");

            JButton[] btns = {btnFilter, btnReset};
            for (JButton b : btns) {
                b.setFocusPainted(false);
                b.setBackground(new Color(40, 100, 180));
                b.setForeground(Color.WHITE);
                b.setFont(new Font("Segoe UI", Font.BOLD, 13));
            }

            // FIX: Không dùng FlowLayout.RIGHT → nó bóp kích thước ô tìm kiếm
            JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            searchPanel.setBackground(Color.WHITE);
            searchPanel.add(txtSearch);
            searchPanel.add(btnFilter);
            searchPanel.add(btnReset);

            topBar.add(searchPanel, BorderLayout.CENTER);
            add(topBar, BorderLayout.NORTH);

            // ================================
            // TABLE
            // ================================
            table = new JTable(new DefaultTableModel(
                    new Object[][]{},
                    new String[]{"Mã vé", "Tên khách", "Giá vé", "Tình trạng"}
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false; // ❌ không cho sửa bất kỳ ô nào
                }
            });
            styleTable(table);
         // ✅ Cho phép chọn ô / dòng
            table.setRowSelectionAllowed(true);
            table.setColumnSelectionAllowed(true);
            table.setCellSelectionEnabled(true);

            // ✅ Popup menu chuột phải: Copy mã vé
            JPopupMenu popup = new JPopupMenu();
            JMenuItem copyMaVeItem = new JMenuItem("Copy mã vé");
            copyMaVeItem.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    Object value = table.getValueAt(row, 0); // cột 0 = Mã vé
                    if (value != null) {
                        String maVe = value.toString();
                        StringSelection selection = new StringSelection(maVe);
                        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                        clipboard.setContents(selection, null);
                        JOptionPane.showMessageDialog(
                                this,
                                "Đã copy mã vé: " + maVe,
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
            });
            popup.add(copyMaVeItem);
            table.setComponentPopupMenu(popup);

            // ✅ Hỗ trợ Ctrl + C để copy mã vé đang chọn
            table.getInputMap(JComponent.WHEN_FOCUSED)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK), "copyMaVe");
            table.getActionMap().put("copyMaVe", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        Object value = table.getValueAt(row, 0); // luôn copy cột Mã vé
                        if (value != null) {
                            String maVe = value.toString();
                            StringSelection selection = new StringSelection(maVe);
                            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                            clipboard.setContents(selection, null);
                            System.out.println("Copied mã vé: " + maVe);
                        }
                    }
                }
            });



            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int row = table.getSelectedRow();
                    if (row >= 0) showVeDetail(danhSachVe.get(row));
                }
            });

            add(new JScrollPane(table), BorderLayout.CENTER);

            loadData();

            // EVENTS
            btnFilter.addActionListener(e -> filterData());
            btnReset.addActionListener(e -> loadData());
        }

        private void loadData() {
            danhSachVe = new Dao_VeTau().getTop30VeMoiBan();
            DefaultTableModel m = (DefaultTableModel) table.getModel();
            m.setRowCount(0);

            for (VeTau v : danhSachVe) {
                m.addRow(new Object[]{
                        v.getMaVe(),
                        v.getTenHanhKhach(),
                        String.format("%,.0f", v.getGiaVe()),
                        v.getTinhTrangVe()
                });
            }
        }

        private void filterData() {
            String key = txtSearch.getText().trim().toLowerCase();
            List<VeTau> filtered = danhSachVe.stream()
                    .filter(v -> v.getMaVe().toLowerCase().contains(key))
                    .collect(Collectors.toList());

            DefaultTableModel m = (DefaultTableModel) table.getModel();
            m.setRowCount(0);

            for (VeTau v : filtered) {
                m.addRow(new Object[]{
                        v.getMaVe(),
                        v.getTenHanhKhach(),
                        String.format("%,.0f", v.getGiaVe()),
                        v.getTinhTrangVe()
                });
            }
        }

        // =====================================================================
        // POPUP CHI TIẾT + IN VÉ
     // =====================================================================
     // POPUP CHI TIẾT + IN VÉ
     private void showVeDetail(VeTau v) {
         JDialog d = new JDialog((Frame) null, "Chi tiết vé " + v.getMaVe(), true);
         d.setSize(550, 380);
         d.setLocationRelativeTo(null);
         d.setLayout(new BorderLayout());
         d.getContentPane().setBackground(Color.WHITE);

         JLabel title = new JLabel("Thông tin chi tiết vé", SwingConstants.CENTER);
         title.setFont(new Font("Segoe UI", Font.BOLD, 17));
         title.setForeground(new Color(40, 90, 160));
         title.setBorder(new EmptyBorder(10, 0, 10, 0));

         JPanel info = new JPanel(new GridLayout(0, 2, 10, 10));
         info.setBackground(Color.WHITE);
         info.setBorder(new EmptyBorder(10, 20, 10, 20));

         // ===== PARSE TOA / GHẾ TỪ MÃ CHỖ NGỒI =====
         String maCho = v.getMaSoCho();
         String toa = "N/A";
         String ghe = "N/A";

         if (maCho != null) {
             // VD mã ghế: T001-01-GC-S01
             String[] parts = maCho.split("-");
             if (parts.length >= 4) {
                 toa = parts[1]; // "01"

                 // Lấy số ghế từ phần cuối (S01 → 01)
                 java.util.regex.Matcher m =
                         java.util.regex.Pattern.compile("(\\d+)$").matcher(parts[3]);
                 if (m.find()) {
                     ghe = m.group(1);
                 } else {
                     ghe = parts[3];
                 }
             }
         }

         info.add(new JLabel("Mã vé: " + v.getMaVe()));
         info.add(new JLabel("Tên khách: " + v.getTenHanhKhach()));
         info.add(new JLabel("Giá vé: " + String.format("%,.0f VND", v.getGiaVe())));
         info.add(new JLabel("Tình trạng: " + v.getTinhTrangVe()));
         info.add(new JLabel("Mã KH: " + v.getMaKH()));
         info.add(new JLabel("Mã ghế: " + (maCho != null ? maCho : "N/A")));
         info.add(new JLabel("Toa: " + toa));
         info.add(new JLabel("Ghế: " + ghe));

         JButton btnPrint = new JButton("In lại vé");
         btnPrint.setBackground(new Color(30, 120, 200));
         btnPrint.setForeground(Color.WHITE);
         btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));

         // ✅ GỌI BẢN MỚI CỦA Panel_InVeTau: chỉ cần List<VeTau>
         btnPrint.addActionListener(e -> {
             Panel_QuanLyInVeTau.showTickets(
                     java.util.List.of(v)
             );
         });

         JButton btnClose = new JButton("Đóng");
         btnClose.setBackground(new Color(120, 120, 120));
         btnClose.setForeground(Color.WHITE);
         btnClose.addActionListener(e -> d.dispose());

         JPanel bottom = new JPanel();
         bottom.setBackground(Color.WHITE);
         bottom.add(btnPrint);
         bottom.add(btnClose);

         d.add(title, BorderLayout.NORTH);
         d.add(info, BorderLayout.CENTER);
         d.add(bottom, BorderLayout.SOUTH);
         d.setVisible(true);
     }

    }
}
