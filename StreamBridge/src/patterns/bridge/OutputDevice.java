package patterns.bridge;

public interface OutputDevice {
    String activate();
    String renderAudio(String title, int volume);
    String deactivate();
    String getDeviceName();
    int    getBattery();
}



