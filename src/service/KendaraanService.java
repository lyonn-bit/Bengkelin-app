package service;

import model.Kendaraan;

import java.util.List;

public interface KendaraanService {
    List<Kendaraan> getAll(String keyword, Integer idPelanggan) throws Exception;

    int create(Kendaraan kendaraan) throws Exception;

    void update(Kendaraan kendaraan) throws Exception;

    void delete(int id) throws Exception;
}
