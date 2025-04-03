package CarWithEnvelopingShape {
	//private import ShapeItems::Box;
	//private import SI::mm;

    //temp added
	item def Box {
	    attribute length;
	    attribute width;
	    attribute height;
	}
	attribute mm;
	item boundingShapes;

	part def Car {
		doc
		/*
		 * Example car with simple enveloping shape that is a solid box
		 */
	
		item boundingBox : Box [1] :> boundingShapes {
			:>> length = 4800 [mm];
			:>> width  = 1840 [mm];
			:>> height = 1350 [mm];
		}
	}
}