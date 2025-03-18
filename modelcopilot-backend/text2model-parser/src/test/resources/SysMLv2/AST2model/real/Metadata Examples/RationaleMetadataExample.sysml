package RationaleMetadataExample {
	//private import ModelingMetadata::Rationale;
	private import Base::Anything;
    private import ScalarValues::String;
	metadata def Rationale {
    		doc
    		/*
    		 * Rationale is used to explain a choice or other decision made related to the
    		 * annotated element.
    		 */

    		attribute text : String {
    			doc
    			/*
    			 * A textual description of the rationale (required).
    			 */
    		}

    		ref explanation : Anything [0..1] {
    			doc
    			/*
    			 * A reference to a feature that provides a formal explanation of the rationale.
    			 * (For example, a trade study whose result explains the choice of a certain alternative).
    			 */
    		}
    	}

    /* Example: the following provides the rationale for selecting the engine4cyl based on a trade study analysis. 
    The rationale could be contained in the vehicle configuration with the selected engine */
    
    part engine;
    part engine4cyl :> engine;
    part engine6cyl :> engine;
    
    metadata engineSelectionRationale : Rationale about engine4cyl {
    	text = "This rationale for selecting the engine4cyl refers to the engineTradeOffAnalysis.";
    	explanation = engineTradeOffAnalysis;
    }
    
    //private import TradeStudies::*;
    //temp added
    abstract analysis def TradeStudy {
        attribute engine;
        attribute engine4cyl;
        attribute engine6cyl;
    }

    analysis engineTradeOffAnalysis:TradeStudy{
        subject alternatives :> engine [2] = (engine4cyl, engine6cyl);

        /* ... */
        
        return selectedEngine :> engine;
     }
}