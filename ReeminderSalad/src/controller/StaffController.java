package controller;

import dao.StaffDAO;
import java.util.List;
import model.Staff;
import util.ValidationUtil;

public class StaffController {

    private final StaffDAO dao = new StaffDAO();

    private boolean kosong(Staff s) {
        return ValidationUtil.isNullOrEmpty(s.getIdStaff())
                || ValidationUtil.isNullOrEmpty(s.getNamaStaff());
    }

    public int create(Staff s) { return kosong(s) ? -1 : dao.create(s); }

    public int update(Staff s) { return kosong(s) ? -1 : dao.update(s); }

    public int delete(String id) { return ValidationUtil.isNullOrEmpty(id) ? -1 : dao.delete(id); }

    public List<Staff> getAll() { return dao.getAll(); }

    public List<Staff> search(String keyword) {
        return ValidationUtil.isNullOrEmpty(keyword) ? dao.getAll() : dao.search(keyword.trim());
    }
}
