package view.tablemodel;

import model.UserAccount;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class UserTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "Nama Lengkap", "Username", "Role", "Status"};
    private final List<UserAccount> items = new ArrayList<>();

    public void setItems(List<UserAccount> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        fireTableDataChanged();
    }

    public UserAccount getItemAt(int row) {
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
        UserAccount u = items.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> u.getIdUser();
            case 1 -> u.getNamaLengkap();
            case 2 -> u.getUsername();
            case 3 -> u.getRole();
            case 4 -> u.isStatusAktif() ? "Aktif" : "Nonaktif";
            default -> "";
        };
    }
}