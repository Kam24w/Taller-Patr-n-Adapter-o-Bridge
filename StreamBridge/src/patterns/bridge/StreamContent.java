package patterns.bridge;

public abstract class StreamContent {
    protected OutputDevice device;
    protected String title;
    protected String artist;
    protected int    durationSec;
    protected int    volume;

    public StreamContent(OutputDevice device, String title,
                         String artist, int durationSec, int volume) {
        this.device      = device;
        this.title       = title;
        this.artist      = artist;
        this.durationSec = durationSec;
        this.volume      = volume;
    }

    public abstract String play();
    public abstract String pause();
    public abstract String stop();
    public abstract String getContentType();
    public abstract String getEmoji();
    public String getTitle()       { return title; }
    public String getArtist()      { return artist; }
    public int    getDurationSec() { return durationSec; }
    public int    getVolume()      { return volume; }
    public void   setVolume(int v) { this.volume = Math.max(0, Math.min(100, v)); }
    public void   setDevice(OutputDevice d) { this.device = d; }
    public OutputDevice getDevice() { return device; }

    protected String formatDuration(int secs) {
        int m = secs / 60, s = secs % 60;
        return String.format("%d:%02d", m, s);
    }
}



