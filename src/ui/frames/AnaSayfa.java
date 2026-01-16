package ui.frames;

import dao.BiletDAO;
import dao.EtkinlikDAO;
import dao.KullaniciDAO;
import model.Bilet;
import model.Etkinlik;
import model.Kategori;
import model.Kullanici;
import model.Sehir;
import ui.components.StyleHelper;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class AnaSayfa extends JFrame {
    private Kullanici kullanici;
    private EtkinlikDAO etkinlikDAO;
    private BiletDAO biletDAO;
    private KullaniciDAO kullaniciDAO;

    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    
    // Filtreler
    private JComboBox<String> cmbKategori;
    private JComboBox<String> cmbSehir;
    private JTextField txtArama;

    public AnaSayfa(Kullanici kullanici) {
        this.kullanici = kullanici;
        this.etkinlikDAO = new EtkinlikDAO();
        this.biletDAO = new BiletDAO();
        this.kullaniciDAO = new KullaniciDAO();

        setTitle("Etkinlik Bilet Sistemi - Kullanıcı Paneli");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // Main Content Area
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Color.WHITE);

        // Sayfaları Ekle
        mainContentPanel.add(createEtkinliklerPanel(), "AnaSayfa");
        mainContentPanel.add(createBiletlerimPanel(), "Biletlerim");
        mainContentPanel.add(createProfilPanel(), "Profil");

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(44, 62, 80)); // Koyu Lacivert
        sidebar.setPreferredSize(new Dimension(250, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblBaslik = new JLabel("ETKİNLİK DÜNYASI");
        lblBaslik.setForeground(Color.WHITE);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblBaslik);
        
        sidebar.add(Box.createRigidArea(new Dimension(0, 40)));

        JButton btnAnaSayfa = createSidebarButton("Ana Sayfa", "AnaSayfa");
        JButton btnBiletlerim = createSidebarButton("Biletlerim", "Biletlerim");
        JButton btnProfil = createSidebarButton("Profil", "Profil");
        JButton btnCikis = createSidebarButton("Çıkış Yap", "Cikis");

        sidebar.add(btnAnaSayfa);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
        sidebar.add(btnBiletlerim);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
        sidebar.add(btnProfil);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnCikis);

        return sidebar;
    }

    private JButton createSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(44, 62, 80));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addActionListener(e -> {
            if (cardName.equals("Cikis")) {
                new GirisEkrani().setVisible(true);
                this.dispose();
            } else {
                if (cardName.equals("Biletlerim")) {
                    // Biletlerim sayfasına geçerken yenilemek gerekebilir
                    mainContentPanel.add(createBiletlerimPanel(), "Biletlerim");
                }
                cardLayout.show(mainContentPanel, cardName);
            }
        });
        return btn;
    }

    private JPanel createEtkinliklerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BACKGROUND_COLOR);

        // --- ÜST PANEL (BAŞLIK + FİLTRELER) ---
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setBackground(Color.WHITE);
        topContainer.setBorder(new CompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(20, 30, 20, 30)
        ));

        // 1. Satır: Başlık
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setBackground(Color.WHITE);
        
        JLabel lblBaslik = new JLabel("Etkinlikleri Keşfet");
        lblBaslik.setFont(StyleHelper.FONT_TITLE);
        lblBaslik.setForeground(StyleHelper.DARK_BG);
        titlePanel.add(lblBaslik);
        
        topContainer.add(titlePanel);
        topContainer.add(Box.createRigidArea(new Dimension(0, 20))); // Başlık ile filtreler arası boşluk

        // 2. Satır: Filtreler (GridBagLayout ile düzenli hizalama)
        JPanel filtersPanel = new JPanel(new GridBagLayout());
        filtersPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 15); // Bileşenler arası boşluk
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.WEST;

        // Arama
        gbc.gridx = 0; gbc.weightx = 0.3;
        filtersPanel.add(createFilterLabel("Etkinlik Ara"), gbc);
        
        gbc.gridy = 1;
        txtArama = new JTextField();
        StyleHelper.styleTextField(txtArama);
        txtArama.setPreferredSize(new Dimension(150, 40));
        filtersPanel.add(txtArama, gbc);

        // Kategori
        gbc.gridy = 0; gbc.gridx = 1; gbc.weightx = 0.2;
        filtersPanel.add(createFilterLabel("Kategori"), gbc);

        gbc.gridy = 1;
        cmbKategori = new JComboBox<>();
        cmbKategori.addItem("Tüm Kategoriler");
        for (Kategori k : etkinlikDAO.getKategoriler()) cmbKategori.addItem(k.getKategoriAdi());
        styleComboBox(cmbKategori);
        filtersPanel.add(cmbKategori, gbc);

        // Şehir
        gbc.gridy = 0; gbc.gridx = 2; gbc.weightx = 0.2;
        filtersPanel.add(createFilterLabel("Şehir"), gbc);

        gbc.gridy = 1;
        cmbSehir = new JComboBox<>();
        cmbSehir.addItem("Tüm Şehirler");
        for (Sehir s : etkinlikDAO.getSehirler()) cmbSehir.addItem(s.getSehirAdi());
        styleComboBox(cmbSehir);
        filtersPanel.add(cmbSehir, gbc);

        // Butonlar
        gbc.gridy = 1; gbc.gridx = 3; gbc.weightx = 0.1;
        JButton btnFiltrele = new JButton("FİLTRELE");
        StyleHelper.styleButton(btnFiltrele, StyleHelper.PRIMARY_COLOR);
        btnFiltrele.setPreferredSize(new Dimension(100, 40));
        filtersPanel.add(btnFiltrele, gbc);

        gbc.gridx = 4; gbc.weightx = 0.1;
        gbc.insets = new Insets(0, 0, 0, 0); // Son eleman
        JButton btnTemizle = new JButton("TEMİZLE");
        StyleHelper.styleButton(btnTemizle, StyleHelper.SECONDARY_COLOR);
        btnTemizle.setPreferredSize(new Dimension(100, 40));
        filtersPanel.add(btnTemizle, gbc);

        topContainer.add(filtersPanel);
        panel.add(topContainer, BorderLayout.NORTH);

        // --- ETKİNLİK LİSTESİ ---
        JPanel eventsContainer = new JPanel(new GridLayout(0, 3, 25, 25)); // Boşlukları artırdım
        eventsContainer.setBackground(StyleHelper.BACKGROUND_COLOR);
        eventsContainer.setBorder(new EmptyBorder(30, 30, 30, 30));

        JScrollPane scrollPane = new JScrollPane(eventsContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(StyleHelper.BACKGROUND_COLOR);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Etkinlikleri Yükle
        Runnable loadEvents = () -> {
            eventsContainer.removeAll();
            String k = (String) cmbKategori.getSelectedItem();
            String s = (String) cmbSehir.getSelectedItem();
            String a = txtArama.getText();
            
            List<Etkinlik> etkinlikler = etkinlikDAO.filtrele(s, k, a);
            for (Etkinlik et : etkinlikler) {
                eventsContainer.add(createEventCard(et));
            }
            // Boş kalırsa düzen bozulmasın diye dummy paneller eklemiyorum, Grid Layout halleder
            eventsContainer.revalidate();
            eventsContainer.repaint();
        };

        btnFiltrele.addActionListener(e -> loadEvents.run());
        btnTemizle.addActionListener(e -> {
            txtArama.setText("");
            cmbKategori.setSelectedIndex(0);
            cmbSehir.setSelectedIndex(0);
            loadEvents.run();
        });

        loadEvents.run(); // İlk yükleme

        return panel;
    }

    private JLabel createFilterLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(Color.GRAY);
        lbl.setBorder(new EmptyBorder(0, 0, 5, 0));
        return lbl;
    }

    private void styleComboBox(JComboBox<?> cmb) {
        cmb.setBackground(Color.WHITE);
        cmb.setFont(StyleHelper.FONT_NORMAL);
        cmb.setPreferredSize(new Dimension(150, 40));
        ((JComponent) cmb.getRenderer()).setBorder(new EmptyBorder(5, 10, 5, 10));
    }

    private JPanel createEventCard(Etkinlik et) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        // Kart gölgesi hissi vermek için border
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(0, 0, 0, 0)
        ));
        card.setPreferredSize(new Dimension(280, 400)); // Biraz daha büyüttüm

        // Renkli kutu (Kategori Rengi)
        JPanel colorBox = new JPanel(new GridBagLayout());
        Color catColor = getCategoryColor(et.getKategoriAdi());
        colorBox.setBackground(catColor);
        colorBox.setPreferredSize(new Dimension(280, 150));
        colorBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        
        JLabel lblKategori = new JLabel(et.getKategoriAdi().toUpperCase());
        lblKategori.setForeground(Color.WHITE);
        lblKategori.setFont(new Font("Segoe UI", Font.BOLD, 24));
        // Kategori yazısına hafif gölge
        lblKategori.setBorder(new EmptyBorder(0,0,0,0));
        colorBox.add(lblKategori);

        card.add(colorBox);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        contentPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Bilgiler
        JLabel lblAd = new JLabel("<html><center>" + et.getEtkinlikAdi() + "</center></html>");
        lblAd.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAd.setForeground(StyleHelper.TEXT_COLOR);
        lblAd.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(lblAd);

        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Tarih ve Mekan
        JPanel infoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        infoRow.setBackground(Color.WHITE);
        
        JLabel lblTarih = new JLabel(new SimpleDateFormat("dd MMM HH:mm").format(et.getTarih()));
        lblTarih.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTarih.setForeground(Color.GRAY);
        
        infoRow.add(lblTarih);
        contentPanel.add(infoRow);
        
        JLabel lblMekan = new JLabel(et.getSehirAdi() + ", " + et.getMekanAdi());
        lblMekan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMekan.setForeground(Color.GRAY);
        lblMekan.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(lblMekan);

        contentPanel.add(Box.createVerticalGlue()); // Fiyatı aşağı itmek için
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Fiyat
        JLabel lblFiyat = new JLabel(et.getUcret() + " ₺");
        lblFiyat.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblFiyat.setForeground(StyleHelper.DARK_BG); // Fiyat rengi standart koyu renk
        lblFiyat.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(lblFiyat);

        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton btnAl = new JButton("BİLET AL");
        StyleHelper.styleButton(btnAl, StyleHelper.PRIMARY_COLOR); // Buton rengi standart (Primary)
        btnAl.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnAl.setMaximumSize(new Dimension(200, 45));
        btnAl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        btnAl.addActionListener(e -> {
            // ... (Satın alma mantığı aynı)
            JSpinner spinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
            JPanel pnl = new JPanel();
            pnl.add(new JLabel("Bilet Adedi:"));
            pnl.add(spinner);
            
            int option = JOptionPane.showConfirmDialog(this, pnl, "Bilet Adedi Seçin", JOptionPane.OK_CANCEL_OPTION);
            
            if (option == JOptionPane.OK_OPTION) {
                int adet = (int) spinner.getValue();
                double toplamTutar = adet * et.getUcret();
                
                int confirm = JOptionPane.showConfirmDialog(this, 
                    et.getEtkinlikAdi() + " etkinliği için " + adet + " adet bilet alınacaktır.\n" +
                    "Toplam Tutar: " + toplamTutar + " TL\n\nOnaylıyor musunuz?",
                    "Ödeme Onayı", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    if (biletDAO.biletAl(kullanici.getId(), et.getId(), adet)) {
                        JOptionPane.showMessageDialog(this, adet + " adet bilet başarıyla alındı!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Bilet alınamadı. Yeterli kontenjan olmayabilir.");
                    }
                }
            }
        });
        
        contentPanel.add(btnAl);
        card.add(contentPanel);

        return card;
    }

    private Color getCategoryColor(String kategori) {
        if (kategori == null) return new Color(149, 165, 166); 
        
        switch (kategori.toLowerCase()) {
            case "konser": return new Color(155, 89, 182); // Amethyst
            case "tiyatro": return new Color(230, 126, 34); // Carrot
            case "sinema": return new Color(231, 76, 60); // Alizarin
            case "festival": return new Color(46, 204, 113); // Emerald
            case "seminer": return new Color(52, 152, 219); // Peter River
            case "spor": return new Color(52, 73, 94); // Wet Asphalt
            case "stand-up": return new Color(241, 196, 15); // Sun Flower
            case "workshop": return new Color(26, 188, 156); // Turquoise (Yeni)
            default: return new Color(149, 165, 166); // Concrete
        }
    }

    private JPanel createBiletlerimPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(StyleHelper.BACKGROUND_COLOR);
        
        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        headerPanel.setBackground(Color.WHITE);
        JLabel lblHeader = new JLabel("Biletlerim");
        lblHeader.setFont(StyleHelper.FONT_TITLE);
        headerPanel.add(lblHeader);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Content Scroll
        JPanel ticketsContainer = new JPanel();
        ticketsContainer.setLayout(new BoxLayout(ticketsContainer, BoxLayout.Y_AXIS));
        ticketsContainer.setBackground(StyleHelper.BACKGROUND_COLOR);
        ticketsContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        List<Bilet> biletler = biletDAO.kullaniciBiletleriniGetir(kullanici.getId());
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy HH:mm");

        for (Bilet b : biletler) {
            ticketsContainer.add(createTicketCard(b, sdf));
            ticketsContainer.add(Box.createRigidArea(new Dimension(0, 15)));
        }

        JScrollPane sp = new JScrollPane(ticketsContainer);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTicketCard(Bilet b, SimpleDateFormat sdf) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(15, 20, 15, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        // Sol: Etkinlik Bilgileri
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.setBackground(Color.WHITE);
        
        JLabel lblEvent = new JLabel(b.getEtkinlikAdi());
        lblEvent.setFont(StyleHelper.FONT_SUBTITLE);
        lblEvent.setForeground(StyleHelper.TEXT_COLOR);
        
        JLabel lblDetail = new JLabel(b.getMekanAdi() + "  |  " + sdf.format(b.getEtkinlikTarihi()));
        lblDetail.setFont(StyleHelper.FONT_NORMAL);
        lblDetail.setForeground(Color.GRAY);
        
        infoPanel.add(lblEvent);
        infoPanel.add(lblDetail);
        card.add(infoPanel, BorderLayout.CENTER);

        // Sağ: Durum ve Buton
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Color.WHITE);
        
        JLabel lblFiyat = new JLabel(b.getUcret() + " TL  ");
        lblFiyat.setFont(StyleHelper.FONT_BOLD);
        actionPanel.add(lblFiyat);

        if ("IPTAL".equals(b.getDurum())) {
            JLabel lblStatus = new JLabel("İPTAL EDİLDİ");
            lblStatus.setForeground(StyleHelper.DANGER_COLOR);
            lblStatus.setFont(StyleHelper.FONT_BOLD);
            actionPanel.add(lblStatus);
        } else {
            JButton btnIptal = new JButton("İptal Et");
            StyleHelper.styleButton(btnIptal, StyleHelper.DANGER_COLOR);
            btnIptal.setPreferredSize(new Dimension(100, 35));
            btnIptal.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnIptal.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(this, "Bileti iptal etmek istediğinize emin misiniz?", "İptal Onayı", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (biletDAO.biletIptalEt(b.getId())) {
                        JOptionPane.showMessageDialog(this, "Bilet iptal edildi.");
                        // Sayfayı yenile
                        mainContentPanel.add(createBiletlerimPanel(), "Biletlerim");
                        cardLayout.show(mainContentPanel, "Biletlerim");
                    }
                }
            });
            actionPanel.add(btnIptal);
        }
        
        card.add(actionPanel, BorderLayout.EAST);
        return card;
    }

    private JPanel createProfilPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(StyleHelper.BACKGROUND_COLOR);
        
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(new CompoundBorder(
            new LineBorder(new Color(230, 230, 230), 1),
            new EmptyBorder(30, 50, 30, 50)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Title
        JLabel lblTitle = new JLabel("Profil Bilgilerim");
        lblTitle.setFont(StyleHelper.FONT_TITLE);
        lblTitle.setForeground(StyleHelper.PRIMARY_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        container.add(lblTitle, gbc);
        
        // Fields
        gbc.gridwidth = 1;
        
        // Ad Soyad
        gbc.gridy++; gbc.gridx = 0;
        container.add(createLabel("Ad Soyad"), gbc);
        gbc.gridx = 1;
        JTextField txtAdSoyad = new JTextField(kullanici.getAd() + " " + kullanici.getSoyad(), 20);
        StyleHelper.styleTextField(txtAdSoyad);
        txtAdSoyad.setEditable(false);
        txtAdSoyad.setBackground(new Color(245, 245, 245));
        container.add(txtAdSoyad, gbc);

        // TC
        gbc.gridy++; gbc.gridx = 0;
        container.add(createLabel("TC Kimlik No"), gbc);
        gbc.gridx = 1;
        JTextField txtTc = new JTextField(kullanici.getTcNo(), 20);
        StyleHelper.styleTextField(txtTc);
        txtTc.setEditable(false);
        txtTc.setBackground(new Color(245, 245, 245));
        container.add(txtTc, gbc);

        // Email
        gbc.gridy++; gbc.gridx = 0;
        container.add(createLabel("E-Posta"), gbc);
        gbc.gridx = 1;
        JTextField txtEmail = new JTextField(kullanici.getEmail(), 20);
        StyleHelper.styleTextField(txtEmail);
        container.add(txtEmail, gbc);

        // Telefon
        gbc.gridy++; gbc.gridx = 0;
        container.add(createLabel("Telefon"), gbc);
        gbc.gridx = 1;
        JTextField txtTel = new JTextField(kullanici.getTelefon(), 20);
        StyleHelper.styleTextField(txtTel);
        container.add(txtTel, gbc);

        // Sifre
        gbc.gridy++; gbc.gridx = 0;
        container.add(createLabel("Şifre"), gbc);
        gbc.gridx = 1;
        JTextField txtSifre = new JTextField(kullanici.getSifre(), 20);
        StyleHelper.styleTextField(txtSifre);
        container.add(txtSifre, gbc);

        // Button
        gbc.gridy++; gbc.gridx = 1;
        JButton btnGuncelle = new JButton("BİLGİLERİ GÜNCELLE");
        StyleHelper.styleButton(btnGuncelle, StyleHelper.SUCCESS_COLOR);
        btnGuncelle.addActionListener(e -> {
             kullanici.setEmail(txtEmail.getText());
             kullanici.setTelefon(txtTel.getText());
             kullanici.setSifre(txtSifre.getText());
             
             if (kullaniciDAO.profilGuncelle(kullanici)) {
                 JOptionPane.showMessageDialog(this, "Profil bilgileriniz başarıyla güncellendi!");
             } else {
                 JOptionPane.showMessageDialog(this, "Güncelleme sırasında bir hata oluştu.");
             }
        });
        container.add(btnGuncelle, gbc);

        // Center the container
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(StyleHelper.BACKGROUND_COLOR);
        centerWrapper.add(container);
        
        wrapper.add(centerWrapper, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(StyleHelper.FONT_BOLD);
        l.setForeground(StyleHelper.TEXT_COLOR);
        return l;
    }
}
