package ModelCopilot{
    import ScalarValues::*;

        part def Universe{
            attribute name : String;
            part sysUniverse : SystemUniverse;
            part modelUniverse : ModelUniverse::ModelUniverse;
            connect sysUniverse to modelUniverse;
        }

        part def SystemUniverse :> Universe;

        package ModelUniverse{
            part def ModelUniverse :> Universe{
                part architecture : PriorKnowledgeBasedModel;

                part MLMs : MachineLearningModel[0..*];
                part PKMs : PriorKnowledgeBasedModel[0..*];
                connect MLMs[2..*] to PKMs[6..*];

                part dTCs : ModelCapability[0..*];
            }

            abstract part def Model{
                attribute modelingPurpose : String;

                attribute domain : ModelingDomain;
                enum def ModelingDomain{System; Environment;}

                attribute fidelity : FidelityLevel;
                enum def FidelityLevel{High; Medium; Low;}

                part capabilities : ModelCapability[1..*];

                action def Construct{}
                action def Evolve{}
                action def Query{}
            }

            part def PriorKnowledgeBasedModel :> Model{
                attribute modelingLanguage : ModelingLanguage;
                enum def ModelingLanguage{SysML; Modelica; Simulink;}

                action def Validate{}
                action def Simulate{}

                action def ExecutePKM{
                    in part pkm : PriorKnowledgeBasedModel;
                    action Construct{in pkm1;}
                    then action Execute{in pkm;}
                    out pkm;
                }
            }

            part def MachineLearningModel :> Model{
                attribute dataSources : String;
                attribute architecture : String;

                ref part trainingModels : ModelRepository::modelRepository[0..*];

                action Train{}
                action Tune{}
                action Transfer{}
            }

            part def DomainSpecificLLM :> MachineLearningModel{
                attribute domain : String;
                attribute capabilities : String;
                ref part usedModelRepository : ModelRepository::modelRepository;
            }

            part def ModelCapability{
                part requiredSimulation : Simulation::Simulation[0..*];
                part requiredCoSimulation : Simulation::CoSimulation[0..*];

                action DetermineTestEfficiency{}
                action AnomalyDetection{}
                action PredictPTbehavior{}
            }
        }

        package Simulation{
            part def Simulation{
                attribute fidelity : FidelityLevel;
                attribute tools : ModelingSimulationTool;
                enum def FidelityLevel{High; Medium; Low;}
                enum def ModelingSimulationTool{Papyrus; OpenModelica; CARLA;}

                action Setup{}
                action Execute{}
                action EvaluateResults{}
                action SaveResults{}
            }

            part def CoSimulation :> Simulation{
                attribute types : CoSimulationType[1..*];
                enum def CoSimulationType{MultiDisciplinarySimulation; MultiDomainSimulation; MultiDidelitySimulation;}
                attribute distributed : Boolean;

                action EnhanceDTFidelity{}
                action EnableModelEvolution{}
            }
        }


        package IndividualDefinitions {
            individual part def modelU :> ModelUniverse::ModelUniverse;
        }

        package ModelRepository{
            part def modelRepository{
                part models : ModelUniverse::Model[1..*];
                comment /*This model repository contains all available internal and external models. These models can be used for training ModelUniverse models*/
            }
        }

        package ModelUniverseServices{
            interface def ModelEvolutionSupport{
                end modelBeingEvolved{
                    port def modelBeingEvolved{
                        in part modelin : ModelUniverse::Model;
                    }
                    port modelIn:modelBeingEvolved;
                }
                end modelEvolved{
                    port def modelEvolved{
                        in part modelOut : ModelUniverse::Model;
                    }
                    port modelOut:modelEvolved;
                }
                connect modelBeingEvolved.modelIn to modelEvolved.modelOut;
            }
        }
}