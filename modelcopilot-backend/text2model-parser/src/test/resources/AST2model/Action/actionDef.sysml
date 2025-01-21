action def TakePicture {
    then send S() to b;
    then accept when b.f;
    assign record.names := entries.name;
    then decide;
        if true then m;
        else done;
}
action m;
action done;
part record {
    attribute names;
}
part entries {
    attribute names;
}