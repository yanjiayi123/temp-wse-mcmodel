state def VehicleStates {
    entry;
    then off;

    transition off_to_starting
        first off
        accept VehicleStartSignal
        do action powerUp : PowerUp
        then starting;

    state off;
    state starting;
}
action def PowerUp;
item def VehicleStartSignal;