calc def MassSum {

		attribute def m;
		in partMasses : m[0..*];
		return totalMass : m = sum(partMasses);
	}

	item sum;