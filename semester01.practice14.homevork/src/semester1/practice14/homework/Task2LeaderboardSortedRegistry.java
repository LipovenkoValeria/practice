package semester1.practice14.homework;

import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Collections;

class LeaderboardRegistry {

    private final Map<String, Integer> playerScores =
            new HashMap<>();

    private final NavigableMap<Integer, String> rankedPlayers =
            new TreeMap<>(Collections.reverseOrder());

    public void registerOrUpdatePlayer(String nickname, int newScore) {
        if (nickname == null || nickname.isEmpty()) {
            throw new IllegalArgumentException("Некоректний нікнейм");
        }

        // Видаляємо старий результат, якщо гравець вже існує
        if (playerScores.containsKey(nickname)) {
            int oldScore = playerScores.get(nickname);
            rankedPlayers.remove(oldScore);
        }

        playerScores.put(nickname, newScore);
        rankedPlayers.put(newScore, nickname);
    }

    public int getScore(String nickname) {
        return playerScores.getOrDefault(nickname, -1);
    }

    public void printTopPlayers(int limit) {
        int position = 1;

        for (Map.Entry<Integer, String> entry
                : rankedPlayers.entrySet()) {

            if (position > limit) {
                break;
            }

            System.out.println(
                    "#" + position + " | "
                            + entry.getValue() + " — "
                            + entry.getKey() + " балів"
            );

            position++;
        }
    }

    public Map<Integer, String> getPlayersInScoreRange(
            int maxScore,
            int minScore) {

        return new TreeMap<>(
                rankedPlayers.subMap(maxScore, true, minScore, true)
        );
    }

    public Map<String, Integer> getScoresSnapshot() {
        return new HashMap<>(playerScores);
    }

    public NavigableMap<Integer, String> getRankingSnapshot() {
        return new TreeMap<>(rankedPlayers);
    }

    public int size() {
        return playerScores.size();
    }
}

public class Task2LeaderboardSortedRegistry {

    public static void main(String[] args) {
        System.out.println("===== РЕЙТИНГОВА ТАБЛИЦЯ ГРАВЦІВ =====");

        LeaderboardRegistry registry = new LeaderboardRegistry();

        registry.registerOrUpdatePlayer("CyberWolf", 1450);
        registry.registerOrUpdatePlayer("NovaStar", 2100);
        registry.registerOrUpdatePlayer("ByteNinja", 1820);
        registry.registerOrUpdatePlayer("PixelQueen", 2480);
        registry.registerOrUpdatePlayer("ShadowFox", 1290);
        registry.registerOrUpdatePlayer("IronByte", 1960);

        System.out.println("Додано 6 гравців.");

        System.out.println("\n[1. ОНОВЛЕННЯ РАХУНКУ]");

        registry.registerOrUpdatePlayer("ByteNinja", 2220);

        System.out.println("ByteNinja: 1820 -> 2220");

        System.out.println("\n[2. ПОШУК ЗА НІКНЕЙМОМ]");

        System.out.println("NovaStar: " + registry.getScore("NovaStar"));
        System.out.println("GhostPlayer: " + registry.getScore("GhostPlayer"));

        System.out.println("\n[3. ПОВНИЙ РЕЙТИНГ]");

        registry.printTopPlayers(6);

        System.out.println("\n[4. ПЕРШИЙ ТА ОСТАННІЙ ГРАВЕЦЬ]");

        NavigableMap<Integer, String> ranking =
                registry.getRankingSnapshot();

        System.out.println("Лідер: " + ranking.firstEntry());
        System.out.println("Останній: " + ranking.lastEntry());

        System.out.println("\nТОП-3:");
        registry.printTopPlayers(3);

        System.out.println("\n[5. ДІАПАЗОН БАЛІВ 2300–1800]");

        System.out.println(
                registry.getPlayersInScoreRange(2300, 1800)
        );

        System.out.println("\n[6. ПЕРЕВІРКА NULL-КЛЮЧА]");

        try {
            ranking.put(null, "Test");
        } catch (NullPointerException e) {
            System.out.println("TreeMap не дозволяє null-ключ!");
        }

        System.out.println("\n[7. ПЕРЕВІРКА ЗАХИСНОЇ КОПІЇ]");

        Map<String, Integer> snapshot = registry.getScoresSnapshot();

        snapshot.put("HACKER", 99999);

        System.out.println(
                "HACKER у реєстрі: " + registry.getScore("HACKER")
        );

        System.out.println("Реальний розмір: " + registry.size());
    }
}