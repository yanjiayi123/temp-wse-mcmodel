package RiskMetadataExample {
	//private import RiskMetadata::*;
	//private import RiskLevelEnum::*;

	//temp added
	attribute high;
	attribute medium;
	attribute def RiskLevel {
	    attribute probability;
	    attribute impact;
	}
	metadata def Risk {
    		attribute totalRisk : RiskLevel [0..1] {
    		}
    		attribute technicalRisk : RiskLevel [0..1] {
    		}
    		attribute scheduleRisk : RiskLevel [0..1] {
    		}
    		attribute costRisk : RiskLevel [0..1] {
    		}
    	}

    part engine4cyl{
        @Risk {
            totalRisk = high;
            technicalRisk = medium;
            scheduleRisk = medium;
        }
        @Risk {
        	totalRisk { 
        		probability = 0.3;
        		impact = 0.7;
        	}        	
        }
    }
        
}