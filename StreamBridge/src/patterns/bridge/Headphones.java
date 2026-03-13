package patterns.bridge;

public class Headphones implements OutputDevice {
    private final String model;
    private int battery;

    public Headphones(String model, int battery) {
        this.model   = model;
        this.battery = battery;
    }

    @Override
    public String activate() {
        battery = Math.max(0, battery - 1);
        return "[Audfonos] " + model + " conectados va Bluetooth. Batera: " + battery + "%";
    }

    @Override
    public String renderAudio(String title, int volume) {
        battery = Math.max(0, battery - 2);
        String bar = buildVolumeBar(volume);
        return "[Audfonos]  Reproduciendo: \"" + title + "\"\n"
             + "            Volumen: [" + bar + "] " + volume + "% | Bat: " + battery + "%";
    }

    @Override
    public String deactivate() {
        return "[Audfonos] " + model + " desconectados. Batera restante: " + battery + "%";
    }

    @Override public String getDeviceName() { return model; }
    @Override public int    getBattery()    { return battery; }

    private String buildVolumeBar(int vol) {
        int filled = vol / 10;
        return "#".repeat(filled) + "-".repeat(10 - filled);
    }
}



