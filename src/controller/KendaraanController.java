package controller;

import model.Kendaraan;
import model.Pelanggan;
import model.UserSession;
import service.KendaraanService;
import service.KendaraanServiceImpl;
import service.PelangganService;
import service.PelangganServiceImpl;
import view.KendaraanFormDialog;
import view.KendaraanPanel;
import worker.KendaraanWorker;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class KendaraanController {
    private static final String MODUL_KEY = "kendaraan";

    private final KendaraanPanel panel;
    private final KendaraanService kendaraanService;
    private final PelangganService pelangganService;

    public KendaraanController(KendaraanPanel panel) {
        this(panel, new KendaraanServiceImpl(), new PelangganServiceImpl());
    }

    public KendaraanController(KendaraanPanel panel,
                               KendaraanService kendaraanService,
                               PelangganService pelangganService) {
        this.panel = panel;
        this.kendaraanService = kendaraanService;
        this.pelangganService = pelangganService;
        applyPermissions();
        initController();
    }

    private void applyPermissions() {
        panel.applyPermissions(
                UserSession.can(MODUL_KEY, "tambah"),
                UserSession.can(MODUL_KEY, "ubah"),
                UserSession.can(MODUL_KEY, "hapus")
        );
    }

    private void initController() {
        panel.getBtnCari().addActionListener(e -> loadData());
        panel.getTxtPencarian().addActionListener(e -> loadData());
        panel.getBtnRefresh().addActionListener(e -> loadData());
        panel.getBtnTambah().addActionListener(e -> openTambahDialog());
        panel.getBtnEdit().addActionListener(e -> openEditDialog());
        panel.getBtnHapus().addActionListener(e -> hapusKendaraan());

        panel.getTableKendaraan().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && panel.getTableKendaraan().getSelectedRow() >= 0
                        && UserSession.can(MODUL_KEY, "ubah")) {
                    openEditDialog();
                }
            }
        });
    }

    public void loadData() {
        String keyword = panel.getTxtPencarian().getText().trim();
        panel.setLoading(true, "Memuat data kendaraan...");

        new KendaraanWorker(
                kendaraanService,
                keyword,
                null,
                list -> {
                    panel.getTableModel().setListKendaraan(list);
                    int total = list == null ? 0 : list.size();
                    panel.setLoading(false, "Menampilkan " + total + " kendaraan");
                },
                error -> {
                    panel.setLoading(false, "Gagal memuat data");
                    showError("Gagal memuat data kendaraan:\n" + error.getMessage());
                }
        ).execute();
    }

    private void openTambahDialog() {
        if (!UserSession.can(MODUL_KEY, "tambah")) {
            showWarning("Anda tidak memiliki izin menambah data kendaraan.");
            return;
        }

        KendaraanFormDialog dialog = createFormDialogWithOwners(null);
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }

        Kendaraan baru = dialog.getKendaraan();
        panel.setLoading(true, "Menyimpan data kendaraan...");
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return kendaraanService.create(baru);
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(panel, "Data kendaraan berhasil ditambahkan.",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } catch (InterruptedException | ExecutionException e) {
                    panel.setLoading(false, "Gagal menyimpan data");
                    showError("Gagal menambahkan kendaraan:\n" + unwrapMessage(e));
                }
            }
        }.execute();
    }

    private void openEditDialog() {
        if (!UserSession.can(MODUL_KEY, "ubah")) {
            showWarning("Anda tidak memiliki izin mengubah data kendaraan.");
            return;
        }

        Kendaraan selected = getSelectedKendaraan();
        if (selected == null) {
            return;
        }

        KendaraanFormDialog dialog = createFormDialogWithOwners(selected);
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }

        Kendaraan updated = dialog.getKendaraan();
        panel.setLoading(true, "Memperbarui data kendaraan...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                kendaraanService.update(updated);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(panel, "Data kendaraan berhasil diperbarui.",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } catch (InterruptedException | ExecutionException e) {
                    panel.setLoading(false, "Gagal memperbarui data");
                    showError("Gagal memperbarui kendaraan:\n" + unwrapMessage(e));
                }
            }
        }.execute();
    }

    private KendaraanFormDialog createFormDialogWithOwners(Kendaraan existing) {
        Window owner = SwingUtilities.getWindowAncestor(panel);
        KendaraanFormDialog dialog = new KendaraanFormDialog(owner, existing);

        new SwingWorker<List<Pelanggan>, Void>() {
            @Override
            protected List<Pelanggan> doInBackground() throws Exception {
                return pelangganService.getAll("");
            }

            @Override
            protected void done() {
                try {
                    dialog.setPelangganOptions(get());
                } catch (InterruptedException | ExecutionException e) {
                    dialog.setPelangganError(unwrapMessage(e));
                }
            }
        }.execute();

        return dialog;
    }

    private void hapusKendaraan() {
        if (!UserSession.can(MODUL_KEY, "hapus")) {
            showWarning("Anda tidak memiliki izin menghapus data kendaraan.");
            return;
        }

        Kendaraan selected = getSelectedKendaraan();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                panel,
                "Hapus kendaraan \"" + selected.getNoPolisi() + " (" + selected.getMerek() + " " + selected.getTipe() + ")\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        panel.setLoading(true, "Menghapus data kendaraan...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                kendaraanService.delete(selected.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(panel, "Data kendaraan berhasil dihapus.",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } catch (InterruptedException | ExecutionException e) {
                    panel.setLoading(false, "Gagal menghapus data");
                    showError("Gagal menghapus kendaraan:\n" + unwrapMessage(e));
                }
            }
        }.execute();
    }

    private Kendaraan getSelectedKendaraan() {
        int row = panel.getTableKendaraan().getSelectedRow();
        Kendaraan k = panel.getTableModel().getKendaraan(row);
        if (k == null) {
            showWarning("Pilih salah satu data kendaraan pada tabel terlebih dahulu.");
        }
        return k;
    }

    private String unwrapMessage(Throwable e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        return cause.getMessage() != null ? cause.getMessage() : cause.getClass().getSimpleName();
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(panel, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(panel, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
