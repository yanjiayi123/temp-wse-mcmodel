constraint def MassConstraint {
		in partMasses : MassValue[0..*];
		in massLimit : MassValue;

		sum(partMasses) <= massLimit
	}
