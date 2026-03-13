package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import patterns.adapter.LegacyPlayerAdapter;
import patterns.adapter.ModernPlayer;
import patterns.bridge.StreamContent;

public class PlaylistManager {

    public static class Track {
        private final StreamContent  bridgeContent;
        private final ModernPlayer   adaptedContent;
        private final boolean        isAdapted;

        public Track(StreamContent content) {
            this.bridgeContent  = content;
            this.adaptedContent = null;
            this.isAdapted      = false;
        }

        public Track(ModernPlayer adapted) {
            this.bridgeContent  = null;
            this.adaptedContent = adapted;
            this.isAdapted      = true;
        }

        public String play()  { return isAdapted ? adaptedContent.play()  : bridgeContent.play(); }
        public String pause() { return isAdapted ? adaptedContent.pause() : bridgeContent.pause(); }
        public String stop()  { return isAdapted ? adaptedContent.stop()  : bridgeContent.stop(); }

        public String getTitle() {
            return isAdapted ? adaptedContent.getTitle() : bridgeContent.getTitle();
        }
        public String getArtist() {
            if (isAdapted) {
                if (adaptedContent instanceof LegacyPlayerAdapter legacyAdapter)
                    return legacyAdapter.getArtist();
                return "Desconocido";
            }
            return bridgeContent.getArtist();
        }
        public int getDurationSec() {
            return isAdapted ? adaptedContent.getDurationSec() : bridgeContent.getDurationSec();
        }
        public String getContentType() {
            return isAdapted ? adaptedContent.getContentType() : bridgeContent.getContentType();
        }
        public String getEmoji() {
            return isAdapted ? adaptedContent.getEmoji() : bridgeContent.getEmoji();
        }
        public boolean isAdapted()           { return isAdapted; }
        public StreamContent getBridge()     { return bridgeContent; }
        public ModernPlayer  getAdapter()    { return adaptedContent; }

        public String formatDuration() {
            int t = getDurationSec(), m = t / 60, s = t % 60;
            return String.format("%d:%02d", m, s);
        }
    }

    private final List<Track> tracks = new ArrayList<>();
    private int currentIndex = -1;
    private boolean shuffle = false;
    private boolean repeat  = false;
    private final Random rng = new Random();

    public void addTrack(Track t)    { tracks.add(t); }
    public void removeTrack(int idx) { if (idx >= 0 && idx < tracks.size()) tracks.remove(idx); }
    public List<Track> getTracks()   { return tracks; }
    public int size()                { return tracks.size(); }
    public boolean isEmpty()         { return tracks.isEmpty(); }
    public int  getCurrentIndex()    { return currentIndex; }
    public void setCurrentIndex(int i) { currentIndex = i; }
    public Track getCurrentTrack() {
        if (currentIndex < 0 || currentIndex >= tracks.size()) return null;
        return tracks.get(currentIndex);
    }
    public boolean isShuffle() { return shuffle; }
    public boolean isRepeat()  { return repeat; }
    public void toggleShuffle() { shuffle = !shuffle; }
    public void toggleRepeat()  { repeat  = !repeat; }

    public int nextIndex() {
        if (tracks.isEmpty()) return -1;
        if (shuffle) return rng.nextInt(tracks.size());
        return (currentIndex + 1) % tracks.size();
    }
    public int prevIndex() {
        if (tracks.isEmpty()) return -1;
        return (currentIndex - 1 + tracks.size()) % tracks.size();
    }
}



