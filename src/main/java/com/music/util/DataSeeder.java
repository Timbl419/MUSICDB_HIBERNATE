package com.music.util;

import com.music.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Заполняет БД демо-данными — полный аналог insertDemoData() из
 * com.music.db.SchemaInitializer проекта MUSIC_JDBC.
 */
public final class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private DataSeeder() {}

    public static void seed() {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Long genresCount = em.createQuery("SELECT COUNT(g) FROM Genre g", Long.class).getSingleResult();
            if (genresCount > 0) {
                tx.commit();
                log.info("Демо-данные уже присутствуют, заполнение пропущено.");
                return;
            }

            // Жанры
            Genre rock = new Genre("Rock");
            Genre pop = new Genre("Pop");
            Genre jazz = new Genre("Jazz");
            Genre hipHop = new Genre("Hip-Hop");
            Genre classical = new Genre("Classical");
            Genre electronic = new Genre("Electronic");
            Genre rnb = new Genre("R&B");
            Genre metal = new Genre("Metal");
            List.of(rock, pop, jazz, hipHop, classical, electronic, rnb, metal).forEach(em::persist);

            // Исполнители
            Artist beatles = new Artist("The Beatles");
            Artist eminem = new Artist("Eminem");
            Artist milesDavis = new Artist("Miles Davis");
            Artist daftPunk = new Artist("Daft Punk");
            Artist beethoven = new Artist("Beethoven");
            Artist kendrick = new Artist("Kendrick Lamar");
            Artist radiohead = new Artist("Radiohead");
            Artist beyonce = new Artist("Beyoncé");
            List.of(beatles, eminem, milesDavis, daftPunk, beethoven, kendrick, radiohead, beyonce)
                    .forEach(em::persist);

            // Альбомы
            Album abbeyRoad = new Album((short) 1969, "Apple Records", "Abbey Road");
            Album eminemShow = new Album((short) 2002, "Shady/Aftermath", "The Eminem Show");
            Album kindOfBlue = new Album((short) 1959, "Columbia", "Kind of Blue");
            Album discovery = new Album((short) 2001, "Virgin/EMI", "Discovery");
            Album goodKidMaadCity = new Album((short) 2012, "Aftermath", "good kid, m.A.A.d city");
            Album okComputer = new Album((short) 1997, "Parlophone", "OK Computer");
            Album lemonade = new Album((short) 2016, "Parkwood/Columbia", "Lemonade");
            List.of(abbeyRoad, eminemShow, kindOfBlue, discovery, goodKidMaadCity, okComputer, lemonade)
                    .forEach(em::persist);

            em.flush();

            // Треки
            Track comeTogether     = new Track(rock, beatles, abbeyRoad, "Come Together", LocalTime.of(0, 4, 20));
            Track something        = new Track(rock, beatles, abbeyRoad, "Something", LocalTime.of(0, 3, 3));
            Track hereComesTheSun  = new Track(rock, beatles, abbeyRoad, "Here Comes the Sun", LocalTime.of(0, 3, 5));
            Track withoutMe        = new Track(hipHop, eminem, eminemShow, "Without Me", LocalTime.of(0, 4, 50));
            Track cleaninOutCloset = new Track(hipHop, eminem, eminemShow, "Cleanin' Out My Closet", LocalTime.of(0, 4, 57));
            Track singForMoment    = new Track(hipHop, eminem, eminemShow, "Sing for the Moment", LocalTime.of(0, 5, 40));
            Track soWhat           = new Track(jazz, milesDavis, kindOfBlue, "So What", LocalTime.of(0, 9, 22));
            Track blueInGreen      = new Track(jazz, milesDavis, kindOfBlue, "Blue in Green", LocalTime.of(0, 5, 37));
            Track oneMoreTime      = new Track(electronic, daftPunk, discovery, "One More Time", LocalTime.of(0, 3, 21));
            Track harderBetter     = new Track(electronic, daftPunk, discovery, "Harder Better Faster", LocalTime.of(0, 3, 45));
            Track swimmingPools    = new Track(hipHop, kendrick, goodKidMaadCity, "Swimming Pools", LocalTime.of(0, 5, 13));
            Track poeticJustice    = new Track(hipHop, kendrick, goodKidMaadCity, "Poetic Justice", LocalTime.of(0, 5, 1));
            Track karmaPolice      = new Track(rock, radiohead, okComputer, "Karma Police", LocalTime.of(0, 4, 23));
            Track noSurprises      = new Track(rock, radiohead, okComputer, "No Surprises", LocalTime.of(0, 3, 48));
            Track holdUp           = new Track(pop, beyonce, lemonade, "Hold Up", LocalTime.of(0, 3, 39));
            Track formation        = new Track(pop, beyonce, lemonade, "Formation", LocalTime.of(0, 3, 26));

            List<Track> tracks = List.of(
                    comeTogether, something, hereComesTheSun, withoutMe, cleaninOutCloset, singForMoment,
                    soWhat, blueInGreen, oneMoreTime, harderBetter, swimmingPools, poeticJustice,
                    karmaPolice, noSurprises, holdUp, formation);
            tracks.forEach(em::persist);

            // Пользователи
            User alice = new User("alice");
            User bob = new User("bob");
            User charlie = new User("charlie");
            User diana = new User("diana");
            User eve = new User("eve");
            List.of(alice, bob, charlie, diana, eve).forEach(em::persist);

            em.flush();

            // Подписки (true = Премиум, false = Базовая, null = нет подписки)
            em.persist(new Subscription(alice, true));
            em.persist(new Subscription(bob, false));
            em.persist(new Subscription(charlie, true));
            em.persist(new Subscription(diana, null));
            em.persist(new Subscription(eve, false));

            // Плейлисты
            em.persist(new Playlist(alice, comeTogether, "Любимые", "pics/fav.jpg"));
            em.persist(new Playlist(alice, oneMoreTime, "Электроника", "pics/electro.jpg"));
            em.persist(new Playlist(bob, withoutMe, "Рэп микс", "pics/rap.jpg"));
            em.persist(new Playlist(charlie, soWhat, "Джаз вечером", "pics/jazz.jpg"));
            em.persist(new Playlist(charlie, karmaPolice, "Рок классика", "pics/rock.jpg"));
            em.persist(new Playlist(diana, null, "Пустой список", "pics/empty.jpg"));

            // trackadd (кто добавил трек в коллекцию)
            em.persist(new TrackAdd(comeTogether, alice, LocalDateTime.of(2026, 1, 10, 10, 0)));
            em.persist(new TrackAdd(withoutMe, alice, LocalDateTime.of(2026, 1, 11, 12, 0)));
            em.persist(new TrackAdd(oneMoreTime, bob, LocalDateTime.of(2026, 1, 12, 15, 30)));
            em.persist(new TrackAdd(soWhat, charlie, LocalDateTime.of(2026, 1, 13, 9, 0)));
            em.persist(new TrackAdd(karmaPolice, charlie, LocalDateTime.of(2026, 1, 14, 11, 0)));
            em.persist(new TrackAdd(comeTogether, diana, LocalDateTime.of(2026, 1, 15, 14, 0)));
            em.persist(new TrackAdd(holdUp, eve, LocalDateTime.of(2026, 1, 16, 16, 0)));
            em.persist(new TrackAdd(harderBetter, bob, LocalDateTime.of(2026, 1, 17, 18, 0)));

            // listenhist
            em.persist(new ListenHist(comeTogether, alice, LocalDateTime.of(2026, 2, 1, 8, 0)));
            em.persist(new ListenHist(something, alice, LocalDateTime.of(2026, 2, 1, 8, 5)));
            em.persist(new ListenHist(oneMoreTime, alice, LocalDateTime.of(2026, 2, 1, 9, 0)));
            em.persist(new ListenHist(withoutMe, bob, LocalDateTime.of(2026, 2, 2, 10, 0)));
            em.persist(new ListenHist(cleaninOutCloset, bob, LocalDateTime.of(2026, 2, 2, 10, 5)));
            em.persist(new ListenHist(soWhat, charlie, LocalDateTime.of(2026, 2, 3, 20, 0)));
            em.persist(new ListenHist(blueInGreen, charlie, LocalDateTime.of(2026, 2, 3, 20, 10)));
            em.persist(new ListenHist(karmaPolice, charlie, LocalDateTime.of(2026, 2, 4, 12, 0)));
            em.persist(new ListenHist(comeTogether, diana, LocalDateTime.of(2026, 2, 5, 7, 0)));
            em.persist(new ListenHist(holdUp, eve, LocalDateTime.of(2026, 2, 5, 22, 0)));
            em.persist(new ListenHist(harderBetter, bob, LocalDateTime.of(2026, 2, 6, 15, 0)));
            em.persist(new ListenHist(swimmingPools, alice, LocalDateTime.of(2026, 2, 7, 11, 0)));
            em.persist(new ListenHist(poeticJustice, alice, LocalDateTime.of(2026, 2, 7, 11, 6)));
            em.persist(new ListenHist(hereComesTheSun, diana, LocalDateTime.of(2026, 2, 8, 9, 0)));
            em.persist(new ListenHist(formation, eve, LocalDateTime.of(2026, 2, 9, 19, 0)));

            tx.commit();
            log.info("Демо-данные для Hibernate-проекта добавлены.");
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}
