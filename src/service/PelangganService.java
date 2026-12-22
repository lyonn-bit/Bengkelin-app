package service;

import model.Pelanggan;

import java.util.List;

public interface PelangganService {
    List<Pelanggan> getAll(String keyword) throws Exception;

    Pelanggan getById(int id) throws Exception;

    int create(Pelanggan pelanggan) throws Exception;

    void update(Pelanggan pelanggan) throws Exception;

    void delete(int id) throws Exception;
}
