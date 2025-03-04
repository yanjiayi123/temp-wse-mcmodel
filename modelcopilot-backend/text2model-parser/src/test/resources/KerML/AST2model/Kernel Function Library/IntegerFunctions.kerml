standard library package IntegerFunctions {
	doc
	/*
	 * This package defines functions on Integer values, including concrete specializations of the 
	 * general arithmetic and comparison operations.
	 */

	datatype Integer;
    datatype Natural;
    datatype Rational;
    datatype Boolean;
    datatype String;

	function abs  { in x: Integer[1]; return : Natural[1]; }

	function '+'  { in x: Integer[1]; in y: Integer[0..1]; return : Integer[1]; }
	function '-'  { in x: Integer[1]; in y: Integer[0..1]; return : Integer[1]; }
	function '*'  { in x: Integer[1]; in y: Integer[1]; return : Integer[1]; }
	function '/'  { in x: Integer[1]; in y: Integer[1]; return : Rational[1]; }
	function '**' { in x: Integer[1]; in y: Natural[1]; return : Integer[1]; }
	function '^' { in x: Integer[1]; in y: Natural[1]; return : Integer[1]; }
	function '%'  { in x: Integer[1]; in y: Integer[1]; return : Integer[1]; }
	
	function '<' { in x: Integer[1]; in y: Integer[1]; return : Boolean[1]; }
	function '>' { in x: Integer[1]; in y: Integer[1]; return : Boolean[1]; }
	function '<='  { in x: Integer[1]; in y: Integer[1]; return : Boolean[1]; }
	function '>='  { in x: Integer[1]; in y: Integer[1]; return : Boolean[1]; }

	function max { in x: Integer[1]; in y: Integer[1]; return : Integer[1]; }
	function min { in x: Integer[1]; in y: Integer[1]; return : Integer[1]; }

	function '=='  { in x: Integer[0..1]; in y: Integer[0..1]; return : Boolean[1]; }
	
	function '..'  { in lower: Integer[1]; in upper: Integer[1]; return : Integer[0..*]; }
	
	function ToString { in x: Integer[1]; return : String[1]; }
	function ToNatural { in x: Integer[1]; return : Natural[1]; }
	function ToInteger { in x: String[1]; return : Integer[1]; }
	function sum0;
	function product1;
	function sum { in collection: Integer[0..*];
		return : Integer[1] default sum0(collection, 0);
	}
	
	function product { in collection: Integer[0..*];
		return : Integer[1] default product1(collection, 1);
	}
}	
