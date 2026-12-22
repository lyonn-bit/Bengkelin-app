package model;

public class Kendaraan {
    private int id;
    private int pelangganId; // Relasi ke tabel pelanggan
    private String noPolisi;
    private String merek;
    private String tipe;
    private String namaPemilik; // Untuk nampilin nama pemilik di tabel (hasil join database)

    // Constructor kosong
    public Kendaraan() {
    }

    // Constructor lengkap dengan nama pemilik
    public Kendaraan(int id, int pelangganId, String noPolisi, String merek, String tipe, String namaPemilik) {
        this.id = id;
        this.pelangganId = pelangganId;
        this.noPolisi = noPolisi;
        this.merek = merek;
        this.tipe = tipe;
        this.namaPemilik = namaPemilik;
    }

    // Constructor tanpa ID (untuk Insert baru)
    public Kendaraan(int pelangganId, String noPolisi, String merek, String tipe) {
        this.pelangganId = pelangganId;
        this.noPolisi = noPolisi;
        this.merek = merek;
        this.tipe = tipe;
    }

    // Getter dan Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPelangganId() {
        return pelangganId;
    }

    public void setPelangganId(int pelangganId) {
        this.pelangganId = pelangganId;
    }

    public String getNoPolisi() {
        return noPolisi;
    }

    public void setNoPolisi(String noPolisi) {
        this.noPolisi = noPolisi;
    }

    public String getMerek() {
        return merek;
    }

    public void setMerek(String merek) {
        this.merek = merek;
    }

    public String getTipe() {
        return tipe;
    }

    public void setTipe(String tipe) {
        this.tipe = tipe;
    }

    public String getNamaPemilik() {
        return namaPemilik;
    }

    public void setNamaPemilik(String namaPemilik) {
        this.namaPemilik = namaPemilik;
    }

    @Override
    public String toString() {
        return noPolisi + " · " + merek + " " + tipe;
    }
}