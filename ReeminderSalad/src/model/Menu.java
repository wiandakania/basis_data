package controller;

import dao.MenuDAO;
import java.util.List;
import model.Menu;
import util.ValidationUtil;

public class MenuController {

    private final MenuDAO dao = new MenuDAO();

    private boolean kosong(Menu m) {
        return ValidationUtil.isNullOrEmpty(m.getKodeMenu())
                || ValidationUtil.isNullOrEmpty(m.getNamaMenu());
    }

    public int create(Menu m) { return kosong(m) ? -1 : dao.create(m); }

    public int update(Menu m) { return kosong(m) ? -1 : dao.update(m); }

    public int delete(String kode) { return ValidationUtil.isNullOrEmpty(kode) ? -1 : dao.delete(kode); }

    public List<Menu> getAll() { return dao.getAll(); }

    public List<Menu> search(String keyword) {
        return ValidationUtil.isNullOrEmpty(keyword) ? dao.getAll() : dao.search(keyword.trim());
    }
}
