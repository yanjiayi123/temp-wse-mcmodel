state def VehicleStates {
    entry;
    then off;

    transition off_to_starting
        first off
        accept VehicleStartSignal
        then starting;

    state off;
    state starting;
}
item def VehicleStartSignal;