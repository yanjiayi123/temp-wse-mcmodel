action def TakePicture {
    then send S() to b;
    then accept when b.f;
    assign record.names := entries.name;
}