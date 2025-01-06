action def ControlNodeTest {
    fork fork1;
    first fork1 then action1;
    first fork1 then action2;

    action action1;
    action action2;

    // join1 will be performed after both action1
    // and action2 have completed.
    first action1 then join1;
    first action2 then join1;
    join join1;

    first join1 then decision1;

    // One of action3 or action4 will be chosen
    // (non-deterministically) to be performed after decision1.
    decide decision1;
    first decision1 then action3;
    first decision1 then action4;

    action action3;
    action action4;

    // merge1 will be performed after either action3
    // or action4 have completed.
    first action3 then merge1;
    first action4 then merge1;
    merge merge1;
}