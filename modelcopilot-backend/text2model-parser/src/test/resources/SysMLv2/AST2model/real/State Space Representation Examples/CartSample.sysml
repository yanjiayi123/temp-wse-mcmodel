// State Space Representation cart example

package CartSample {
    //private import StateSpaceRepresentation::*;
    //temp added
    package ISQ {
        attribute mass;
        attribute force;
        attribute speed;
        attribute acceleration;
        attribute distance;
        attribute electricPotential;
        attribute electricCharge;
        attribute resistance;
        attribute electricCurrent;
        attribute torque;
        attribute inductance;
        attribute momentOfInertia;
        attribute length;
    }
    abstract attribute def Input;
    abstract attribute def Output;
    abstract attribute def StateSpace;
    abstract attribute def StateDerivative {
        ref stateSpace: StateSpace;
    }
    abstract action def ContinuousStateSpaceDynamics {
        abstract calc getDerivative;
        calc stateSpace;
        calc getOutput;
    }
    abstract calc def GetOutput {
        in input: Input;
        in stateSpace: StateSpace;
        return : Output;
    }

    part def Cart {
        attribute mass :> ISQ::mass;

        attribute def CartInput :> Input {
            attribute force :> ISQ::force;
        }

        attribute def CartOutput :> Output {
            attribute velocity :> ISQ::speed;
        }

        attribute def CartState :> StateSpace {
            attribute velocity :> ISQ::speed;
        }

        attribute def CartStateDerivative :> StateDerivative {
            ref :>> stateSpace : CartState;
            attribute accel :> ISQ::acceleration;
        }
    }

    part def Pusher {
        attribute def PusherOutput :> Output {
            attribute force :> ISQ::force;
        }
    }

    part context {
        part cart : Cart {
            action cartBehavior : ContinuousStateSpaceDynamics {
                in input : CartInput;
                out output : CartOutput;
                :>> stateSpace : CartState;

                calc :>> getDerivative { 
                	in input: CartInput; 
                	in stateSpace: CartState;
                    CartStateDerivative(input.force / mass)
                }
                calc :>> getOutput {
                	in :>> stateSpace : CartState;
                    CartOutput(stateSpace.velocity)
                }
            }
        }
        part pusher : Pusher {
            attribute pusherForce :> ISQ::force;

            action pusherBehavior : ContinuousStateSpaceDynamics {
                in input;
                out output : PusherOutput;
                calc :>> getOutput {
                    PusherOutput(pusherForce)
                }
            }
        }

        //todo
        //flow pusher.pusherBehavior.output.force to cart.cartBehavior.input.force;
    }
}
