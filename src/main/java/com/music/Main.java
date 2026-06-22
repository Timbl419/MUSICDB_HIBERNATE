package com.music;

import com.music.service.BusinessQueryService;
import com.music.service.CrudDemoService;
import com.music.util.DataSeeder;
import com.music.util.HibernateUtil;

import java.util.Scanner;

/**
 * Консольный интерфейс Hibernate-проекта.
 * Полностью повторяет меню com.music.Main из проекта MUSIC_JDBC:
 * те же пункты CRUD и бизнес-запросов, но реализованные через Hibernate/JPA.
 *
 * Запуск: mvn compile exec:java
 */
public class Main {

    private static final CrudDemoService     crudDemo = new CrudDemoService();
    private static final BusinessQueryService bizQuery = new BusinessQueryService();

    public static void main(String[] args) {
        System.out.println("=== Hibernate Music Demo (Java 17 · PostgreSQL · Hibernate/JPA) ===\n");

        try {
            HibernateUtil.getEntityManagerFactory();
            DataSeeder.seed();
            System.out.println("БД готова.\n");
        } catch (Exception e) {
            System.err.println("Ошибка инициализации: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.print("""
                    [1] CRUD  [2] Запросы  [3] Всё  [0] Выход
                    > """);

            try {
                switch (scanner.nextLine().trim()) {
                    case "1" -> runCrudMenu(scanner);
                    case "2" -> runBusinessMenu(scanner);
                    case "3" -> runAllDemo();
                    case "0" -> running = false;
                    default  -> System.out.println("Неверный выбор.");
                }
            } catch (Exception e) {
                System.err.println("Ошибка: " + e.getMessage());
            }
        }

        System.out.println("До свидания!");
        HibernateUtil.close();
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    private static void runCrudMenu(Scanner scanner) {
        while (true) {
            System.out.print("""
                    [1] Create  [2] Read  [3] Update  [4] Delete
                    [5] Batch   [6] Транзакция  [7] Всё  [0] Назад
                    > """);

            switch (scanner.nextLine().trim()) {
                case "1" -> crudDemo.demoCreate();
                case "2" -> crudDemo.demoRead();
                case "3" -> crudDemo.demoUpdate();
                case "4" -> crudDemo.demoDelete();
                case "5" -> crudDemo.demoBatchInsert();
                case "6" -> crudDemo.demoTransaction();
                case "7" -> runAllCrud();
                case "0" -> { return; }
                default  -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllCrud() {
        crudDemo.demoCreate();
        crudDemo.demoRead();
        crudDemo.demoUpdate();
        crudDemo.demoDelete();
        crudDemo.demoBatchInsert();
        crudDemo.demoTransaction();
    }

    // ── Бизнес-запросы ────────────────────────────────────────────────────────

    private static void runBusinessMenu(Scanner scanner) {
        while (true) {
            System.out.print("""
                    [1] Топ треков    [2] Активность    [3] Жанры
                    [4] Пользователь  [5] Плейлисты     [6] Добавленные
                    [7] Подписки      [8] Исполнители   [9] По дате
                    [10] Без прослуш. [11] Всё           [0] Назад
                    > """);

            switch (scanner.nextLine().trim()) {
                case "1"  -> bizQuery.topTracksByListens();
                case "2"  -> bizQuery.userActivity();
                case "3"  -> bizQuery.genrePopularity();
                case "4"  -> {
                    System.out.print("ID пользователя [1]: ");
                    String v = scanner.nextLine().trim();
                    bizQuery.userListenHistory(v.isEmpty() ? 1 : Integer.parseInt(v));
                }
                case "5"  -> bizQuery.playlistsOverview();
                case "6"  -> bizQuery.popularAddedTracks();
                case "7"  -> bizQuery.subscriptionStats();
                case "8"  -> bizQuery.topArtistsByTracks();
                case "9"  -> {
                    System.out.print("Дата [2026-02-01]: ");
                    String d = scanner.nextLine().trim();
                    bizQuery.listensOnDate(d.isEmpty() ? "2026-02-01" : d);
                }
                case "10" -> bizQuery.albumsWithNoListens();
                case "11" -> runAllBusinessQueries();
                case "0"  -> { return; }
                default   -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllBusinessQueries() {
        bizQuery.topTracksByListens();
        bizQuery.userActivity();
        bizQuery.genrePopularity();
        bizQuery.userListenHistory(1);
        bizQuery.playlistsOverview();
        bizQuery.popularAddedTracks();
        bizQuery.subscriptionStats();
        bizQuery.topArtistsByTracks();
        bizQuery.listensOnDate("2026-02-01");
        bizQuery.albumsWithNoListens();
    }

    // ── Запустить всё ─────────────────────────────────────────────────────────

    private static void runAllDemo() {
        System.out.println("\n--- CRUD ---");
        runAllCrud();
        System.out.println("\n--- Бизнес-запросы ---");
        runAllBusinessQueries();
        System.out.println("\nГотово.");
    }
}
