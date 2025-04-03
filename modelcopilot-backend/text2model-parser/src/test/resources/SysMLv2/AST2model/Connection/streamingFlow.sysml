part def Vehicle {
    part fuelTank {
        out fuelOut : Fuel;
    }
    part engine {
        in fuelIn : Fuel;
    }
    // This flow connection usage actually connects the fuelTank to the
    // engine. The transfer moves Fuel from fuelOut to fuelIn.
    flow fuelFlow of flowingFuel : Fuel
        from fuelTank.fuelOut to engine.fuelIn;
    // The following is equivalent to the above, except without
    // the name and leaving the payload implicit.
    flow fuelTank.fuelOut to engine.fuelIn;
}
item def Fuel;