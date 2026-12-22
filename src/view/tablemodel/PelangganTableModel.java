package view.tablemodel;

import model.Pelanggan;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class PelangganTableModel extends AbstractTableModel {
    private final List<Pelanggan> listPelanggan = new ArrayList<>();
    private final String[] columnNames = { "Nama", "Telepon", "Alamat", "No. Identitas" };

    public PelangganTableModel(List<Pelanggan> listPelanggan) {
        if (listPelanggan != null) {
            this.listPelanggan.addAll(listPelanggan);
        }
    }

    @Override
    public int getRowCount() {
        return listPelanggan.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Pelanggan p = listPelanggan.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return p.getNama();
            case 1:
                return p.getTelepon();
            case 2:
                return p.getAlamat();
            case 3:
                return p.getNoIdentitas();
            default:
                return null;
        }
    }

    public void setListPelanggan(List<Pelanggan> listPelanggan) {
        this.listPelanggan.clear();
        if (listPelanggan != null) {
            this.listPelanggan.addAll(listPelanggan);
        }
        fireTableDataChanged();
    }

    public Pelanggan getPelanggan(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= listPelanggan.size()) {
            return null;
        }
        return listPelanggan.get(rowIndex);
    }
}