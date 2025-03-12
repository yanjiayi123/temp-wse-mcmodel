package ExternalShapeRefExample {
	private import ScalarValues::String;
	//private import ShapeItems::*;
	//private import ISQ::mass;
	//private import SI::mm;

	//temp added
	private import CarWithShapeAndCSG::*;
	attribute def Shell;
	attribute envelopingShapes;
	item shape;

	metadata def ExternalShapeRef {
		doc
		/*
		 * Metadata to reference an externally defined shape.
		 */
	
		attribute purpose : String[1];
		attribute shapeIri : String[1];
	}
	
	part myBatteryUnit {
	    item :>> shape : Shell {
			metadata ExternalShapeRef {
				purpose = "highLoD";
				shapeIri = "file:/detailed-geometry/LEMS-250W_BatteryHousing_Example.step";
			}
		}		

		private item envelopingBoxBatteryUnit : Box :> envelopingShapes {
			:>> length = 140[mm];
			:>> width = 148[mm];
			:>> height = 90[mm];
		}
	}
}