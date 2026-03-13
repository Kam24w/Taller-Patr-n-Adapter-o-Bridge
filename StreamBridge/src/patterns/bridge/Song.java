package patterns.bridge;

public class Song extends StreamContent {
    private final String genre;
    private final int    bpm;

    public Song(OutputDevice device, String title, String artist,
                String genre, int durationSec, int bpm, int volume) {
        super(device, title, artist, durationSec, volume);
        this.genre = genre;
        this.bpm   = bpm;
    }

    @Override
    public String play() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n CANCIN \n");
        sb.append(String.format("  Ttulo  : %-30s\n", title));
        sb.append(String.format("  Artista : %-30s\n", artist));
        sb.append(String.format("  Gnero  : %-30s\n", genre));
        sb.append(String.format("  Duracin: %-10s BPM: %-16d\n", formatDuration(durationSec), bpm));
        sb.append("");
        sb.append("\n").append(device.activate());
        sb.append("\n").append(device.renderAudio(title + "  " + artist, volume));
        return sb.toString();
    }

    @Override
    public String pause() {
        return "[Cancin] \"" + title + "\" en pausa.\n" + device.deactivate();
    }

    @Override
    public String stop() {
        return "[Cancin] Reproduccin de \"" + title + "\" finalizada.\n" + device.deactivate();
    }

    @Override public String getContentType() { return "Cancin"; }
    @Override public String getEmoji()       { return "SNG"; }
    public    String getGenre()              { return genre; }
    public    int    getBpm()                { return bpm; }
}



