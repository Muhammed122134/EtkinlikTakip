package ui.frames;

import dao.EtkinlikDAO;
import dao.KullaniciDAO;
import model.Etkinlik;
import model.Kategori;
import model.Kullanici;
import model.Mekan;
import model.Sehir;
import ui.components.StyleHelper;
import database.DbHelper;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

public class AdminEkrani extends JFrame {
    private Kullanici admin;
    private EtkinlikDAO etkinlikDAO;
    private KullaniciDAO kullaniciDAO;
    
    // Layout
    private CardLayout cardLayout;
    private JPanel mainContainer;

    // Etkinlik Yönetimi Components
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtAra;
    private JComboBox<String> cmbSehir;
    private JComboBox<String> cmbTur;

    public AdminEkrani(Kullanici admin) {
        this.admin = admin;
        this.etkinlikDAO = new EtkinlikDAO();
        this.kullaniciDAO = new KullaniciDAO();

        setTitle("Etkinlik Bilet Sistemi - Yönetici Paneli");
        setSize(1300, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        add(createSidebar(), BorderLayout.WEST);

        // Main Container with CardLayout
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setBackground(StyleHelper.BACKGROUND_COLOR);

        mainContainer.add(createEtkinlikYonetimiPanel(), "ETKINLIKLER");
        mainContainer.add(createRaporlarPanel(), "RAPORLAR");
        mainContainer.add(createProfilPanel(), "PROFIL");

        add(mainContainer, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(StyleHelper.DARK_BG);
        sidebar.setPreferredSize(new Dimension(260, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel lblTitle = new JLabel("YÖNETİCİ PANELİ");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblTitle);
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 50)));

        JButton btnYonetim = new JButton("Etkinlik Yönetimi");
        styleSidebarButton(btnYonetim);
        btnYonetim.addActionListener(e -> cardLayout.show(mainContainer, "ETKINLIKLER"));
        sidebar.add(btnYonetim);

        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnRapor = new JButton("Raporlar");
        styleSidebarButton(btnRapor);
        btnRapor.addActionListener(e -> {
            // Raporları her açılışta yenilemek için paneli yeniden oluşturabiliriz veya içeriği güncelleyebiliriz.
            // Şimdilik basitçe mevcut paneli gösteriyoruz. İleride refresh mantığı eklenebilir.
            // Daha dinamik olması için remove/add yapılabilir ama şimdilik statik.
             mainContainer.add(createRaporlarPanel(), "RAPORLAR"); // Re-create to refresh data
             cardLayout.show(mainContainer, "RAPORLAR");
        });
        sidebar.add(btnRapor);

        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnProfil = new JButton("Profil");
        styleSidebarButton(btnProfil);
        btnProfil.addActionListener(e -> cardLayout.show(mainContainer, "PROFIL"));
        sidebar.add(btnProfil);

        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnLoglar = new JButton("Sistem Logları");
        styleSidebarButton(btnLoglar);
        btnLoglar.addActionListener(e -> {
            mainContainer.add(createLoglarPanel(), "LOGLAR");
            cardLayout.show(mainContainer, "LOGLAR");
        });
        sidebar.add(btnLoglar);

        sidebar.add(Box.createVerticalGlue());
        
        JButton btnCikis = new JButton("ÇIKIŞ YAP");
        btnCikis.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCikis.setForeground(Color.WHITE);
        btnCikis.setBackground(StyleHelper.DANGER_COLOR);
        btnCikis.setFocusPainted(false);
        btnCikis.setBorderPainted(false);
        btnCikis.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCikis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        
        // Hover Efekti
        btnCikis.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCikis.setBackground(new Color(192, 57, 43)); // Daha koyu kırmızı
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCikis.setBackground(StyleHelper.DANGER_COLOR);
            }
        });

        btnCikis.addActionListener(e -> {
            new GirisEkrani().setVisible(true);
            this.dispose();
        });
        sidebar.add(btnCikis);

        return sidebar;
    }

    private void styleSidebarButton(JButton btn) {
        btn.setForeground(Color.WHITE);
        if (btn.getBackground().equals(new JButton().getBackground())) { // Eğer özel renk atanmamışsa
            btn.setBackground(StyleHelper.DARK_BG);
        }
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(0, 15, 0, 0));
    }

    // --- ETKİNLİK YÖNETİMİ ---
    private JPanel createEtkinlikYonetimiPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(StyleHelper.BACKGROUND_COLOR);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JLabel lblHeader = new JLabel("Etkinlik Yönetimi");
        lblHeader.setFont(StyleHelper.FONT_TITLE);
        lblHeader.setForeground(StyleHelper.DARK_BG);
        header.add(lblHeader, BorderLayout.WEST);

        JButton btnYeni = new JButton("+ Yeni Etkinlik Ekle");
        StyleHelper.styleButton(btnYeni, StyleHelper.SUCCESS_COLOR);
        btnYeni.addActionListener(e -> showEventDialog());
        header.add(btnYeni, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        // Filtre Alanı
        JPanel filterContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filterContainer.setBackground(Color.WHITE);
        filterContainer.setBorder(new CompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        filterPanel.setBackground(Color.WHITE);

        filterPanel.add(new JLabel("Ara:"));
        txtAra = new JTextField(15);
        StyleHelper.styleTextField(txtAra);
        filterPanel.add(txtAra);

        filterPanel.add(new JLabel("Şehir:"));
        cmbSehir = new JComboBox<>();
        cmbSehir.addItem("Tümü");
        for (Sehir s : etkinlikDAO.getSehirler()) cmbSehir.addItem(s.getSehirAdi());
        styleComboBox(cmbSehir);
        filterPanel.add(cmbSehir);

        filterPanel.add(new JLabel("Tür:"));
        cmbTur = new JComboBox<>();
        cmbTur.addItem("Tümü");
        for (Kategori k : etkinlikDAO.getKategoriler()) cmbTur.addItem(k.getKategoriAdi());
        styleComboBox(cmbTur);
        filterPanel.add(cmbTur);

        JButton btnFiltrele = new JButton("Filtrele");
        StyleHelper.styleButton(btnFiltrele, StyleHelper.PRIMARY_COLOR);
        btnFiltrele.setPreferredSize(new Dimension(100, 38));
        btnFiltrele.addActionListener(e -> loadEvents());
        filterPanel.add(btnFiltrele);
        
        JButton btnYenile = new JButton("Temizle");
        StyleHelper.styleButton(btnYenile, StyleHelper.SECONDARY_COLOR);
        btnYenile.setPreferredSize(new Dimension(100, 38));
        btnYenile.addActionListener(e -> {
            txtAra.setText("");
            cmbSehir.setSelectedIndex(0);
            cmbTur.setSelectedIndex(0);
            loadEvents();
        });
        filterPanel.add(btnYenile);

        filterContainer.add(filterPanel);
        
        // Tablo ve Filtreleri Birleştiren Panel
        JPanel centerContent = new JPanel(new BorderLayout());
        centerContent.setBackground(StyleHelper.BACKGROUND_COLOR);
        centerContent.add(filterContainer, BorderLayout.NORTH);
        
        // Tablo
        String[] columns = {"ID", "Etkinlik Adı", "Şehir", "Tür", "Tarih", "Konum", "Kontenjan"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(40);
        table.setFont(StyleHelper.FONT_NORMAL);
        table.getTableHeader().setFont(StyleHelper.FONT_BOLD);
        table.getTableHeader().setBackground(Color.WHITE);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new LineBorder(new Color(230, 230, 230), 1));
        
        // Tabloyu filtre panelinin altına boşluklu ekle
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(StyleHelper.BACKGROUND_COLOR);
        tablePanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        tablePanel.add(scrollPane);
        
        centerContent.add(tablePanel, BorderLayout.CENTER);
        
        // Alt Butonlar (Sil)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(StyleHelper.BACKGROUND_COLOR);
        bottomPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        
        JButton btnSil = new JButton("Seçili Etkinliği Sil");
        StyleHelper.styleButton(btnSil, StyleHelper.DANGER_COLOR);
        btnSil.addActionListener(e -> deleteEvent());

        JButton btnDuzenle = new JButton("Seçili Etkinliği Düzenle");
        StyleHelper.styleButton(btnDuzenle, StyleHelper.PRIMARY_COLOR);
        btnDuzenle.addActionListener(e -> editEvent());

        bottomPanel.add(btnSil);
        bottomPanel.add(Box.createRigidArea(new Dimension(10, 0))); // Boşluk
        bottomPanel.add(btnDuzenle);
        centerContent.add(bottomPanel, BorderLayout.SOUTH);

        panel.add(centerContent, BorderLayout.CENTER);

        loadEvents();
        return panel;
    }

    private void styleComboBox(JComboBox<?> cmb) {
        cmb.setBackground(Color.WHITE);
        cmb.setFont(StyleHelper.FONT_NORMAL);
        cmb.setPreferredSize(new Dimension(130, 38));
        ((JComponent) cmb.getRenderer()).setBorder(new EmptyBorder(5, 5, 5, 5));
    }

    // --- RAPORLAR PANELİ ---
    private JPanel createRaporlarPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        // Header
        JLabel lblHeader = new JLabel("Etkinlik Dağılım Raporları");
        lblHeader.setFont(StyleHelper.FONT_TITLE);
        lblHeader.setForeground(StyleHelper.DARK_BG);
        panel.add(lblHeader, BorderLayout.NORTH);

        // İçerik
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(StyleHelper.BACKGROUND_COLOR);
        content.setBorder(new EmptyBorder(20, 0, 0, 0));

        // 1. İstatistik Kartları (Özet)
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 25, 0));
        statsPanel.setBackground(StyleHelper.BACKGROUND_COLOR);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        int totalEvents = 0;
        int activeCities = 0;
        int activeCategories = 0;
        
        try (Connection conn = DbHelper.getConnection()) {
            // Toplam Etkinlik
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM Etkinlikler")) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) totalEvents = rs.getInt(1);
            }
            // Aktif Şehir Sayısı (En az 1 etkinliği olan)
            try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(DISTINCT S.Id) FROM Etkinlikler E " +
                "JOIN Mekanlar M ON E.MekanId = M.Id " +
                "JOIN Sehirler S ON M.SehirId = S.Id")) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) activeCities = rs.getInt(1);
            }
            // Aktif Kategori Sayısı
             try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(DISTINCT KategoriId) FROM Etkinlikler")) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) activeCategories = rs.getInt(1);
            }
        } catch (Exception e) { e.printStackTrace(); }

        statsPanel.add(createStatCard("Toplam Etkinlik", String.valueOf(totalEvents), "Sistemdeki Kayıtlı", StyleHelper.PRIMARY_COLOR));
        statsPanel.add(createStatCard("Aktif Şehirler", String.valueOf(activeCities), "Etkinlik Olan", StyleHelper.SECONDARY_COLOR));
        statsPanel.add(createStatCard("Kategoriler", String.valueOf(activeCategories), "Farklı Türde", StyleHelper.SUCCESS_COLOR));

        content.add(statsPanel);
        content.add(Box.createRigidArea(new Dimension(0, 30)));

        // 2. Tablolar Alanı (Grid Layout ile yan yana)
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 25, 0));
        tablesPanel.setBackground(StyleHelper.BACKGROUND_COLOR);

        // --- SOL TABLO: Şehirlere Göre ---
        tablesPanel.add(createReportTablePanel("Şehirlere Göre Dağılım", 
            "SELECT TOP 10 S.SehirAdi, COUNT(E.Id) as Sayi " +
            "FROM Sehirler S " +
            "JOIN Mekanlar M ON S.Id = M.SehirId " +
            "JOIN Etkinlikler E ON M.Id = E.MekanId " +
            "GROUP BY S.SehirAdi ORDER BY Sayi DESC",
            new String[]{"Şehir", "Etkinlik Sayısı"}));

        // --- SAĞ TABLO: Kategorilere Göre ---
        tablesPanel.add(createReportTablePanel("Kategorilere Göre Dağılım", 
            "SELECT K.KategoriAdi, COUNT(E.Id) as Sayi " +
            "FROM Kategoriler K " +
            "JOIN Etkinlikler E ON K.Id = E.KategoriId " +
            "GROUP BY K.KategoriAdi ORDER BY Sayi DESC",
            new String[]{"Kategori", "Etkinlik Sayısı"}));

        content.add(tablesPanel);

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReportTablePanel(String title, String query, String[] columnNames) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lbl = new JLabel(title);
        lbl.setFont(StyleHelper.FONT_SUBTITLE);
        lbl.setForeground(StyleHelper.DARK_BG);
        lbl.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(lbl, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString(1), rs.getInt(2)});
            }
        } catch (Exception e) { e.printStackTrace(); }

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(StyleHelper.FONT_NORMAL);
        table.getTableHeader().setFont(StyleHelper.FONT_BOLD);
        table.setEnabled(false);
        
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(new Color(240, 240, 240)));
        panel.add(sp, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel createStatCard(String title, String value, String sub, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(color, 1), // Renkli ince kenarlık
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTitle.setForeground(Color.GRAY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblValue.setForeground(color);
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(sub);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(Color.LIGHT_GRAY);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(lblValue);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(lblSub);

        // Sol kenara renkli şerit efekti için (Opsiyonel ama şık durur)
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        JPanel strip = new JPanel();
        strip.setBackground(color);
        strip.setPreferredSize(new Dimension(5, 0));
        
        container.add(strip, BorderLayout.WEST);
        container.add(card, BorderLayout.CENTER);
        
        // Gölge efekti için border update
        container.setBorder(new LineBorder(new Color(230,230,230), 1));
        
        return container;
    }

    // --- PROFİL PANELİ ---
    private JPanel createProfilPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel lblHeader = new JLabel("Yönetici Profili");
        lblHeader.setFont(StyleHelper.FONT_TITLE);
        lblHeader.setForeground(StyleHelper.DARK_BG);
        panel.add(lblHeader, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(Color.WHITE);
        content.setBorder(new CompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(40, 50, 40, 50)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Ad
        gbc.gridx = 0; gbc.gridy = 0;
        content.add(createLabel("Ad:"), gbc);
        gbc.gridx = 1;
        JTextField txtAd = new JTextField(admin.getAd(), 20);
        StyleHelper.styleTextField(txtAd);
        content.add(txtAd, gbc);

        // Soyad
        gbc.gridx = 0; gbc.gridy = 1;
        content.add(createLabel("Soyad:"), gbc);
        gbc.gridx = 1;
        JTextField txtSoyad = new JTextField(admin.getSoyad(), 20);
        StyleHelper.styleTextField(txtSoyad);
        content.add(txtSoyad, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        content.add(createLabel("E-posta:"), gbc);
        gbc.gridx = 1;
        JTextField txtEmail = new JTextField(admin.getEmail(), 20);
        StyleHelper.styleTextField(txtEmail);
        content.add(txtEmail, gbc);

        // Telefon
        gbc.gridx = 0; gbc.gridy = 3;
        content.add(createLabel("Telefon:"), gbc);
        gbc.gridx = 1;
        JTextField txtTel = new JTextField(admin.getTelefon(), 20);
        StyleHelper.styleTextField(txtTel);
        content.add(txtTel, gbc);
        
        // TC (Readonly)
        gbc.gridx = 0; gbc.gridy = 4;
        content.add(createLabel("TC Kimlik No:"), gbc);
        gbc.gridx = 1;
        JTextField txtTc = new JTextField(admin.getTcNo(), 20);
        StyleHelper.styleTextField(txtTc);
        txtTc.setEditable(false);
        txtTc.setBackground(new Color(250, 250, 250));
        content.add(txtTc, gbc);

        // Şifre
        gbc.gridx = 0; gbc.gridy = 5;
        content.add(createLabel("Yeni Şifre:"), gbc);
        gbc.gridx = 1;
        JPasswordField txtSifre = new JPasswordField(admin.getSifre(), 20); // Mevcut şifre gelsin
        txtSifre.setFont(StyleHelper.FONT_NORMAL);
        txtSifre.setForeground(StyleHelper.TEXT_COLOR);
        txtSifre.setBackground(Color.WHITE);
        txtSifre.setBorder(new CompoundBorder(new LineBorder(StyleHelper.INPUT_BORDER, 1), new EmptyBorder(8, 10, 8, 10)));
        content.add(txtSifre, gbc);

        // Buton
        gbc.gridx = 1; gbc.gridy = 6;
        gbc.insets = new Insets(20, 10, 10, 10);
        JButton btnGuncelle = new JButton("BİLGİLERİ GÜNCELLE");
        StyleHelper.styleButton(btnGuncelle, StyleHelper.SUCCESS_COLOR);
        btnGuncelle.addActionListener(e -> {
            admin.setAd(txtAd.getText());
            admin.setSoyad(txtSoyad.getText());
            admin.setEmail(txtEmail.getText());
            admin.setTelefon(txtTel.getText());
            admin.setSifre(new String(txtSifre.getPassword()));
            
            if (kullaniciDAO.profilGuncelle(admin)) {
                JOptionPane.showMessageDialog(this, "Profil başarıyla güncellendi!");
            } else {
                JOptionPane.showMessageDialog(this, "Güncelleme başarısız.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });
        content.add(btnGuncelle, gbc);

        // Ortalamak için wrapper
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(StyleHelper.BACKGROUND_COLOR);
        wrapper.add(content);
        
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(StyleHelper.DARK_BG);
        return lbl;
    }

    // --- HELPERS ---

    private void loadEvents() {
        tableModel.setRowCount(0);
        String sehir = (String) cmbSehir.getSelectedItem();
        if ("Tümü".equals(sehir)) sehir = "Tüm Şehirler";
        
        String tur = (String) cmbTur.getSelectedItem();
        if ("Tümü".equals(tur)) tur = "Tüm Kategoriler";
        
        String ara = txtAra.getText();

        List<Etkinlik> list = etkinlikDAO.filtrele(sehir, tur, ara);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        
        for (Etkinlik e : list) {
            tableModel.addRow(new Object[]{
                e.getId(),
                e.getEtkinlikAdi(),
                e.getSehirAdi(),
                e.getKategoriAdi(),
                sdf.format(e.getTarih()),
                e.getMekanAdi(),
                e.getKontenjan()
            });
        }
    }

    private void deleteEvent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen silinecek etkinliği seçin.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Bu etkinliği silmek istediğinize emin misiniz?", "Sil", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (etkinlikDAO.etkinlikSil(id, admin.getId())) {
                loadEvents();
                JOptionPane.showMessageDialog(this, "Etkinlik silindi.");
            } else {
                JOptionPane.showMessageDialog(this, "Etkinlik silinemedi. Satılmış biletler olabilir.");
            }
        }
    }

    private void showEventDialog() {
        showEventDialog(null);
    }

    private void editEvent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen düzenlenecek etkinliği seçin.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        
        // Tablodan verileri alıp nesne oluşturabiliriz veya DB'den çekebiliriz.
        // Tablodaki veriler yeterli değilse (mekanId, kategoriId gibi) DB'den çekmek daha sağlıklı olabilir
        // ama burada tablodaki veriler display string olduğu için DB'den çekmek veya listeden bulmak lazım.
        // Basitlik adına listeden bulalım (filtreleme sonucu gelen listeden).
        // Ancak filtreleme sonucu liste local variable. O yüzden en temizi ID ile bulmak veya tabloya hidden column eklemek.
        // Şimdilik tablodan görünenleri alıp, ID'leri comboboxlarda eşleştirmeye çalışalım.
        
        Etkinlik e = new Etkinlik();
        e.setId(id);
        e.setEtkinlikAdi((String) tableModel.getValueAt(row, 1));
        // Diğer alanlar dialog içinde set edilecek veya comboboxlardan seçilecek
        // Ancak tarih vs parse etmek lazım.
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            e.setTarih(sdf.parse((String) tableModel.getValueAt(row, 4)));
        } catch (Exception ex) {}
        
        e.setMekanAdi((String) tableModel.getValueAt(row, 5));
        e.setKategoriAdi((String) tableModel.getValueAt(row, 3));
        e.setKontenjan((int) tableModel.getValueAt(row, 6));
        // Ücret tabloda yokmuş, eklememiz lazım veya DB'den çekeceğiz.
        // En iyisi ID ile DB'den tek etkinlik çeken metod yazmak ama DAO'da yok.
        // Şimdilik ücreti 0 varsayalım veya kullanıcı girsin. 
        // Veya tabloya ekleyelim. Tablo modelinde columns array'ine Ucret eklemedik ama
        // Listeleme döngüsünde eklemedik.
        
        // Hızlı çözüm: Tablo modeline Ucret ekleyelim.
        // Ancak tablo yapısını değiştirmek yerine, düzenleme ekranında kullanıcının girmesini bekleyelim
        // veya mevcut değeri göstermek için DAO'ya getEtkinlik(id) ekleyelim.
        // DAO'ya metod eklemek daha temiz.
        
        showEventDialog(e);
    }

    private void showEventDialog(Etkinlik existingEvent) {
        String title = (existingEvent == null) ? "Yeni Etkinlik Ekle" : "Etkinliği Düzenle";
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(450, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        form.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;
        
        form.add(new JLabel("Etkinlik Adı:"), gbc);
        gbc.gridx = 1;
        JTextField tAd = new JTextField(20);
        StyleHelper.styleTextField(tAd);
        if (existingEvent != null) tAd.setText(existingEvent.getEtkinlikAdi());
        form.add(tAd, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Kategori:"), gbc);
        gbc.gridx = 1;
        JComboBox<Kategori> cbKat = new JComboBox<>();
        for (Kategori k : etkinlikDAO.getKategoriler()) {
            cbKat.addItem(k);
            if (existingEvent != null && k.getKategoriAdi().equals(existingEvent.getKategoriAdi())) {
                cbKat.setSelectedItem(k);
            }
        }
        cbKat.setBackground(Color.WHITE);
        form.add(cbKat, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Mekan:"), gbc);
        gbc.gridx = 1;
        JComboBox<Mekan> cbMekan = new JComboBox<>();
        try (Connection conn = DbHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Mekanlar")) {
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                Mekan m = new Mekan(rs.getInt("Id"), rs.getString("MekanAdi"), rs.getString("Adres"), rs.getInt("SehirId"));
                cbMekan.addItem(m);
                if (existingEvent != null && m.getMekanAdi().equals(existingEvent.getMekanAdi())) {
                    cbMekan.setSelectedItem(m); // Tam eşitlik için equals override lazım ama şimdilik name check
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        
        cbMekan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Mekan) {
                    setText(((Mekan)value).getMekanAdi());
                }
                return this;
            }
        });
        
        // Mekan seçimini düzeltmek için loop (Çünkü yeni nesneler oluşturduk)
        if (existingEvent != null) {
            for (int i=0; i<cbMekan.getItemCount(); i++) {
                if (cbMekan.getItemAt(i).getMekanAdi().equals(existingEvent.getMekanAdi())) {
                    cbMekan.setSelectedIndex(i);
                    break;
                }
            }
        }
        
        cbMekan.setBackground(Color.WHITE);
        form.add(cbMekan, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Tarih (yyyy-MM-dd HH:mm):"), gbc);
        gbc.gridx = 1;
        JTextField tTarih = new JTextField("2026-01-01 20:00");
        StyleHelper.styleTextField(tTarih);
        if (existingEvent != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            tTarih.setText(sdf.format(existingEvent.getTarih()));
        }
        form.add(tTarih, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Ücret:"), gbc);
        gbc.gridx = 1;
        JTextField tUcret = new JTextField("0.0");
        StyleHelper.styleTextField(tUcret);
        // Ücret existingEvent'te yoksa (tablodan gelmediyse) varsayılan 0 kalır.
        // Ama kullanıcı düzenlerken girebilir.
        form.add(tUcret, gbc);

        gbc.gridx = 0; gbc.gridy++;
        form.add(new JLabel("Kontenjan:"), gbc);
        gbc.gridx = 1;
        JTextField tKont = new JTextField("100");
        StyleHelper.styleTextField(tKont);
        if (existingEvent != null) tKont.setText(String.valueOf(existingEvent.getKontenjan()));
        form.add(tKont, gbc);

        dialog.add(form, BorderLayout.CENTER);

        JButton btnKaydet = new JButton("KAYDET");
        StyleHelper.styleButton(btnKaydet, StyleHelper.SUCCESS_COLOR);
        btnKaydet.addActionListener(e -> {
            try {
                Etkinlik et = new Etkinlik();
                if (existingEvent != null) et.setId(existingEvent.getId()); // ID set et
                
                et.setEtkinlikAdi(tAd.getText());
                et.setKategoriId(((Kategori)cbKat.getSelectedItem()).getId());
                et.setMekanId(((Mekan)cbMekan.getSelectedItem()).getId());
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                et.setTarih(sdf.parse(tTarih.getText()));
                et.setUcret(Double.parseDouble(tUcret.getText()));
                et.setKontenjan(Integer.parseInt(tKont.getText()));

                boolean success;
                if (existingEvent == null) {
                    success = etkinlikDAO.etkinlikEkle(et, admin.getId());
                } else {
                    success = etkinlikDAO.etkinlikGuncelle(et, admin.getId());
                }

                if (success) {
                    JOptionPane.showMessageDialog(dialog, "İşlem başarılı!");
                    loadEvents();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Hata oluştu.");
                }
            } catch (ParseException | NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Format hatası: " + ex.getMessage());
            }
        });
        
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(new EmptyBorder(10, 10, 20, 10));
        btnPanel.add(btnKaydet);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JPanel createLoglarPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel lblHeader = new JLabel("Sistem Logları");
        lblHeader.setFont(StyleHelper.FONT_TITLE);
        lblHeader.setForeground(StyleHelper.DARK_BG);
        panel.add(lblHeader, BorderLayout.NORTH);

        String[] columns = {"ID", "Kullanıcı", "İşlem", "Detay", "Tarih"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        List<Object[]> logs = new dao.LogDAO().tumLoglariGetir();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        for (Object[] row : logs) {
            // Tarih formatla
            if (row[4] != null) row[4] = sdf.format(row[4]);
            model.addRow(row);
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(StyleHelper.FONT_NORMAL);
        table.getTableHeader().setFont(StyleHelper.FONT_BOLD);
        table.setEnabled(false);
        
        // Sütun genişlikleri
        table.getColumnModel().getColumn(0).setPreferredWidth(50); // ID
        table.getColumnModel().getColumn(1).setPreferredWidth(150); // Kullanıcı
        table.getColumnModel().getColumn(2).setPreferredWidth(150); // İşlem
        table.getColumnModel().getColumn(3).setPreferredWidth(400); // Detay
        table.getColumnModel().getColumn(4).setPreferredWidth(150); // Tarih
        
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(new Color(230, 230, 230), 1));
        
        // İçerik paneli
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(StyleHelper.BACKGROUND_COLOR);
        content.setBorder(new EmptyBorder(20, 0, 0, 0));
        content.add(sp, BorderLayout.CENTER);

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }
}
