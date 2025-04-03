standard library package NaturalFunctions {
	doc
	/*
	 * This package defines functions on Natural values, including concrete specialization of the 
	 * general arithmetic and comparison operations.
	 */

	datatype Natural;
	datatype Boolean;
	datatype String;
	
	function '+'  { in x: Natural[1]; in y: Natural[0..1]; return : Natural[1]; }
	function '*'  { in x: Natural[1]; in y: Natural[1]; return : Natural[1]; }
	function '/'  { in x: Natural[1]; in y: Natural[1]; return : Natural[1]; }
	function '%'  { in x: Natural[1]; in y: Natural[1]; return : Natural[1]; }
	
	function '<'  { in x: Natural[1]; in y: Natural[1]; return : Boolean[1]; }
	function '>'  { in x: Natural[1]; in y: Natural[1]; return : Boolean[1]; }
	function '<=' { in x: Natural[1]; in y: Natural[1]; return : Boolean[1]; }
	function '>=' { in x: Natural[1]; in y: Natural[1]; return : Boolean[1]; }

	function max { in x: Natural[1]; in y: Natural[1]; return : Natural[1]; }
	function min { in x: Natural[1]; in y: Natural[1]; return : Natural[1]; }

	function '==' { in x: Natural[0..1]; in y: Natural[0..1]; return : Boolean[1]; }
	
	function ToString  { in x: Natural[1]; return : String[1]; }
	function ToNatural{ in x: String[1]; return : Natural[1]; }
}	
