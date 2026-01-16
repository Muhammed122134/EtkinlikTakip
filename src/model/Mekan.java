package model;

public class Mekan {
    private int id;
    private String mekanAdi;
    private String adres;
    private int sehirId;

    public Mekan(int id, String mekanAdi, String adres, int sehirId) {
        this.id = id;
        this.mekanAdi = mekanAdi;
        this.adres = adres;
        this.sehirId = sehirId;
    }

    public int getId() { return id; }
    public String getMekanAdi() { return mekanAdi; }
    public String getAdres() { return adres; }
    public int getSehirId() { return sehirId; }
}
