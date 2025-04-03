action def TakePicture {
    first start;
    then merge m;
    then accept S;

    then send S() to b;
    then decide;
        if true then m;
        else done;
}
action b;
action m;
action start;
action done;
part record {
    attribute names;
}
part entries {
    attribute names;
}
attribute def S;