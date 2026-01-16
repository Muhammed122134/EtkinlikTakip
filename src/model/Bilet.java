package model;

import java.util.Date;

public class Bilet {
    private int id;
    private int kullaniciId;
    private int etkinlikId;
    private String etkinlikAdi; // Join ile
    private Date etkinlikTarihi; // Join ile
    private String mekanAdi; // Join ile
    private Date satinAlmaTarihi;
    private String durum;
    private double ucret; // Join ile

    public Bilet() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getKullaniciId() { return kullaniciId; }
    public void setKullaniciId(int kullaniciId) { this.kullaniciId = kullaniciId; }
    public int getEtkinlikId() { return etkinlikId; }
    public void setEtkinlikId(int etkinlikId) { this.etkinlikId = etkinlikId; }
    public String getEtkinlikAdi() { return etkinlikAdi; }
    public void setEtkinlikAdi(String etkinlikAdi) { this.etkinlikAdi = etkinlikAdi; }
    public Date getEtkinlikTarihi() { return etkinlikTarihi; }
    public void setEtkinlikTarihi(Date etkinlikTarihi) { this.etkinlikTarihi = etkinlikTarihi; }
    public String getMekanAdi() { return mekanAdi; }
    public void setMekanAdi(String mekanAdi) { this.mekanAdi = mekanAdi; }
    public Date getSatinAlmaTarihi() { return satinAlmaTarihi; }
    public void setSatinAlmaTarihi(Date satinAlmaTarihi) { this.satinAlmaTarihi = satinAlmaTarihi; }
    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
    public double getUcret() { return ucret; }
    public void setUcret(double ucret) { this.ucret = ucret; }
}
