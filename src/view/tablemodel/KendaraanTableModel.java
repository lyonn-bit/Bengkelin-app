package view.tablemodel;

import model.Kendaraan;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class KendaraanTableModel extends AbstractTableModel {
    private final List<Kendaraan> listKendaraan = new ArrayList<>();
    private final String[] columnNames = { "No. Polisi", "Merek", "Tipe", "Pemilik" };

    public KendaraanTableModel(List<Kendaraan> listKendaraan) {
        if (listKendaraan != null) {
            this.listKendaraan.addAll(listKendaraan);
        }
    }

    @Override
    public int getRowCount() {
        return listKendaraan.size();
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
        Kendaraan k = listKendaraan.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return k.getNoPolisi();
            case 1:
                return k.getMerek();
            case 2:
                return k.getTipe();
            case 3:
                return k.getNamaPemilik();
            default:
                return null;
        }
    }

    public void setListKendaraan(List<Kendaraan> listKendaraan) {
        this.listKendaraan.clear();
        if (listKendaraan != null) {
            this.listKendaraan.addAll(listKendaraan);
        }
        fireTableDataChanged();
    }

    public Kendaraan getKendaraan(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= listKendaraan.size()) {
            return null;
        }
        return listKendaraan.get(rowIndex);
    }
}