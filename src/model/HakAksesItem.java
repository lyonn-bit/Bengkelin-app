package model;

public class HakAksesItem {
    private int idAkses;
    private String role;
    private String modulKey;
    private boolean bolehLihat;
    private boolean bolehTambah;
    private boolean bolehUbah;
    private boolean bolehHapus;

    public HakAksesItem(int idAkses, String role, String modulKey,
                        boolean bolehLihat, boolean bolehTambah, boolean bolehUbah, boolean bolehHapus) {
        this.idAkses = idAkses;
        this.role = role;
        this.modulKey = modulKey;
        this.bolehLihat = bolehLihat;
        this.bolehTambah = bolehTambah;
        this.bolehUbah = bolehUbah;
        this.bolehHapus = bolehHapus;
    }

    public int getIdAkses() { return idAkses; }
    public String getRole() { return role; }
    public String getModulKey() { return modulKey; }
    public boolean isBolehLihat() { return bolehLihat; }
    public void setBolehLihat(boolean bolehLihat) { this.bolehLihat = bolehLihat; }
    public boolean isBolehTambah() { return bolehTambah; }
    public void setBolehTambah(boolean bolehTambah) { this.bolehTambah = bolehTambah; }
    public boolean isBolehUbah() { return bolehUbah; }
    public void setBolehUbah(boolean bolehUbah) { this.bolehUbah = bolehUbah; }
    public boolean isBolehHapus() { return bolehHapus; }
    public void setBolehHapus(boolean bolehHapus) { this.bolehHapus = bolehHapus; }
}