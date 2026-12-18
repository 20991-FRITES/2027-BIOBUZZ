package config;

public enum LynxHub {
    CONTROL_HUB(0),
    EXPANSION_HUB(1);

    private final int address;

    LynxHub(int address) {
        this.address = address;
    }

    public int getAddress() {
        return address;
    }
}