package 'Interface Example' {
	
	part def Vehicle;
    attribute def Temp;

    	part def Fuel;
    		part def FuelTankAssembly {
        		port fuelTankPort : FuelOutPort;
        	}

        	part def Engine {
        		port engineFuelPort : FuelInPort;
        	}
	port def FuelOutPort {
    		attribute temperature : Temp;
    		out item fuelSupply : Fuel;
    		in item fuelReturn : Fuel;
    	}

    	port def FuelInPort {
    		attribute temperature : Temp;
    		in item fuelSupply : Fuel;
    		out item fuelReturn : Fuel;
    	}
	
	interface def FuelInterface {
		end supplierPort : FuelOutPort;
		end consumerPort : FuelInPort;
	}
	
	part vehicle : Vehicle {	
		part tankAssy : FuelTankAssembly;		
		part eng : Engine;
		
		interface : FuelInterface connect 
			supplierPort ::> tankAssy.fuelTankPort to 
			consumerPort ::> eng.engineFuelPort;
	} 
}