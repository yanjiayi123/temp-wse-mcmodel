package ModelCopilot{

    part def Universe;

    enum def ModelType{
        Modelica;
        SysML;
        UML;
    }

    part def test2;

    part test1 : test2;

    part def Model{
        attribute type : ModelType;
    }


    part def ModelEnsemble{
        part models : Model[1..*];
    }

    part def ModelUniverse :> Universe{
        part modelEnsemble : ModelEnsemble[1..*];
    }

    part def Capability;
    part def ApplicationCapability :> Capability;
    part def AssessmentCapability :> Capability;
    part def ModelHandlingCapability :> Capability;

    part def DecisionMaking :> ApplicationCapability;
    part def Uncertainty :> AssessmentCapability;

}