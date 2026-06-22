package com.music.repository;

import com.music.entity.TrackAdd;
import com.music.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

/** Repository для добавлений треков в коллекцию пользователя. */
public class TrackAddRepository extends GenericRepository<TrackAdd, Integer> {

    public TrackAddRepository() { super(TrackAdd.class); }

    public List<TrackAdd> findByUser(int userId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                    "FROM TrackAdd ta WHERE ta.user.id = :userId ORDER BY ta.addTime DESC",
                    TrackAdd.class).setParameter("userId", userId).getResultList();
        }
    }
}
