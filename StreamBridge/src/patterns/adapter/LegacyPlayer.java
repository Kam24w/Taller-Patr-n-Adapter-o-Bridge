package patterns.adapter;

public class LegacyPlayer {
    private final String songName;
    private final int    durationSeconds;
    private       boolean active;

    public LegacyPlayer(String songName, int durationSeconds) {
        this.songName        = songName;
        this.durationSeconds = durationSeconds;
        this.active          = false;
    }

    public String startLegacyPlayback() {
        active = true;
        int min = durationSeconds / 60, sec = durationSeconds % 60;
        return "[LEGACY] startLegacyPlayback()  \""
             + songName + "\" | Duracin: "
             + String.format("%d:%02d", min, sec);
    }

    public String stopLegacyPlayback() {
        active = false;
        return "[LEGACY] stopLegacyPlayback()  Detenido: \"" + songName + "\"";
    }

    public String getLegacyInfo() {
        return "LEGACY_FORMAT|title=" + songName
             + "|duration=" + durationSeconds
             + "|status=" + (active ? "PLAYING" : "STOPPED");
    }

    public String getSongName()        { return songName; }
    public int    getDurationSeconds() { return durationSeconds; }
    public boolean isActive()          { return active; }
}



