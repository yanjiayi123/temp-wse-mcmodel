action def structuredControl {
    if i < 0 {
        assign i := 0;
    } else if i == 0 {
        assign i := 1;
    } else {
        assign i := i + 1;
    }

    while i > 0 {
        assign i := i - 1;
    } until b;

    loop {
        assign i := i - 1;
    } until b;

    for n in (1, 2, 3) {
        assign i := i * n;
    }
}
item i;
item b;