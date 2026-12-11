package controller;

import dao.PelangganDAO;
import java.util.List;
import model.Pelanggan;
import util.ValidationUtil;

/** Kode hasil: 1 berhasil, 0 gagal, -1 input kosong, -2 duplikat/FK, -3 format tidak valid. */
public class PelangganController {

    private final PelangganDAO dao = new PelangganDAO();

    private boolean kosong(Pelanggan p) {
        return ValidationUtil.isNullOrEmpty(p.getIdPelanggan())
                || ValidationUtil.isNullOrEmpty(p.getNamaPelanggan())
                || ValidationUtil.isNullOrEmpty(p.getStatusMember());
    }

    public int create(Pelanggan p) { return kosong(p) ? -1 : dao.create(p); }

    public int update(Pelanggan p) { return kosong(p) ? -1 : dao.update(p); }

    public int delete(String id) { return ValidationUtil.isNullOrEmpty(id) ? -1 : dao.delete(id); }

    public List<Pelanggan> getAll() { return dao.getAll(); }

    public List<Pelanggan> search(String keyword) {
        return ValidationUtil.isNullOrEmpty(keyword) ? dao.getAll() : dao.search(keyword.trim());
    }
}
