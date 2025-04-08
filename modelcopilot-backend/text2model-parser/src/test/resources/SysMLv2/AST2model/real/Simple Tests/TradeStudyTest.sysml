package TradeStudyTest {
	private import ScalarValues::Real;

	// imported from TradeStudies.sysml
	abstract analysis def TradeStudy {
	    abstract calc evaluationFunction;
	}
	requirement def MaximizeObjective;
	
	part def Engine;
	part engine1: Engine;
	part engine2: Engine;
	
	analysis engineTradeStudy : TradeStudy {
		subject : Engine[1..*] = (engine1, engine2);
		objective : MaximizeObjective;

		calc :>> evaluationFunction {
			in part : Engine;
			return : Real;
		}
		
		return part : Engine;
	}
	
}