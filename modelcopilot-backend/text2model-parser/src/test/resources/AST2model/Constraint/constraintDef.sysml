constraint def MassAnalysis {
		attribute totalMass: MassValue;
		attribute componentMasses: MassValue[0..*];

		totalMass == sum(componentMasses)
	}
item def MassValue;
item sum;