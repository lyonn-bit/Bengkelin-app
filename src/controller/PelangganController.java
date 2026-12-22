package controller;

import model.Kendaraan;
import model.Pelanggan;
import model.UserSession;
import service.KendaraanService;
import service.KendaraanServiceImpl;
import service.PelangganService;
import service.PelangganServiceImpl;
import view.PelangganDetailDialog;
import view.PelangganFormDialog;
import view.PelangganPanel;
import worker.PelangganWorker;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PelangganController {
    private static final String MODUL_KEY = "pelanggan";

    private final PelangganPanel panel;
    private final PelangganService pelangganService;
    private final KendaraanService kendaraanService;

    public PelangganController(PelangganPanel panel) {
        this(panel, new PelangganServiceImpl(), new KendaraanServiceImpl());
    }

    public PelangganController(PelangganPanel panel,
                               PelangganService pelangganService,
                               KendaraanService kendaraanService) {
        this.panel = panel;
        this.pelangganService = pelangganService;
        this.kendaraanService = kendaraanService;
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
        panel.getBtnHapus().addActionListener(e -> hapusPelanggan());
        panel.getBtnDetail().addActionListener(e -> openDetailDialog());

        panel.getTablePelanggan().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && panel.getTablePelanggan().getSelectedRow() >= 0) {
                    openDetailDialog();
                }
            }
        });
    }

    public void loadData() {
        String keyword = panel.getTxtPencarian().getText().trim();
        panel.setLoading(true, "Memuat data pelanggan...");

        new PelangganWorker(
                pelangganService,
                keyword,
                list -> {
                    panel.getTableModel().setListPelanggan(list);
                    int total = list == null ? 0 : list.size();
                    panel.setLoading(false, "Menampilkan " + total + " pelanggan");
                },
                error -> {
                    panel.setLoading(false, "Gagal memuat data");
                    showError("Gagal memuat data pelanggan:\n" + error.getMessage());
                }
        ).execute();
    }

    private void openTambahDialog() {
        if (!UserSession.can(MODUL_KEY, "tambah")) {
            showWarning("Anda tidak memiliki izin menambah data pelanggan.");
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(panel);
        PelangganFormDialog dialog = new PelangganFormDialog(owner, null);
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }

        Pelanggan baru = dialog.getPelanggan();
        panel.setLoading(true, "Menyimpan data pelanggan...");
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                return pelangganService.create(baru);
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(panel, "Data pelanggan berhasil ditambahkan.",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } catch (InterruptedException | ExecutionException e) {
                    panel.setLoading(false, "Gagal menyimpan data");
                    showError("Gagal menambahkan pelanggan:\n" + unwrapMessage(e));
                }
            }
        }.execute();
    }

    private void openEditDialog() {
        if (!UserSession.can(MODUL_KEY, "ubah")) {
            showWarning("Anda tidak memiliki izin mengubah data pelanggan.");
            return;
        }

        Pelanggan selected = getSelectedPelanggan();
        if (selected == null) {
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(panel);
        PelangganFormDialog dialog = new PelangganFormDialog(owner, selected);
        dialog.setVisible(true);
        if (!dialog.isSaved()) {
            return;
        }

        Pelanggan updated = dialog.getPelanggan();
        panel.setLoading(true, "Memperbarui data pelanggan...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                pelangganService.update(updated);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(panel, "Data pelanggan berhasil diperbarui.",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } catch (InterruptedException | ExecutionException e) {
                    panel.setLoading(false, "Gagal memperbarui data");
                    showError("Gagal memperbarui pelanggan:\n" + unwrapMessage(e));
                }
            }
        }.execute();
    }

    private void hapusPelanggan() {
        if (!UserSession.can(MODUL_KEY, "hapus")) {
            showWarning("Anda tidak memiliki izin menghapus data pelanggan.");
            return;
        }

        Pelanggan selected = getSelectedPelanggan();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                panel,
                "Hapus pelanggan \"" + selected.getNama() + "\"?\nData kendaraan terkait dapat ikut terhapus.",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        panel.setLoading(true, "Menghapus data pelanggan...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                pelangganService.delete(selected.getId());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(panel, "Data pelanggan berhasil dihapus.",
                            "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } catch (InterruptedException | ExecutionException e) {
                    panel.setLoading(false, "Gagal menghapus data");
                    showError("Gagal menghapus pelanggan:\n" + unwrapMessage(e));
                }
            }
        }.execute();
    }

    private void openDetailDialog() {
        Pelanggan selected = getSelectedPelanggan();
        if (selected == null) {
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(panel);
        PelangganDetailDialog dialog = new PelangganDetailDialog(owner, selected);

        new SwingWorker<List<Kendaraan>, Void>() {
            @Override
            protected List<Kendaraan> doInBackground() throws Exception {
                return kendaraanService.getAll("", selected.getId());
            }

            @Override
            protected void done() {
                try {
                    dialog.setKendaraanList(get());
                } catch (InterruptedException | ExecutionException e) {
                    dialog.setKendaraanError(unwrapMessage(e));
                }
            }
        }.execute();

        dialog.setVisible(true);
    }

    private Pelanggan getSelectedPelanggan() {
        int row = panel.getTablePelanggan().getSelectedRow();
        Pelanggan p = panel.getTableModel().getPelanggan(row);
        if (p == null) {
            showWarning("Pilih salah satu data pelanggan pada tabel terlebih dahulu.");
        }
        return p;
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
