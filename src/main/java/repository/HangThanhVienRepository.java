package repository;

import entity.HangThanhVien;
import org.hibernate.Session;
import util.HibernateConfig;

import java.util.List;

public class HangThanhVienRepository {
    public List<HangThanhVien> getAll() {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.createQuery("FROM HangThanhVien h ORDER BY h.soDemToiThieu", HangThanhVien.class).list();
        }
    }

    public HangThanhVien getOne(Long id) {
        try (Session session = HibernateConfig.getFACTORY().openSession()) {
            return session.find(HangThanhVien.class, id);
        }
    }
}
