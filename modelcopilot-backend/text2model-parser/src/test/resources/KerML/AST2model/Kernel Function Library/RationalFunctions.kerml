standard library package RationalFunctions {
	doc
	/*
	 * This package defines Functions on Rational values, including concrete specializations of the 
	 * general arithmetic and comparison operations.
	 */

	datatype Integer;
	datatype Rational;
	datatype Boolean;
	datatype String;
	
	function rat { in numer: Integer[1]; in denum: Integer[1]; return : Rational[1]; }
	function numer { in rat: Rational[1]; return : Integer[1]; }
	function denom { in rat: Rational[1]; return : Integer[1]; }
	
	function abs  { in x: Rational[1]; return : Rational[1]; }

	function '+'  { in x: Rational[1]; in y: Rational[0..1]; return : Rational[1]; }
	function '-'  { in x: Rational[1]; in y: Rational[0..1]; return : Rational[1]; }
	function '*'  { in x: Rational[1]; in y: Rational[1]; return : Rational[1]; }
	function '/'  { in x: Rational[1]; in y: Rational[1]; return : Rational[1]; }
	function '**'  { in x: Rational[1]; in y: Rational[1]; return : Rational[1]; }
	function '^'  { in x: Rational[1]; in y: Rational[1]; return : Rational[1]; }
	
	function '<'  { in x: Rational[1]; in y: Rational[1]; return : Boolean[1]; }
	function '>'  { in x: Rational[1]; in y: Rational[1]; return : Boolean[1]; }
	function '<='  { in x: Rational[1]; in y: Rational[1]; return : Boolean[1]; }
	function '>='  { in x: Rational[1]; in y: Rational[1]; return : Boolean[1]; }

	function max  { in x: Rational[1]; in y: Rational[1]; return : Rational[1]; }
	function min  { in x: Rational[1]; in y: Rational[1]; return : Rational[1]; }

	function '=='  { in x: Rational[0..1]; in y: Rational[0..1]; return : Boolean[1]; }
	
	function gcd{ in x: Rational[1]; in y: Rational[1]; return : Integer[1]; }
		
	function floor  { in x: Rational[1]; return : Integer[1]; }
	function round  { in x: Rational[1]; return : Integer[1]; }
	
	function ToString  { in x: Rational[1]; return : String[1]; }
	function ToInteger{ in x: Rational[1]; return : Integer[1]; }
	function ToRational{ in x: String[1]; return : Rational[1]; }
	function sum0;
	function product1;
	function sum  { in collection: Rational[0..*];
		return : Rational[1] default sum0(collection, rat(0, 1));
	}
	
	function product  { in collection: Rational[0..*];
		return : Rational[1] default product1(collection, rat(1, 1));
	}	
}
