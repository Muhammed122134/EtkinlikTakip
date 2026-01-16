package model;

import java.util.Date;

public class Etkinlik {
    private int id;
    private String etkinlikAdi;
    private int kategoriId;
    private String kategoriAdi; // Join ile gelecek
    private int mekanId;
    private String mekanAdi; // Join ile gelecek
    private String sehirAdi; // Join ile gelecek
    private Date tarih;
    private double ucret;
    private int kontenjan;

    public Etkinlik() {}

    public Etkinlik(int id, String etkinlikAdi, int kategoriId, int mekanId, Date tarih, double ucret, int kontenjan) {
        this.id = id;
        this.etkinlikAdi = etkinlikAdi;
        this.kategoriId = kategoriId;
        this.mekanId = mekanId;
        this.tarih = tarih;
        this.ucret = ucret;
        this.kontenjan = kontenjan;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEtkinlikAdi() { return etkinlikAdi; }
    public void setEtkinlikAdi(String etkinlikAdi) { this.etkinlikAdi = etkinlikAdi; }
    public int getKategoriId() { return kategoriId; }
    public void setKategoriId(int kategoriId) { this.kategoriId = kategoriId; }
    public String getKategoriAdi() { return kategoriAdi; }
    public void setKategoriAdi(String kategoriAdi) { this.kategoriAdi = kategoriAdi; }
    public int getMekanId() { return mekanId; }
    public void setMekanId(int mekanId) { this.mekanId = mekanId; }
    public String getMekanAdi() { return mekanAdi; }
    public void setMekanAdi(String mekanAdi) { this.mekanAdi = mekanAdi; }
    public String getSehirAdi() { return sehirAdi; }
    public void setSehirAdi(String sehirAdi) { this.sehirAdi = sehirAdi; }
    public Date getTarih() { return tarih; }
    public void setTarih(Date tarih) { this.tarih = tarih; }
    public double getUcret() { return ucret; }
    public void setUcret(double ucret) { this.ucret = ucret; }
    public int getKontenjan() { return kontenjan; }
    public void setKontenjan(int kontenjan) { this.kontenjan = kontenjan; }
}
