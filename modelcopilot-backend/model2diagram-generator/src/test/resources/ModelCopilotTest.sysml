package test{
    action def TakePicture {
        item def Image;
        action focus {
            out image : Image;
        }
        action shoot {
            in image : Image;
        }
        succession flow focus.image to shoot.image;
    }

    part def Vehicle {
        part fuelTank {
            out fuelOut : Fuel;
        }
        part engine {
            in fuelIn : Fuel;
        }
        part controller;

        flow fuelFlow of flowingFuel : Fuel
            from fuelTank.fuelOut to engine.fuelIn;

        flow fuelTank.fuelOut to engine.fuelIn;
        message testMessage of fuelTank.fuelOut from fuelTank.fuelOut to engine;
        item ControlSignal;
        item def Fuel;
    }
}