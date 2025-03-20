package VerificationTest {
    // imported from VerificationCases.sysml
    calc def PassIf;
    attribute def Integer;

	part def V {
		m : Integer;
	}
	
	part vv : V;
	
	requirement def R {
		doc /* ... */
	}

	requirement r : R;

	verification def VerificationCase {		
		subject v : V;	
		objective {
			verify requirement : R;
		}
		
		PassIf(v.m == 0)
	}
	
	verification def VerificationPlan {
		subject v : V;
		
		objective {
			verify r;
		}
		
		verification verificationCase : VerificationCase;
	}
	
	part verificationContext {
		verification verificationPlan : VerificationPlan {
			subject v = vv;
		}
	}
}