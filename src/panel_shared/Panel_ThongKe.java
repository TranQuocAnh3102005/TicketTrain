package panel_shared;

import com.toedter.calendar.JDateChooser;
import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;
import java.util.List;
import dao.Dao_ThongKe;

public class Panel_ThongKe extends JPanel {

    // Mock DAO - thay bằng Dao_ThongKe thật khi có
    // private Dao_ThongKe tkDao = new Dao_ThongKe();

    private JLabel lblDoanhThu, lblSoVe, lblSoHD, lblSoHanhKhach;
    private JComboBox<String> cboThang, cboNam;
    private JDateChooser dateTu, dateDen;
    private JRadioButton rdThang, rdNgay;
    private Dao_ThongKe tkDao;
    private ChartPanel chartPanelLine, chartPanelLineVe, chartPanelPie, chartPanelBar;
    private JTextArea txtNhanXetDoanhThu;
    private JTextArea txtNhanXetLoaiGhe;
    private JTextArea txtNhanXetTuyen;
    private JTextArea txtNhanXetSoVe; 

    // Colors
    private final Color PRIMARY_COLOR = new Color(52, 152, 219);

    public Panel_ThongKe() {
        setLayout(new BorderLayout(0, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(buildHeaderFilter(), BorderLayout.NORTH);
        add(buildMainBody(), BorderLayout.CENTER);
       
        tkDao = new Dao_ThongKe(); 
        loadTheoThang();
    }

    //===========================================================
    //  HEADER FILTER - Phần lọc dữ liệu
    //===========================================================
    private JPanel buildHeaderFilter() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel title = new JLabel("BÁO CÁO THỐNG KÊ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(44, 62, 80));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        rdThang = createStyledRadioButton("Theo tháng/năm");
        rdNgay = createStyledRadioButton("Theo khoảng thời gian");

        ButtonGroup bg = new ButtonGroup();
        bg.add(rdThang);
        bg.add(rdNgay);
        rdThang.setSelected(true);

        cboThang = new JComboBox<>();
        for (int i = 1; i <= 12; i++) {
            cboThang.addItem("Tháng " + i);
        }
        cboThang.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        styleComboBox(cboThang);

        cboNam = new JComboBox<>();
        int currentYear = LocalDate.now().getYear();
        for (int i = currentYear - 5; i <= currentYear + 1; i++) {
            cboNam.addItem("Năm " + i);
        }
        cboNam.setSelectedItem("Năm " + currentYear);
        styleComboBox(cboNam);

        dateTu = new JDateChooser();
        dateDen = new JDateChooser();
        styleDateChooser(dateTu);
        styleDateChooser(dateDen);
        dateTu.setEnabled(false);
        dateDen.setEnabled(false);

        JButton btnLoc = createStyledButton("LỌC DỮ LIỆU", PRIMARY_COLOR);
        btnLoc.addActionListener(e -> {
            if (rdThang.isSelected()) {
                loadTheoThang();
            } else {
                loadTheoNgay();
            }
        });

        rdThang.addActionListener(e -> {
            cboThang.setEnabled(true);
            cboNam.setEnabled(true);
            dateTu.setEnabled(false);
            dateDen.setEnabled(false);
        });

        rdNgay.addActionListener(e -> {
            cboThang.setEnabled(false);
            cboNam.setEnabled(false);
            dateTu.setEnabled(true);
            dateDen.setEnabled(true);
        });

        filterPanel.add(rdThang);
        filterPanel.add(cboThang);
        filterPanel.add(cboNam);
        filterPanel.add(Box.createHorizontalStrut(20));
        filterPanel.add(rdNgay);
        filterPanel.add(new JLabel("Từ ngày:"));
        filterPanel.add(dateTu);
        filterPanel.add(new JLabel("Đến ngày:"));
        filterPanel.add(dateDen);
        filterPanel.add(Box.createHorizontalStrut(10));
        filterPanel.add(btnLoc);

        panel.add(title);
        panel.add(Box.createVerticalStrut(15));
        panel.add(filterPanel);

        return panel;
    }

    //===========================================================
    //  MAIN BODY - KPI Cards + Charts
    //===========================================================
    private JPanel buildMainBody() {
        JPanel body = new JPanel(new BorderLayout(0, 15));
        body.setBackground(new Color(245, 247, 250));

        // KPI
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        kpiPanel.setBackground(new Color(245, 247, 250));

        lblDoanhThu = new JLabel("0 VNĐ");
        lblSoVe = new JLabel("0");
        lblSoHD = new JLabel("0");
        lblSoHanhKhach = new JLabel("0");

        kpiPanel.add(createKPICard("DOANH THU", lblDoanhThu,
                new Color(52, 152, 219),
                new Color(41, 128, 185), "icon/doanhthu1.png"));
        kpiPanel.add(createKPICard("SỐ VÉ BÁN", lblSoVe,
                new Color(46, 204, 113),
                new Color(39, 174, 96), "icon/Vé.png"));
        kpiPanel.add(createKPICard("SỐ HÓA ĐƠN", lblSoHD,
                new Color(243, 156, 18),
                new Color(230, 126, 34), "icon/hoadon1.png"));
        kpiPanel.add(createKPICard("SỐ HÀNH KHÁCH", lblSoHanhKhach,
                new Color(155, 89, 182),
                new Color(142, 68, 173),
                "icon/hanhkhach.png"));

        // Charts container
        JPanel chartsContainer = new JPanel();
        chartsContainer.setLayout(new BoxLayout(chartsContainer, BoxLayout.Y_AXIS));
        chartsContainer.setBackground(new Color(245, 247, 250));

        
        // ===== Line chart doanh thu + nhận xét =====
        chartPanelLine = createLineChart("Doanh thu (VNĐ)", new Color(231, 76, 60));
        txtNhanXetDoanhThu = createSummaryTextArea();
        JPanel pnlSummaryDoanhThu = new JPanel(new BorderLayout());
        pnlSummaryDoanhThu.setOpaque(false);
        pnlSummaryDoanhThu.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pnlSummaryDoanhThu.add(txtNhanXetDoanhThu, BorderLayout.CENTER);

        JPanel lineChartWrapper = wrapChartWithSummary(
                chartPanelLine,
                "Doanh thu theo ngày",
                pnlSummaryDoanhThu
        );
        lineChartWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));
        

     // ===== Line chart số vé + nhận xét =====
        chartPanelLineVe = createLineChart("Số vé", new Color(46, 204, 113));
        txtNhanXetSoVe = createSummaryTextArea();
        JPanel pnlSummarySoVe = new JPanel(new BorderLayout());
        pnlSummarySoVe.setOpaque(false);
        pnlSummarySoVe.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pnlSummarySoVe.add(txtNhanXetSoVe, BorderLayout.CENTER);

        JPanel lineVeChartWrapper = wrapChartWithSummary(
                chartPanelLineVe,
                "Số vé bán theo ngày",
                pnlSummarySoVe
        );
        lineVeChartWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));
        


        // ===== Bottom charts: Pie + Bar + nhận xét =====
        JPanel bottomCharts = new JPanel(new GridLayout(1, 2, 15, 0));
        bottomCharts.setBackground(new Color(245, 247, 250));
        bottomCharts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 480));

        chartPanelPie = createPieChart();
        chartPanelBar = createBarChart();

        txtNhanXetLoaiGhe = createSummaryTextArea();
        JPanel pnlSummaryLoaiGhe = new JPanel(new BorderLayout());
        pnlSummaryLoaiGhe.setOpaque(false);
        pnlSummaryLoaiGhe.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pnlSummaryLoaiGhe.add(txtNhanXetLoaiGhe, BorderLayout.CENTER);

        txtNhanXetTuyen = createSummaryTextArea();
        JPanel pnlSummaryTuyen = new JPanel(new BorderLayout());
        pnlSummaryTuyen.setOpaque(false);
        pnlSummaryTuyen.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pnlSummaryTuyen.add(txtNhanXetTuyen, BorderLayout.CENTER);

        bottomCharts.add(
                wrapChartWithSummary(chartPanelPie, "Tỉ lệ mua vé theo loại ghế", pnlSummaryLoaiGhe)
        );
        bottomCharts.add(
                wrapChartWithSummary(chartPanelBar, "Số vé theo tuyến", pnlSummaryTuyen)
        );

        chartsContainer.add(lineChartWrapper);
        chartsContainer.add(Box.createVerticalStrut(15));
        chartsContainer.add(lineVeChartWrapper);
        chartsContainer.add(Box.createVerticalStrut(15));
        chartsContainer.add(bottomCharts);
        chartsContainer.add(Box.createVerticalStrut(20));

        JScrollPane scrollPane = new JScrollPane(chartsContainer);
        scrollPane.setBackground(new Color(245, 247, 250));
        scrollPane.getViewport().setBackground(new Color(245, 247, 250));
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        body.add(kpiPanel, BorderLayout.NORTH);
        body.add(scrollPane, BorderLayout.CENTER);

        return body;
    }

    //===========================================================
    //  KPI CARD với Gradient và Icon
    //===========================================================
    private JPanel createKPICard(String title, JLabel valueLabel,
                                 Color color1, Color color2, String iconPath) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, w, h, 20, 20);
            }
        };

        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(5, 5, 5, 5),
                new EmptyBorder(20, 20, 20, 20)
        ));
        card.setPreferredSize(new Dimension(250, 120));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topPanel.setOpaque(false);

        ImageIcon icon = loadIcon(iconPath);
        if (icon != null) {
            topPanel.add(new JLabel(icon));
        }

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(Color.WHITE);
        topPanel.add(lblTitle);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(topPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                card.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        return card;
    }

    //===========================================================
    //  HELPER - Load Icon
    //===========================================================
    private ImageIcon loadIcon(String path) {
        try {
            java.net.URL imgURL = getClass().getResource("/" + path);
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                Image img = icon.getImage().getScaledInstance(38, 38, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }

            ImageIcon icon = new ImageIcon(path);
            if (icon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                Image img = icon.getImage().getScaledInstance(32, 32, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            }
        } catch (Exception e) {
            System.err.println("Không thể load icon: " + path);
            e.printStackTrace();
        }
        return null;
    }

    //===========================================================
    //  CHARTS
    //===========================================================
    private ChartPanel createLineChart(String yAxisLabel, Color lineColor) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        JFreeChart chart = ChartFactory.createLineChart(
                "",
                "Ngày",
                yAxisLabel,
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );

        styleChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(220, 220, 220));
        plot.getRenderer().setSeriesPaint(0, lineColor);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(1000, 350));
        chartPanel.setMinimumSize(new Dimension(800, 350));
        return chartPanel;
    }

    private ChartPanel createPieChart() {
        DefaultPieDataset dataset = new DefaultPieDataset();

        JFreeChart chart = ChartFactory.createPieChart(
                "",
                dataset,
                true,
                true,
                false
        );

        styleChart(chart);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);

        // 5 loại ghế (key phải trùng với setValue trong loadTheoThang)
        plot.setSectionPaint("Ghế cứng", new Color(155, 89, 182));
        plot.setSectionPaint("Ghế mềm điều hòa", new Color(52, 152, 219));
        plot.setSectionPaint("Giường nằm khoang 4", new Color(230, 126, 34));
        plot.setSectionPaint("Giường nằm khoang 6", new Color(46, 204, 113));
        plot.setSectionPaint("VIP", new Color(231, 76, 60));

        plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 12));
        plot.setLabelBackgroundPaint(Color.WHITE);
        plot.setLabelShadowPaint(null);
        plot.setLabelOutlinePaint(null);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(500, 400));
        chartPanel.setMinimumSize(new Dimension(400, 400));
        return chartPanel;
    }

    private ChartPanel createBarChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        JFreeChart chart = ChartFactory.createBarChart(
                "",
                "Tuyến",
                "Số vé",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );

        styleChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(220, 220, 220));

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(52, 152, 219));
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(500, 400));
        chartPanel.setMinimumSize(new Dimension(400, 400));
        return chartPanel;
    }

    private void styleChart(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        chart.setBorderVisible(false);
    }

    private JPanel wrapChart(ChartPanel chartPanel, String title) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(44, 62, 80));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        wrapper.add(lblTitle, BorderLayout.NORTH);
        wrapper.add(chartPanel, BorderLayout.CENTER);

        return wrapper;
    }

    // Wrapper cho chart có phần nhận xét phía dưới
    private JPanel wrapChartWithSummary(ChartPanel chartPanel, String title, JComponent summaryComp) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(44, 62, 80));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        wrapper.add(lblTitle, BorderLayout.NORTH);
        wrapper.add(chartPanel, BorderLayout.CENTER);
        wrapper.add(summaryComp, BorderLayout.SOUTH);

        return wrapper;
    }

    //===========================================================
    // Load theo Tháng 
    
    
    private void loadTheoThang() {
        int thang = cboThang.getSelectedIndex() + 1;
        String namStr = (String) cboNam.getSelectedItem();
        int nam = Integer.parseInt(namStr.replace("Năm ", ""));

        double doanhThu = tkDao.getTongDoanhThuThang(thang, nam);
        int soVe = tkDao.getTongSoVeThang(thang, nam);
        int soHD = tkDao.getTongSoHoaDonThang(thang, nam);
        int soHanhKhach = tkDao.getTongSoHanhKhachThang(thang, nam);
        
        lblDoanhThu.setText(String.format("%,.0f VNĐ", doanhThu));
        lblSoVe.setText(String.valueOf(soVe));
        lblSoHD.setText(String.valueOf(soHD));
        lblSoHanhKhach.setText(String.valueOf(soHanhKhach));
        
            

     // =============== LINE CHART DOANH THU + NHẬN XÉT ===============
        DefaultCategoryDataset lineDataset = new DefaultCategoryDataset();

        // Lấy dữ liệu doanh thu theo ngày từ DAO
        Map<Integer, Double> mapDoanhThu = tkDao.getDoanhThuTheoNgayTrongThang(thang, nam);

        // Số ngày trong tháng
        int daysInMonth = java.time.YearMonth.of(nam, thang).lengthOfMonth();

        double maxVal = -1;
        int maxDay = -1;
        double minVal = Double.MAX_VALUE;
        int minDay = -1;
        double minValNonZero = Double.MAX_VALUE;
        int minDayNonZero = -1;
        double sum = 0;
        int soNgayCoDoanhThu = 0;
        java.util.List<Integer> listNgay0 = new java.util.ArrayList<>();

        for (int day = 1; day <= daysInMonth; day++) {
            double value = 0.0;
            if (mapDoanhThu.containsKey(day)) {
                value = mapDoanhThu.get(day);
            }

            String labelNgay = String.format("%02d/%02d", day, thang);
            lineDataset.addValue(value, "Doanh thu", labelNgay);

            sum += value;

            if (value > 0) {
                soNgayCoDoanhThu++;
                if (value < minValNonZero) {
                    minValNonZero = value;
                    minDayNonZero = day;
                }
            } else {
                listNgay0.add(day);
            }

            if (value > maxVal) {
                maxVal = value;
                maxDay = day;
            }
            if (value < minVal) {
                minVal = value;
                minDay = day;
            }
        }
        chartPanelLine.getChart().getCategoryPlot().setDataset(lineDataset);
        
        

        // Tính trung bình (chia theo toàn bộ số ngày trong tháng, kể cả 0)
        double avg = daysInMonth > 0 ? sum / daysInMonth : 0;

        StringBuilder sbDoanhThu = new StringBuilder();
        if (maxDay != -1 && maxVal > 0) {
            sbDoanhThu.append(String.format(
                    "Doanh thu cao nhất: %,.0f VNĐ (Ngày: %02d/%02d)\n",
                    maxVal, maxDay, thang));
        }

        if (!listNgay0.isEmpty()) {
            sbDoanhThu.append("Doanh thu thấp nhất: 0 VNĐ (Ngày: ");
            for (int i = 0; i < listNgay0.size(); i++) {
                int d = listNgay0.get(i);
                sbDoanhThu.append(String.format("%02d/%02d", d, thang));
                if (i < listNgay0.size() - 1) sbDoanhThu.append(", ");
            }
            sbDoanhThu.append(")\n");
        } else if (minDay != -1) {
            sbDoanhThu.append(String.format(
                    "Doanh thu thấp nhất: %,.0f VNĐ (Ngày: %02d/%02d)\n",
                    minVal, minDay, thang));
        }
        sbDoanhThu.append(String.format("Doanh thu trung bình: %,.0f VNĐ\n", avg));
        sbDoanhThu.append(String.format("Số ngày có doanh thu: %d/%d\n",
                soNgayCoDoanhThu, daysInMonth));

        txtNhanXetDoanhThu.setText(sbDoanhThu.toString());
        


        // =============== LINE CHART SỐ VÉ ===============
        DefaultCategoryDataset lineVeDataset = new DefaultCategoryDataset();
        Map<Integer, Integer> mapSoVeNgay = tkDao.getSoVeTheoNgayTrongThang(thang, nam);

        for (int day = 1; day <= daysInMonth; day++) {
            int soVeNgay = mapSoVeNgay.getOrDefault(day, 0);
            String labelNgay = String.format("%02d/%02d", day, thang);
            lineVeDataset.addValue(soVeNgay, "Số vé", labelNgay);
        }
        chartPanelLineVe.getChart().getCategoryPlot().setDataset(lineVeDataset);
     // ----- Nhận xét cho chart SỐ VÉ -----
        int maxVe = -1;
        int maxDayVe = -1;
        int minVe = Integer.MAX_VALUE;
        int minDayVe = -1;
        int soNgayCoVe = 0;
        int tongVe = 0;
        java.util.List<Integer> ngay0Ve = new java.util.ArrayList<>();

        for (int day = 1; day <= daysInMonth; day++) {
            int soVeNgay = mapSoVeNgay.getOrDefault(day, 0);
            tongVe += soVeNgay;

            if (soVeNgay > 0) {
                soNgayCoVe++;
                if (soVeNgay < minVe) {
                    minVe = soVeNgay;
                    minDayVe = day;
                }
            } else {
                ngay0Ve.add(day);
            }

            if (soVeNgay > maxVe) {
                maxVe = soVeNgay;
                maxDayVe = day;
            }
        }

        double avgVe = daysInMonth > 0 ? (double) tongVe / daysInMonth : 0.0;

        StringBuilder sbSoVe = new StringBuilder();
        if (maxDayVe != -1 && maxVe > 0) {
            sbSoVe.append(String.format(
                    "Số vé bán cao nhất: %d vé (Ngày: %02d/%02d)\n",
                    maxVe, maxDayVe, thang));
        }

        if (!ngay0Ve.isEmpty()) {
            sbSoVe.append("Số vé thấp nhất: 0 vé (Ngày: ");
            for (int i = 0; i < ngay0Ve.size(); i++) {
                int d = ngay0Ve.get(i);
                sbSoVe.append(String.format("%02d/%02d", d, thang));
                if (i < ngay0Ve.size() - 1) sbSoVe.append(", ");
            }
            sbSoVe.append(")\n");
        }
        sbSoVe.append(String.format("Số vé trung bình mỗi ngày: %.1f vé\n", avgVe));
        sbSoVe.append(String.format("Số ngày có bán vé: %d/%d\n",
                soNgayCoVe, daysInMonth));

        txtNhanXetSoVe.setText(sbSoVe.toString());

        
        
        
        
        

        // =============== PIE CHART LOẠI GHẾ + NHẬN XÉT ===============
        DefaultPieDataset pieDataset = new DefaultPieDataset();

        Map<String, Integer> mapLoaiGhe = tkDao.getSoVeTheoLoaiGhe(thang, nam);
        for (Map.Entry<String, Integer> e : mapLoaiGhe.entrySet()) {
            pieDataset.setValue(e.getKey(), e.getValue());
        }

        PiePlot piePlot = (PiePlot) chartPanelPie.getChart().getPlot();
        piePlot.setDataset(pieDataset);

     // Tính nhận xét cho PIE loại ghế
        double tongVeLoaiGhe = 0;
        for (Object keyObj : pieDataset.getKeys()) {
            Comparable<?> key = (Comparable<?>) keyObj;
            Number v = pieDataset.getValue(key);
            if (v != null) {
                tongVeLoaiGhe += v.doubleValue();
            }
        }

        StringBuilder sbLoaiGhe = new StringBuilder();
        if (tongVeLoaiGhe == 0) {
            sbLoaiGhe.append("Chưa có dữ liệu vé theo loại ghế trong tháng này.");
        } else {
            String loaiMax = null;
            double maxCount = -1;

            for (Object keyObj : pieDataset.getKeys()) {
                Comparable<?> key = (Comparable<?>) keyObj;
                double count = pieDataset.getValue(key).doubleValue();
                double perc = (count / tongVeLoaiGhe) * 100.0;

                sbLoaiGhe.append(String.format(
                        "%s: %,.0f vé (%.1f%%)\n",
                        key.toString(), count, perc));

                if (count > maxCount) {
                    maxCount = count;
                    loaiMax = key.toString();
                }
            }

            sbLoaiGhe.append(String.format(
                    "Loại ghế được mua nhiều nhất: %s (%,.0f vé).",
                    loaiMax, maxCount));
        }
        txtNhanXetLoaiGhe.setText(sbLoaiGhe.toString());

        
        
        
        
        
        
    
     // =============== BAR CHART TUYẾN + NHẬN XÉT ===============
        DefaultCategoryDataset barDataset = new DefaultCategoryDataset();

        // Lấy map tuyến từ DAO: key = "TenGaDi - TenGaDen", value = số vé
        Map<String, Integer> mapTuyen = tkDao.getSoVeTheoTuyen(thang, nam);
        for (Map.Entry<String, Integer> e : mapTuyen.entrySet()) {
            barDataset.addValue(e.getValue(), "Vé", e.getKey());
        }

        chartPanelBar.getChart().getCategoryPlot().setDataset(barDataset);

        StringBuilder sbTuyen = new StringBuilder();
        double tongVeTuyen = 0;
        String tuyenMax = null;
        double maxTuyen = -1;

        for (int i = 0; i < barDataset.getColumnCount(); i++) {
            String tenTuyen = (String) barDataset.getColumnKey(i);
            Number v = barDataset.getValue(0, i);
            if (v == null) continue;
            double count = v.doubleValue();
            tongVeTuyen += count;

            if (count > maxTuyen) {
                maxTuyen = count;
                tuyenMax = tenTuyen;
            }
        }

        if (tongVeTuyen == 0) {
            sbTuyen.append("Chưa có dữ liệu vé theo tuyến trong tháng này.");
        } else {
            sbTuyen.append(String.format("Tổng số vé theo tất cả tuyến: %,.0f vé\n", tongVeTuyen));
            sbTuyen.append(String.format("Tuyến có số vé cao nhất: %s (%,.0f vé)\n",
                    tuyenMax, maxTuyen));
        }

        txtNhanXetTuyen.setText(sbTuyen.toString());
    }
    
    
    
    // Load Theo Ngày 
    private void loadTheoNgay() {
        if (dateTu.getDate() == null || dateDen.getDate() == null) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn đầy đủ ngày bắt đầu và kết thúc!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate tu = dateTu.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate den = dateDen.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (tu.isAfter(den)) {
            JOptionPane.showMessageDialog(this,
                    "Ngày bắt đầu không được lớn hơn ngày kết thúc!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.sql.Date sqlFrom = java.sql.Date.valueOf(tu);
        java.sql.Date sqlTo   = java.sql.Date.valueOf(den);

        // ================= KPI theo khoảng ngày =================
        double doanhThu   = tkDao.getTongDoanhThuKhoang(sqlFrom, sqlTo);
        int soVe          = tkDao.getTongSoVeKhoang(sqlFrom, sqlTo);
        int soHD          = tkDao.getTongSoHoaDonKhoang(sqlFrom, sqlTo);
        int soHanhKhach   = tkDao.getTongSoHanhKhachKhoang(sqlFrom, sqlTo);

        lblDoanhThu.setText(String.format("%,.0f VNĐ", doanhThu));
        lblSoVe.setText(String.valueOf(soVe));
        lblSoHD.setText(String.valueOf(soHD));
        lblSoHanhKhach.setText(String.valueOf(soHanhKhach));

        // Số ngày trong khoảng
        int soNgay = 0;
        for (LocalDate d = tu; !d.isAfter(den); d = d.plusDays(1)) {
            soNgay++;
        }
        
        
        

        // ================= LINE CHART DOANH THU =================
        DefaultCategoryDataset lineDataset = new DefaultCategoryDataset();
        Map<java.sql.Date, Double> mapDoanhThu = tkDao.getDoanhThuTheoNgayTrongKhoang(sqlFrom, sqlTo);

        double maxVal = -1;
        LocalDate maxDate = null;
        double minVal = Double.MAX_VALUE;
        LocalDate minDate = null;
        double sum = 0;
        int soNgayCoDoanhThu = 0;
        java.util.List<LocalDate> listNgay0 = new java.util.ArrayList<>();

        for (LocalDate d = tu; !d.isAfter(den); d = d.plusDays(1)) {
            java.sql.Date key = java.sql.Date.valueOf(d);
            double value = mapDoanhThu.getOrDefault(key, 0.0);

            String labelNgay = String.format("%02d/%02d", d.getDayOfMonth(), d.getMonthValue());
            lineDataset.addValue(value, "Doanh thu", labelNgay);

            sum += value;

            if (value > 0) {
                soNgayCoDoanhThu++;
                if (value < minVal) {
                    minVal = value;
                    minDate = d;
                }
            } else {
                listNgay0.add(d);
            }

            if (value > maxVal) {
                maxVal = value;
                maxDate = d;
            }
        }

        chartPanelLine.getChart().getCategoryPlot().setDataset(lineDataset);

        double avg = soNgay > 0 ? sum / soNgay : 0;

        StringBuilder sbDoanhThu = new StringBuilder();
        if (maxDate != null && maxVal > 0) {
            sbDoanhThu.append(String.format(
                    "Doanh thu cao nhất: %,.0f VNĐ (Ngày: %02d/%02d)\n",
                    maxVal, maxDate.getDayOfMonth(), maxDate.getMonthValue()));
        }

        if (!listNgay0.isEmpty()) {
            sbDoanhThu.append("Doanh thu thấp nhất: 0 VNĐ (Ngày: ");
            for (int i = 0; i < listNgay0.size(); i++) {
                LocalDate d = listNgay0.get(i);
                sbDoanhThu.append(String.format("%02d/%02d", d.getDayOfMonth(), d.getMonthValue()));
                if (i < listNgay0.size() - 1) sbDoanhThu.append(", ");
            }
            sbDoanhThu.append(")\n");
        } else if (minDate != null) {
            sbDoanhThu.append(String.format(
                    "Doanh thu thấp nhất: %,.0f VNĐ (Ngày: %02d/%02d)\n",
                    minVal, minDate.getDayOfMonth(), minDate.getMonthValue()));
        }

        sbDoanhThu.append(String.format("Doanh thu trung bình: %,.0f VNĐ/ngày\n", avg));
        sbDoanhThu.append(String.format("Số ngày có doanh thu: %d/%d\n",
                soNgayCoDoanhThu, soNgay));

        txtNhanXetDoanhThu.setText(sbDoanhThu.toString());

        
        
        
        // ================= LINE CHART SỐ VÉ =================
        DefaultCategoryDataset lineVeDataset = new DefaultCategoryDataset();
        Map<java.sql.Date, Integer> mapSoVeNgay = tkDao.getSoVeTheoNgayTrongKhoang(sqlFrom, sqlTo);

        int maxVe = -1;
        LocalDate maxDateVe = null;
        int minVe = Integer.MAX_VALUE;
        LocalDate minDateVe = null;
        int soNgayCoVe = 0;
        int tongVe = 0;
        java.util.List<LocalDate> ngay0Ve = new java.util.ArrayList<>();

        for (LocalDate d = tu; !d.isAfter(den); d = d.plusDays(1)) {
            java.sql.Date key = java.sql.Date.valueOf(d);
            int soVeNgay = mapSoVeNgay.getOrDefault(key, 0);
            tongVe += soVeNgay;

            String labelNgay = String.format("%02d/%02d", d.getDayOfMonth(), d.getMonthValue());
            lineVeDataset.addValue(soVeNgay, "Số vé", labelNgay);

            if (soVeNgay > 0) {
                soNgayCoVe++;
                if (soVeNgay < minVe) {
                    minVe = soVeNgay;
                    minDateVe = d;
                }
            } else {
                ngay0Ve.add(d);
            }

            if (soVeNgay > maxVe) {
                maxVe = soVeNgay;
                maxDateVe = d;
            }
        }

        chartPanelLineVe.getChart().getCategoryPlot().setDataset(lineVeDataset);

        double avgVe = soNgay > 0 ? (double) tongVe / soNgay : 0.0;

        StringBuilder sbSoVe = new StringBuilder();
        if (maxDateVe != null && maxVe > 0) {
            sbSoVe.append(String.format(
                    "Số vé bán cao nhất: %d vé (Ngày: %02d/%02d)\n",
                    maxVe, maxDateVe.getDayOfMonth(), maxDateVe.getMonthValue()));
        }

        if (!ngay0Ve.isEmpty()) {
            sbSoVe.append("Số vé thấp nhất: 0 vé (Ngày: ");
            for (int i = 0; i < ngay0Ve.size(); i++) {
                LocalDate d = ngay0Ve.get(i);
                sbSoVe.append(String.format("%02d/%02d", d.getDayOfMonth(), d.getMonthValue()));
                if (i < ngay0Ve.size() - 1) sbSoVe.append(", ");
            }
            sbSoVe.append(")\n");
        }
        sbSoVe.append(String.format("Số vé trung bình mỗi ngày: %.1f vé\n", avgVe));
        sbSoVe.append(String.format("Số ngày có bán vé: %d/%d\n",
                soNgayCoVe, soNgay));

        txtNhanXetSoVe.setText(sbSoVe.toString());
        
        

        // ================= PIE LOẠI GHẾ =================
        DefaultPieDataset pieDataset = new DefaultPieDataset();
        Map<String, Integer> mapLoaiGhe = tkDao.getSoVeTheoLoaiGheKhoang(sqlFrom, sqlTo);
        for (Map.Entry<String, Integer> e : mapLoaiGhe.entrySet()) {
            pieDataset.setValue(e.getKey(), e.getValue());
        }

        PiePlot piePlot = (PiePlot) chartPanelPie.getChart().getPlot();
        piePlot.setDataset(pieDataset);

        double tongVeLoaiGhe = 0;
        for (Object keyObj : pieDataset.getKeys()) {
            Comparable<?> key = (Comparable<?>) keyObj;
            Number v = pieDataset.getValue(key);
            if (v != null) {
                tongVeLoaiGhe += v.doubleValue();
            }
        }

        StringBuilder sbLoaiGhe = new StringBuilder();
        if (tongVeLoaiGhe == 0) {
            sbLoaiGhe.append("Chưa có dữ liệu vé theo loại ghế trong khoảng ngày đã chọn.");
        } else {
            String loaiMax = null;
            double maxCount = -1;

            for (Object keyObj : pieDataset.getKeys()) {
                Comparable<?> key = (Comparable<?>) keyObj;
                double count = pieDataset.getValue(key).doubleValue();
                double perc = (count / tongVeLoaiGhe) * 100.0;

                sbLoaiGhe.append(String.format(
                        "%s: %,.0f vé (%.1f%%)\n",
                        key.toString(), count, perc));

                if (count > maxCount) {
                    maxCount = count;
                    loaiMax = key.toString();
                }
            }

            sbLoaiGhe.append(String.format(
                    "Loại ghế được mua nhiều nhất: %s (%,.0f vé).",
                    loaiMax, maxCount));
        }
        txtNhanXetLoaiGhe.setText(sbLoaiGhe.toString());
        
        

        // ================= BAR TUYẾN =================
        DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
        Map<String, Integer> mapTuyen = tkDao.getSoVeTheoTuyenKhoang(sqlFrom, sqlTo);
        for (Map.Entry<String, Integer> e : mapTuyen.entrySet()) {
            barDataset.addValue(e.getValue(), "Vé", e.getKey());
        }

        chartPanelBar.getChart().getCategoryPlot().setDataset(barDataset);

        StringBuilder sbTuyen = new StringBuilder();
        double tongVeTuyen = 0;
        String tuyenMax = null;
        double maxTuyen = -1;

        for (int i = 0; i < barDataset.getColumnCount(); i++) {
            String tenTuyen = (String) barDataset.getColumnKey(i);
            Number v = barDataset.getValue(0, i);
            if (v == null) continue;
            double count = v.doubleValue();
            tongVeTuyen += count;

            if (count > maxTuyen) {
                maxTuyen = count;
                tuyenMax = tenTuyen;
            }
        }

        if (tongVeTuyen == 0) {
            sbTuyen.append("Chưa có dữ liệu vé theo tuyến trong khoảng ngày đã chọn.");
        } else {
            sbTuyen.append(String.format("Tổng số vé theo tất cả tuyến: %,.0f vé\n", tongVeTuyen));
            sbTuyen.append(String.format("Tuyến có số vé cao nhất: %s (%,.0f vé)\n",
                    tuyenMax, maxTuyen));
        }

        txtNhanXetTuyen.setText(sbTuyen.toString());
    }
    
    
    
    //===========================================================
    //  HELPER METHODS - Styling
    //===========================================================
    private JRadioButton createStyledRadioButton(String text) {
        JRadioButton rb = new JRadioButton(text);
        rb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rb.setBackground(Color.WHITE);
        rb.setFocusPainted(false);
        return rb;
    }

    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setPreferredSize(new Dimension(120, 32));
    }

    private void styleDateChooser(JDateChooser dateChooser) {
        dateChooser.setPreferredSize(new Dimension(150, 32));
        dateChooser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(160, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(bgColor.darker());
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });
        return btn;
    }

    private JTextArea createSummaryTextArea() {
        JTextArea txt = new JTextArea(5, 20);
        txt.setEditable(false);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txt.setOpaque(false);
        txt.setLineWrap(true);
        txt.setWrapStyleWord(true);
        return txt;
    }
}
