package com.music.repository;

import com.music.entity.Subscription;
import com.music.util.HibernateUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/** Repository для подписок. */
public class SubscriptionRepository extends GenericRepository<Subscription, Integer> {

    public SubscriptionRepository() { super(Subscription.class); }

    public Optional<Subscription> findByUser(int userId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            List<Subscription> result = em.createQuery(
                    "FROM Subscription s WHERE s.user.id = :userId",
                    Subscription.class).setParameter("userId", userId).setMaxResults(1).getResultList();
            return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
        }
    }
}
