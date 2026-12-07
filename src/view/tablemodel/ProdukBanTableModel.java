package view.tablemodel;

import model.ProdukBan;

import javax.swing.table.AbstractTableModel;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProdukBanTableModel extends AbstractTableModel {
    private final String[] columns = {
            "ID", "Kode Ban", "Merk", "Ukuran", "Jenis", "Compound", "Harga Jual", "Stok", "Status Stok"
    };
    private final List<ProdukBan> items = new ArrayList<>();
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public void setItems(List<ProdukBan> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        fireTableDataChanged();
    }

    public ProdukBan getItemAt(int row) {
        if (row < 0 || row >= items.size()) return null;
        return items.get(row);
    }

    @Override
    public int getRowCount() { return items.size(); }

    @Override
    public int getColumnCount() { return columns.length; }

    @Override
    public String getColumnName(int column) { return columns[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        ProdukBan p = items.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> p.getIdBan();
            case 1 -> p.getKodeBan();
            case 2 -> p.getMerkBan();
            case 3 -> p.getUkuranBan();
            case 4 -> p.getJenisBan();
            case 5 -> p.getCompound();
            case 6 -> rupiahFormat.format(p.getHargaJual());
            case 7 -> p.getStok();
            case 8 -> p.getStatusStok();
            default -> "";
        };
    }
}