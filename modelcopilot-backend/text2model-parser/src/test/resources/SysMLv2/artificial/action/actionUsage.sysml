package ActionTest {
	action def A{ in x; }

	action a: A {
		first start;

		action b { in y = x; }

		bind x = b.y;
	}

    action a1 {
        then send S() to b;
        then accept when b.f;
        then decide;
            if true then m;
            else done;
    }

    action def RecordNames {
        in item record : Record;
        in item entries : Entry[1..*];
        // "entries.name" evaluates to the names of all entries.
        // These values are assigned to the "names" feature of "record".
        assign record.names := entries.name;
    }

}