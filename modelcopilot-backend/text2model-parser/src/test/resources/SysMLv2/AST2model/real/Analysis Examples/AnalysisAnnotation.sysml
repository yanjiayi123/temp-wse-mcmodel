package AnalysisAnnotation {
	private import ScalarValues::*;

	action def ComputeDynamics {
		metadata def ToolExecution {
			toolName = "ModelCenter";
			uri = "aserv://localhost/Vehicle/Equation1";
		}
		metadata def ToolVariable {
    		doc
    		/*
    		 * ToolVariable metadata is used in the context of an action that has
    		 * been annotated with ToolExecution metadata. It is used to annotate
    		 * a parameter or other feature of the action with the name of the
    		 * variable in the tool that is to correspond to the annotated
    		 * feature.
    		 */

    		attribute name : String;
    	}
    	attribute TimeValue;
		in dt : TimeValue             { @ToolVariable { name = "deltaT"; } }

	}

}