package test{
    doc /* This is the test package. */
    variation item def itemChoice{
        variant part part1;
        variant item item1;
    }

    attribute def AttributeDef1{
        attribute attribute1 : AttributeDef1[1..*] ordered nonunique{
            attribute attribute2;
        }
    }

    enum def EnumerationDef1 {
        enum enum1;
        enum enum2;
    }

    occurrence def OccurDef{
        occurrence occur1 : OccurDef;
        part def PartDef1_1 {
            individual part part1 : PartDef1_1;
        }
        part def PartDef1_2 :> PartDef1_1;
        part def PartDef1_3{
            timeslice phase1;
            timeslice phase2;
            snapshot snapshot1;
            snapshot snapshot2;
            snapshot snapshot3 :> snapshot2;
        }
        item def ItemDef1 {
            item item1 : ItemDef1;
        }
        port def PortDef1 {
            port port1 : PortDef1;
            port port2 :>> port1;
        }
    }

    package ConnectionTest {

     part def P {
        part p {
              part x {
                 part x1;
              }
          }
         part y;
         connect p to y;
         part p1 :> p;
         connect p1.x to y;
         connect p1.x.x1 to y;
         connect(p, y, p1.x);
     }
}

    interface def interfaceDef1 {
        interface interface1 : interfaceDef1;
        end port1;
        end port2;
    }

    allocation def allocation1 {
        allocate part1 to part2;
        part part1;
        part part2;
    }

    package FlowConnectionTest {

         action def TakePicture {
             item def Image;
             action focus {
                 out image : Image;
             }
             action shoot {
                 in image : Image;
             }
             // The use of a succession flow connection usage means that focus must
             // complete before the image is transferred, after which shoot can begin.
             succession flow focus.image to shoot.image;
         }

         part def Vehicle {
             part fuelTank {
                 out fuelOut : Fuel;
             }
             part engine {
                 in fuelIn : Fuel;
             }
             part controller;
             // This flow connection usage actually connects the fuelTank to the
             // engine. The transfer moves Fuel from fuelOut to fuelIn.
             flow fuelFlow of flowingFuel : Fuel
                 from fuelTank.fuelOut to engine.fuelIn;
             // The following is equivalent to the above, except without
             // the name and leaving the payload implicit.
             flow fuelTank.fuelOut to engine.fuelIn;
             item def Fuel;
         }

    }

    action def ActionDef1 {
        action action1;
        action action2;
        action action3;
        perform action action1 : ActionDef1;
        perform action2;
        state def StateDef1{
            state state1 : StateDef1;
            exhibit state state1;
            entry action1;
            do action2;
            exit action3;
        }
        state def Camera {
            action focus[*];
            action shoot[*];
            succession multiFocusing first focus[0..1] then focus[0..1];
        }
        state def OnOff1 {
            entry action init;
            transition first init then off;
            state off;
            state on;
            transition off_on first off then on;
            transition on_off first on then off;
        }
    }

    calc def Acceleration {
        calc acc : Acceleration {
            in tp;
            in tm;
            in v;
            return a;
        }
        constraint constraint1;
        assert constraint constraint2;
	}

    requirement def RequirementDef1 {
        requirement def RequirementDef2 {
            doc /* ... */
            subject mySubject;
            require require2;
            assume constraint1;
        }
        requirement require2;
        constraint constraint1;
        satisfy require2;
    }

    requirement def BrakingRequirement {
        subject vehicle;
        actor environment;
        stakeholder driver;
        attribute speedLimit;
        attribute maxBrakingDistance;
        assume constraint {
            doc /* The environment conditions are poor. */
        }
        frame concern concern1;
    }

    case def FaultRecovery {
        requirement requirement1;
        objective {
            attribute test;
            doc
            /* The engineer determines the cause of the system fault and resolves it returning the
            system to nominal operation. */
            verify requirement1;
        }
        analysis analysis1;
        verification verification1;
        use case def usecase1 {
            include use case usecase2;
        }
        use case usecase2;
    }

    view def ViewDef1 {
        viewpoint viewpoint1;
        item asTable;
        satisfy viewpoint1;
        filter @PartUsage;
        render asTable;
    }


}
