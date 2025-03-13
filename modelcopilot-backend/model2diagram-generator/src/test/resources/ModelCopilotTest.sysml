package A{
    variation part def TransmissionChoices :> Transmission {
variant part manual : ManualTransmission;
variant part automatic : AutomaticTransmission;
}
    part def Transmission;
    part def ManualTransmission;
    part def AutomaticTransmission;
}