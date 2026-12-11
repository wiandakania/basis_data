package controller;

import dao.PesananDAO;
import java.util.List;
import model.Pesanan;
import util.ValidationUtil;

public class PesananController {

    private final PesananDAO dao = new PesananDAO();

    /** -1 kosong, -3 tanggal tidak valid, selain itu null. */
    private Integer cek(Pesanan p) {
        if (ValidationUtil.isNullOrEmpty(p.getIdPesanan())
                || ValidationUtil.isNullOrEmpty(p.getIdPelanggan())
                || ValidationUtil.isNullOrEmpty(p.getIdStaff())) {
            return -1;
        }
        if (p.getTanggal() == null) {
            return -3;
        }
        return null;
    }

    public int create(Pesanan p) {
        Integer e = cek(p);
        return e != null ? e : dao.create(p);
    }

    public int update(Pesanan p) {
        Integer e = cek(p);
        return e != null ? e : dao.update(p);
    }

    public int delete(String id) { return ValidationUtil.isNullOrEmpty(id) ? -1 : dao.delete(id); }

    public List<Pesanan> getAll() { return dao.getAll(); }

    public List<Pesanan> search(String keyword) {
        return ValidationUtil.isNullOrEmpty(keyword) ? dao.getAll() : dao.search(keyword.trim());
    }
}
