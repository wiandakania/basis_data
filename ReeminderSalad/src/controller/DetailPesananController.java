package controller;

import dao.DetailPesananDAO;
import java.util.List;
import model.DetailPesanan;
import util.ValidationUtil;

public class DetailPesananController {

    private final DetailPesananDAO dao = new DetailPesananDAO();

    /** -1 kosong, -3 kuantitas/harga tidak valid (sesuai CHECK di tabel), selain itu null. */
    private Integer cek(DetailPesanan d) {
        if (ValidationUtil.isNullOrEmpty(d.getIdPesanan())
                || ValidationUtil.isNullOrEmpty(d.getKodeMenu())) {
            return -1;
        }
        if (d.getKuantitas() == null || d.getKuantitas() <= 0
                || d.getHargaSatuan() == null || d.getHargaSatuan().signum() < 0) {
            return -3;
        }
        return null;
    }

    public int create(DetailPesanan d) {
        Integer e = cek(d);
        return e != null ? e : dao.create(d);
    }

    public int update(DetailPesanan d) {
        Integer e = cek(d);
        return e != null ? e : dao.update(d);
    }

    public int delete(String idPesanan, String kodeMenu) {
        if (ValidationUtil.isNullOrEmpty(idPesanan) || ValidationUtil.isNullOrEmpty(kodeMenu)) {
            return -1;
        }
        return dao.delete(new String[]{idPesanan, kodeMenu});
    }

    public List<DetailPesanan> getAll() { return dao.getAll(); }

    public List<DetailPesanan> search(String keyword) {
        return ValidationUtil.isNullOrEmpty(keyword) ? dao.getAll() : dao.search(keyword.trim());
    }

    public List<Object[]> getMenuTerlaris() { return dao.getMenuTerlaris(); }
}
