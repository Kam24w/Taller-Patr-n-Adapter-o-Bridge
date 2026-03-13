package patterns.bridge;

public class HDMIOutput implements OutputDevice {
    private boolean connected;
    private final String tvName;

    public HDMIOutput(String tvName) {
        this.tvName    = tvName;
        this.connected = false;
    }

    @Override
    public String activate() {
        connected = true;
        return "[HDMI] Conexin establecida con \"" + tvName + "\". Audio digital 5.1 activo.";
    }

    @Override
    public String renderAudio(String title, int volume) {
        if (!connected) return "[HDMI] Error: sin conexin. Verifica el cable HDMI.";
        String quality = volume >= 80 ? "Alta Definicin" : volume >= 50 ? "Estndar" : "Ahorro";
        return "[HDMI]  " + tvName + "  \"" + title + "\"\n"
             + "       Calidad de audio: " + quality + " | Volumen TV: " + volume + "%";
    }

    @Override
    public String deactivate() {
        connected = false;
        return "[HDMI] Seal de audio cortada desde \"" + tvName + "\".";
    }

    @Override public String getDeviceName() { return tvName; }
    @Override public int    getBattery()    { return 100; }
}



