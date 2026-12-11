package controller;

import dao.PembayaranDAO;
import java.math.BigDecimal;
import java.util.List;
import model.Pembayaran;
import util.ValidationUtil;

public class PembayaranController {

    private final PembayaranDAO dao = new PembayaranDAO();

    /** -1 kosong, -3 nominal/total tidak valid (sesuai CHECK di tabel), selain itu null. */
    private Integer cek(Pembayaran p) {
        if (ValidationUtil.isNullOrEmpty(p.getIdPembayaran())
                || ValidationUtil.isNullOrEmpty(p.getIdPesanan())
                || ValidationUtil.isNullOrEmpty(p.getJenisPembayaran())
                || ValidationUtil.isNullOrEmpty(p.getJenisDiskon())) {
            return -1;
        }
        if (p.getNominalDiskon() == null || p.getNominalDiskon().signum() < 0
                || p.getTotalPembayaran() == null || p.getTotalPembayaran().signum() < 0) {
            return -3;
        }
        return null;
    }

    public int create(Pembayaran p) {
        Integer e = cek(p);
        return e != null ? e : dao.create(p);
    }

    public int update(Pembayaran p) {
        Integer e = cek(p);
        return e != null ? e : dao.update(p);
    }

    public int delete(String id) { return ValidationUtil.isNullOrEmpty(id) ? -1 : dao.delete(id); }

    public List<Pembayaran> getAll() { return dao.getAll(); }

    public List<Pembayaran> search(String keyword) {
        return ValidationUtil.isNullOrEmpty(keyword) ? dao.getAll() : dao.search(keyword.trim());
    }

    public BigDecimal hitungSubtotal(String idPesanan) { return dao.hitungSubtotal(idPesanan); }

    public Object[] getRingkasan() { return dao.getRingkasan(); }
}
