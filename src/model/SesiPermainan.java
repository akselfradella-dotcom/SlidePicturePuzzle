package model;

import java.time.LocalDateTime;

public class SesiPermainan {

    public enum Status { SELESAI, MENYERAH }

    private final Status status;
    private final int detik;
    private final int langkah;
    private final Level level;
    private final LocalDateTime waktuSelesai = LocalDateTime.now();

    public SesiPermainan(Status status, int detik, int langkah, Level level) {
        this.status = status;
        this.detik = detik;
        this.langkah = langkah;
        this.level = level;
    }

    /** Predikat A/B/C mengikuti batas waktu level; "-" bila menyerah. */
    public String getPredikat() {
        return status == Status.SELESAI ? level.predikat(detik) : "-";
    }

    public Status getStatus()               { return status; }
    public int getDetik()                   { return detik; }
    public int getLangkah()                 { return langkah; }
    public Level getLevel()                 { return level; }
    public LocalDateTime getWaktuSelesai()  { return waktuSelesai; }
}