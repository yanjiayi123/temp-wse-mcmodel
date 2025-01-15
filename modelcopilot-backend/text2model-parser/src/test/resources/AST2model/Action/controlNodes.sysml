action def ControlNodeTest {
    fork fork1;

    // join1 will be performed after both action1
    // and action2 have completed.
    join join1;

    // One of action3 or action4 will be chosen
    // (non-deterministically) to be performed after decision1.
    decide decision1;

    // merge1 will be performed after either action3
    // or action4 have completed.
    merge merge1;
}