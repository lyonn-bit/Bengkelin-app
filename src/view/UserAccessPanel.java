package view;

import controller.UserAccessController;
import model.HakAksesItem;
import model.UserAccount;
import model.UserSession;
import view.tablemodel.HakAksesTableModel;
import view.tablemodel.UserTableModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

public class UserAccessPanel extends JPanel {
    private final UserAccessController controller;
    private final UserTableModel userTableModel = new UserTableModel();
    private final HakAksesTableModel aksesTableModel = new HakAksesTableModel();

    private Integer selectedUserId = null;
    private final JTextField txtNama = new JTextField();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"Admin", "Kasir", "Mekanik", "Kepala_Toko"});
    private final JCheckBox chkAktif = new JCheckBox("Akun Aktif", true);

    private final JButton btnSimpanUser = new JButton("Simpan Pengguna");
    private final JButton btnResetUser = new JButton("Baru / Reset");
    private final JButton btnSimpanAkses = new JButton("Simpan Hak Akses");

    public UserAccessPanel() {
        this.controller = new UserAccessController(this);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manajemen Pengguna", buildUserTab());
        tabs.addTab("Manajemen Hak Akses", buildPermissionTab());
        add(tabs, BorderLayout.CENTER);

        applyPermissions();
        controller.loadUsers();
        controller.loadPermissions();
    }

    private JPanel buildUserTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTable tableUsers = new JTable(userTableModel);
        tableUsers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                UserAccount u = userTableModel.getItemAt(tableUsers.getSelectedRow());
                if (u != null) {
                    selectedUserId = u.getIdUser();
                    txtNama.setText(u.getNamaLengkap());
                    txtUsername.setText(u.getUsername());
                    txtPassword.setText("");
                    cmbRole.setSelectedItem(u.getRole());
                    chkAktif.setSelected(u.isStatusAktif());
                }
            }
        });
        panel.add(new JScrollPane(tableUsers), BorderLayout.CENTER);

        JPanel formCard = new JPanel(new BorderLayout(6, 6));
        formCard.setBorder(BorderFactory.createTitledBorder("Form Pengguna"));

        JPanel fields = new JPanel(new GridLayout(2, 5, 8, 6));
        fields.add(new JLabel("Nama Lengkap"));
        fields.add(new JLabel("Username"));
        fields.add(new JLabel("Password (kosongkan jika tidak ubah)"));
        fields.add(new JLabel("Role"));
        fields.add(new JLabel("Status"));

        fields.add(txtNama);
        fields.add(txtUsername);
        fields.add(txtPassword);
        fields.add(cmbRole);
        fields.add(chkAktif);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(btnResetUser);
        actions.add(btnSimpanUser);

        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(actions, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.SOUTH);

        btnResetUser.addActionListener(e -> clearUserForm());
        btnSimpanUser.addActionListener(e -> {
            Integer targetId = selectedUserId;
            if (targetId != null && !UserSession.can("users", "ubah")) {
                JOptionPane.showMessageDialog(this, "Anda tidak memiliki izin mengubah pengguna.");
                return;
            }
            if (targetId == null && !UserSession.can("users", "tambah")) {
                JOptionPane.showMessageDialog(this, "Anda tidak memiliki izin menambah pengguna.");
                return;
            }
            controller.saveOrUpdateUser(
                    targetId,
                    txtNama.getText(),
                    txtUsername.getText(),
                    new String(txtPassword.getPassword()),
                    String.valueOf(cmbRole.getSelectedItem()),
                    chkAktif.isSelected()
            );
        });

        return panel;
    }

    private JPanel buildPermissionTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTable tableAkses = new JTable(aksesTableModel);
        panel.add(new JScrollPane(tableAkses), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnSimpanAkses);
        panel.add(bottom, BorderLayout.SOUTH);

        btnSimpanAkses.addActionListener(e -> {
            if (!UserSession.can("users", "ubah")) {
                JOptionPane.showMessageDialog(this, "Anda tidak memiliki izin mengubah hak akses.");
                return;
            }
            controller.savePermissions(aksesTableModel.getItems());
        });

        return panel;
    }

    private void applyPermissions() {
        boolean canAdd = UserSession.can("users", "tambah");
        boolean canEdit = UserSession.can("users", "ubah");
        btnSimpanUser.setEnabled(canAdd || canEdit);
        btnSimpanAkses.setEnabled(canEdit);
    }

    public void setUsers(List<UserAccount> users) {
        userTableModel.setItems(users);
    }

    public void setPermissions(List<HakAksesItem> permissions) {
        aksesTableModel.setItems(permissions);
    }

    public void refreshData() {
        controller.loadUsers();
        controller.loadPermissions();
    }

    public void clearUserForm() {
        selectedUserId = null;
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
        chkAktif.setSelected(true);
    }
}