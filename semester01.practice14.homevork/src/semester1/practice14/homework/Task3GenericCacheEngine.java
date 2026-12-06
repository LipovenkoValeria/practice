package semester1.practice14.homework;

import java.util.LinkedHashMap;
import java.util.Map;

abstract class MediaAsset {

    private final String assetId;
    private final String title;
    private final double sizeMb;

    public MediaAsset(String assetId, String title, double sizeMb) {
        this.assetId = assetId;
        this.title = title;
        this.sizeMb = sizeMb;
    }

    public String getAssetId() {
        return assetId;
    }

    public String getTitle() {
        return title;
    }

    public double getSizeMb() {
        return sizeMb;
    }

    public abstract String getMediaType();

    public abstract String getPlaybackInfo();

    @Override
    public String toString() {
        return "[" + getMediaType() + "] " + title
                + " (" + getPlaybackInfo() + ", "
                + sizeMb + " МБ)";
    }
}

class VideoClip extends MediaAsset {

    private final String resolution;
    private final int durationSec;

    public VideoClip(
            String assetId,
            String title,
            double sizeMb,
            String resolution,
            int durationSec) {

        super(assetId, title, sizeMb);

        this.resolution = resolution;
        this.durationSec = durationSec;
    }

    @Override
    public String getMediaType() {
        return "VIDEO";
    }

    @Override
    public String getPlaybackInfo() {
        return resolution + ", " + durationSec + " сек";
    }
}

class AudioTrack extends MediaAsset {

    private final int bitrateKbps;
    private final String artist;

    public AudioTrack(
            String assetId,
            String title,
            double sizeMb,
            int bitrateKbps,
            String artist) {

        super(assetId, title, sizeMb);

        this.bitrateKbps = bitrateKbps;
        this.artist = artist;
    }

    @Override
    public String getMediaType() {
        return "AUDIO";
    }

    @Override
    public String getPlaybackInfo() {
        return "Виконавець: " + artist + ", "
                + bitrateKbps + " kbps";
    }
}

class LruCache<K, V> extends LinkedHashMap<K, V> {

    private final int maxCapacity;

    private int hits = 0;
    private int misses = 0;
    private int evictions = 0;

    public LruCache(int maxCapacity) {
        super(maxCapacity, 0.75f, true);

        if (maxCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity повинна бути більше нуля"
            );
        }

        this.maxCapacity = maxCapacity;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {

        if (size() > maxCapacity) {
            evictions++;

            System.out.println(
                    "EVICT #" + evictions + ": " + eldest.getKey()
                            + " (" + eldest.getValue() + ")"
            );

            return true;
        }

        return false;
    }

    public V fetch(K key) {
        V value = super.get(key);

        if (value != null) {
            hits++;
        } else {
            misses++;
        }

        return value;
    }

    public double getHitRate() {
        if (hits + misses == 0) {
            return 0.0;
        }

        return (hits * 100.0) / (hits + misses);
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return misses;
    }

    public int getEvictions() {
        return evictions;
    }
}

public class Task3GenericCacheEngine {

    public static void main(String[] args) {
        System.out.println("===== GENERICS ТА LRU-КЕШ =====");

        LruCache<String, MediaAsset> mediaCache =
                new LruCache<>(3);

        // Початкове наповнення
        mediaCache.put(
                "VID-01",
                new VideoClip(
                        "VID-01",
                        "Java Generics Lecture",
                        420.5,
                        "1080p",
                        2700
                )
        );

        mediaCache.put(
                "AUD-01",
                new AudioTrack(
                        "AUD-01",
                        "Lo-Fi Coding Beats",
                        18.4,
                        320,
                        "SynthWave Studio"
                )
        );

        mediaCache.put(
                "VID-02",
                new VideoClip(
                        "VID-02",
                        "Big-O Visualization",
                        315.0,
                        "4K",
                        1450
                )
        );

        System.out.println("\n[1. ПОЧАТКОВИЙ КЕШ]");
        System.out.println(mediaCache.keySet());

        // Звернення до VID-01
        System.out.println("\n[2. FETCH VID-01]");

        MediaAsset first = mediaCache.fetch("VID-01");

        System.out.println("Знайдено: " + first);
        System.out.println("Порядок: " + mediaCache.keySet());

        // Перевірка відсутнього елемента
        System.out.println("\n[3. FETCH UNKNOWN]");

        System.out.println(
                "Результат: " + mediaCache.fetch("UNKNOWN")
        );

        // Додавання AUD-02: витісниться AUD-01
        System.out.println("\n[4. ДОДАВАННЯ AUD-02]");

        mediaCache.put(
                "AUD-02",
                new AudioTrack(
                        "AUD-02",
                        "Tech Podcast Ep.14",
                        45.6,
                        192,
                        "DevTalk UA"
                )
        );

        System.out.println("Порядок: " + mediaCache.keySet());

        // Звернення до VID-02
        System.out.println("\n[5. FETCH VID-02]");

        System.out.println(mediaCache.fetch("VID-02"));

        System.out.println("Порядок: " + mediaCache.keySet());

        // Додавання VID-03: витісниться VID-01
        System.out.println("\n[6. ДОДАВАННЯ VID-03]");

        mediaCache.put(
                "VID-03",
                new VideoClip(
                        "VID-03",
                        "Map Internals Deep Dive",
                        510.0,
                        "1080p",
                        3120
                )
        );

        System.out.println("Порядок: " + mediaCache.keySet());

        // Фінальний звіт
        System.out.println("\n[7. ФІНАЛЬНИЙ СТАН КЕШУ]");

        double totalSize = 0;
        int position = 1;

        for (Map.Entry<String, MediaAsset> entry
                : mediaCache.entrySet()) {

            MediaAsset asset = entry.getValue();

            System.out.println(
                    position + ". " + entry.getKey()
                            + " | " + asset
            );

            totalSize += asset.getSizeMb();
            position++;
        }

        System.out.println("\nЗагальний обсяг: " + totalSize + " МБ");
        System.out.println("Кількість файлів: " + mediaCache.size());

        System.out.println("\n[8. МЕТРИКИ]");

        System.out.println("Hits: " + mediaCache.getHits());
        System.out.println("Misses: " + mediaCache.getMisses());

        System.out.printf(
                "Hit Rate: %.2f%%%n",
                mediaCache.getHitRate()
        );

        System.out.println("Evictions: " + mediaCache.getEvictions());
    }
}