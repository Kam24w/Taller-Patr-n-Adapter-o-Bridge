package patterns.bridge;

public class Podcast extends StreamContent {
    private final int    episode;
    private final String description;
    private       int    lastPosition;

    public Podcast(OutputDevice device, String title, String host,
                   int episode, String description, int durationSec, int volume) {
        super(device, title, host, durationSec, volume);
        this.episode      = episode;
        this.description  = description;
        this.lastPosition = 0;
    }

    @Override
    public String play() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n PODCAST \n");
        sb.append(String.format("  Show    : %-30s\n", title));
        sb.append(String.format("  Episodio: #%-28d\n", episode));
        sb.append(String.format("  Host    : %-30s\n", artist));
        sb.append(String.format("  Duracin: %-30s\n", formatDuration(durationSec)));
        sb.append(String.format("  Desc.   : %-30s\n",
            description.length() > 30 ? description.substring(0, 27) + "..." : description));
        if (lastPosition > 0)
            sb.append(String.format("   Reanudando desde: %-19s\n", formatDuration(lastPosition)));
        sb.append("");
        sb.append("\n").append(device.activate());
        sb.append("\n").append(device.renderAudio(title + " Ep." + episode, volume));
        return sb.toString();
    }

    @Override
    public String pause() {
        lastPosition += 30;
        return "[Podcast] \"" + title + "\" Ep." + episode
             + " en pausa en " + formatDuration(lastPosition) + ".\n"
             + device.deactivate();
    }

    @Override
    public String stop() {
        lastPosition = 0;
        return "[Podcast] Episodio " + episode + " de \"" + title + "\" finalizado.\n"
             + device.deactivate();
    }

    @Override public String getContentType() { return "Podcast"; }
    @Override public String getEmoji()       { return "POD"; }
    public    int    getEpisode()            { return episode; }
    public    String getDescription()        { return description; }
}



