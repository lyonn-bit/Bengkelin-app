package view.tablemodel;

import model.HakAksesItem;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class HakAksesTableModel extends AbstractTableModel {
    private final String[] columns = {"Role", "Modul", "Lihat", "Tambah", "Ubah", "Hapus"};
    private final List<HakAksesItem> items = new ArrayList<>();

    public void setItems(List<HakAksesItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        fireTableDataChanged();
    }

    public List<HakAksesItem> getItems() {
        return items;
    }

    @Override
    public int getRowCount() { return items.size(); }

    @Override
    public int getColumnCount() { return columns.length; }

    @Override
    public String getColumnName(int column) { return columns[column]; }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex >= 2 ? Boolean.class : String.class;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex >= 2;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        HakAksesItem item = items.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> item.getRole();
            case 1 -> item.getModulKey();
            case 2 -> item.isBolehLihat();
            case 3 -> item.isBolehTambah();
            case 4 -> item.isBolehUbah();
            case 5 -> item.isBolehHapus();
            default -> null;
        };
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (!(aValue instanceof Boolean val)) return;
        HakAksesItem item = items.get(rowIndex);
        switch (columnIndex) {
            case 2 -> item.setBolehLihat(val);
            case 3 -> item.setBolehTambah(val);
            case 4 -> item.setBolehUbah(val);
            case 5 -> item.setBolehHapus(val);
            default -> { return; }
        }
        fireTableCellUpdated(rowIndex, columnIndex);
    }
}