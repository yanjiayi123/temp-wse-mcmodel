package ActionTest {
    // inherited from Actions::actions
    action start;
    action done;

	action def A{ in x; }
	
	action a: A { 
		first start;
		
		action b { in y = x; }
		
		bind x = b.y;
	}
	
	attribute def S;
	
	action a1 {
		first start;		
		then merge m;
		then accept S;
		
		then send S() to b;
		then accept when b.f;
		then decide;
			if true then m;
			else done;
	}
	attribute def Boolean;
	action b {
		attribute f : Boolean;
		ref action a : A;
	}
	
}