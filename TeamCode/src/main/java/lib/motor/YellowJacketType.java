package lib.motor;

public enum YellowJacketType {
    RPM_312(312),
    RPM_435(435),
    RPM_1150(1150),
    RPM_1620(1620),
    RPM_6000(6000);

    public final int rpm;

    YellowJacketType(int rpm) { this.rpm = rpm; }
}