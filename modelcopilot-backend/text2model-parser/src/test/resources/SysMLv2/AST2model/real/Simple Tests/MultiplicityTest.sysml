package MultiplicityTest {
    // imported from ScalarValues.kerml
    item def Integer;
	
	part def P;
	attribute n : Integer = 5;
	
	part a[1];
	part b[0..2] : P;
	part c : P[2..*];
	part d[*];
	
	part e[n];
	part f[n..*];
	part g[1..n];

	attribute def A {
		attribute i : Integer;
		attribute x : A[i];
	}
}