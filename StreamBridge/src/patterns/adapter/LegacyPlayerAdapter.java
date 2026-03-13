package patterns.adapter;

public class LegacyPlayerAdapter implements ModernPlayer {
    private final LegacyPlayer legacyPlayer;
    private final String       artist;

    public LegacyPlayerAdapter(LegacyPlayer legacyPlayer, String artist) {
        this.legacyPlayer = legacyPlayer;
        this.artist       = artist;
    }

    @Override
    public String play() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n LEGACY (Adaptado) \n");
        sb.append(String.format("  Ttulo  : %-30s\n", legacyPlayer.getSongName()));
        sb.append(String.format("  Artista : %-30s\n", artist));
        sb.append(String.format("  Origen  : %-30s\n", "Sistema Legacy"));
        int m = legacyPlayer.getDurationSeconds() / 60;
        int s = legacyPlayer.getDurationSeconds() % 60;
        sb.append(String.format("  Duracin: %-30s\n", String.format("%d:%02d", m, s)));
        sb.append("\n");
        sb.append("[Adapter] play()  startLegacyPlayback()\n");
        sb.append(legacyPlayer.startLegacyPlayback());
        return sb.toString();
    }

    @Override
    public String pause() {
        return "[Adapter] pause()  stopLegacyPlayback() (legacy no soporta pausa)\n"
             + legacyPlayer.stopLegacyPlayback();
    }

    @Override
    public String stop() {
        return "[Adapter] stop()  stopLegacyPlayback()\n"
             + legacyPlayer.stopLegacyPlayback();
    }

    @Override
    public String getInfo() {
        String raw = legacyPlayer.getLegacyInfo();
        String[] parts = raw.split("\\|");
        StringBuilder parsed = new StringBuilder("[Adapter] getInfo()  getLegacyInfo()\n");
        parsed.append("  Formato raw   : ").append(raw).append("\n");
        parsed.append("  Formato moderno:\n");
        for (String part : parts) {
            if (part.startsWith("title="))    parsed.append("    Ttulo  : ").append(part.substring(6)).append("\n");
            if (part.startsWith("duration=")) parsed.append("    Duracin: ").append(part.substring(9)).append("s\n");
            if (part.startsWith("status="))   parsed.append("    Estado  : ").append(part.substring(7)).append("\n");
        }
        return parsed.toString();
    }

    @Override public String getTitle()       { return legacyPlayer.getSongName(); }
    @Override public int    getDurationSec() { return legacyPlayer.getDurationSeconds(); }
    @Override public String getContentType() { return "Legacy (Adaptado)"; }
    @Override public String getEmoji()       { return "LEG"; }
    public    String getArtist()             { return artist; }
}




