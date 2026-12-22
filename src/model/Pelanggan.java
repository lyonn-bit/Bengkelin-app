package model;

public class Pelanggan {
    private int id;
    private String nama;
    private String telepon;
    private String alamat;
    private String noIdentitas;
    private String tanggalDaftar;

    // Constructor kosong
    public Pelanggan() {
    }

    // Constructor dengan parameter (tanpa tanggal daftar)
    public Pelanggan(int id, String nama, String telepon, String alamat, String noIdentitas) {
        this(id, nama, telepon, alamat, noIdentitas, null);
    }

    // Constructor lengkap (berguna saat ambil data dari DB/API)
    public Pelanggan(int id, String nama, String telepon, String alamat, String noIdentitas, String tanggalDaftar) {
        this.id = id;
        this.nama = nama;
        this.telepon = telepon;
        this.alamat = alamat;
        this.noIdentitas = noIdentitas;
        this.tanggalDaftar = tanggalDaftar;
    }

    // Constructor tanpa ID (biasanya dipakai saat Insert data baru)
    public Pelanggan(String nama, String telepon, String alamat, String noIdentitas) {
        this.nama = nama;
        this.telepon = telepon;
        this.alamat = alamat;
        this.noIdentitas = noIdentitas;
    }

    // Getter dan Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getTelepon() {
        return telepon;
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNoIdentitas() {
        return noIdentitas;
    }

    public void setNoIdentitas(String noIdentitas) {
        this.noIdentitas = noIdentitas;
    }

    public String getTanggalDaftar() {
        return tanggalDaftar;
    }

    public void setTanggalDaftar(String tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }

    @Override
    public String toString() {
        return (telepon == null || telepon.isBlank()) ? nama : nama + " — " + telepon;
    }
}