package model;

import patterns.bridge.OutputDevice;
import java.util.ArrayList;
import java.util.List;

public class DeviceRegistry {
    private final List<OutputDevice> devices = new ArrayList<>();
    private int selectedIndex = 0;

    public void addDevice(OutputDevice d)   { devices.add(d); }
    public List<OutputDevice> getDevices()  { return devices; }
    public int getSelectedIndex()           { return selectedIndex; }

    public OutputDevice getSelected() {
        if (devices.isEmpty()) return null;
        return devices.get(selectedIndex);
    }

    public String selectDevice(int idx) {
        if (idx < 0 || idx >= devices.size())
            return "ndice de dispositivo invlido.";
        selectedIndex = idx;
        return "[Bridge] Dispositivo activo  " + devices.get(idx).getDeviceName();
    }

    public int size() { return devices.size(); }
}



