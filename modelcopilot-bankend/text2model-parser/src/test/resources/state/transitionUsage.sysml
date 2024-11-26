state def OnOff1 {
    entry action init;
    transition first init then off;

    state off;
    state on;

    transition off_on first off then on;
    transition on_off first on then off;
}

action def PowerUp;
item def TimeoutSignal;
state def OnOff4 {
    in attribute isInitOff;
    in attribute isEnabled;

    port commPort;

    entry action init;

    transition first init if isInitOff then off;
    transition first init if not isInitOff then on;

    state off;
    state on;

    transition off_on
        first off
        accept TurnOn via commPort
        if isEnabled
        do action powerUp : PowerUp
        then on;
}

state def OnOff5 {
    entry;

    state off;
        then on;

    state on;

}
item def TurnOn;