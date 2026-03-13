package patterns.bridge;

public class BluetoothSpeaker implements OutputDevice {
    private final String name;
    private int battery;
    private boolean paired;

    public BluetoothSpeaker(String name, int battery) {
        this.name    = name;
        this.battery = battery;
        this.paired  = false;
    }

    @Override
    public String activate() {
        if (battery <= 0) return "[Parlante] " + name + " SIN BATERA. Conecta el cargador.";
        paired   = true;
        battery  = Math.max(0, battery - 1);
        return "[Parlante] " + name + " vinculado por Bluetooth   Batera: " + battery + "%";
    }

    @Override
    public String renderAudio(String title, int volume) {
        if (!paired) return "[Parlante] Error: no vinculado. Llama a activate() primero.";
        battery = Math.max(0, battery - 3);
        String range = volume >= 70 ? "ALTO" : volume >= 40 ? "MEDIO" : "BAJO";
        return "[Parlante]  " + name + "  \"" + title + "\"\n"
             + "           Nivel: " + range + " (" + volume + "%) | Bat: " + battery + "%"
             + (battery < 15 ? "   Batera baja!" : "");
    }

    @Override
    public String deactivate() {
        paired = false;
        return "[Parlante] " + name + " Bluetooth desconectado. Batera final: " + battery + "%";
    }

    @Override public String getDeviceName() { return name; }
    @Override public int    getBattery()    { return battery; }
}



