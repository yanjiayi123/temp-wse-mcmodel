port def FuelingPort {
    out fuel : Fuel;
}
item def Fuel;
interface def FuelingInterface {
    end fuelOutPort : FuelingPort;
    end fuelInPort : FuelingPort;
}
interface fuelLine : FuelingInterface
    connect fuelTank.fuelingPort to engine.fuelingPort;
// The following is equivalent to the above, except
// for not using a specialized interface definition.
interface fuelTank.fuelingPort to engine.fuelingPort;
part fuelTank{
    port fuelingPort;
}
part engine{
   port fuelingPort;
}