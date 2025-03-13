package ParameterTest {
    // imported from ScalarValues.kerml
    item def String;
    item def Integer;

	attribute def A {
		attribute x : String;
		attribute y : A;
	}
	
	attribute a : A;
	
	calc def F { in p : A; in q : Integer; return :  Integer; }
	
	attribute f = F(a, 2);
	attribute g = F(q = 1, p = a);
	
	attribute b = A(y=a, x=""); 
	attribute c = A("test2");
}