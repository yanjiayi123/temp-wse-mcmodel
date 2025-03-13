package VerificationMetadataExample {
	//private import VerificationCases::*;
	//private import VerificationMethodKind::*;

	//temp added
	attribute test;
	attribute demo;
	attribute analyze;
	metadata def VerificationMethod {
	    attribute kind;
	}

    verification def MassTest;
    verification massTests:MassTest {
        @VerificationMethod{ kind = (test,demo); }
        objective {
        }
        action weighVehicle {
        	@VerificationMethod{ kind = analyze; }
        }
    }
	
}