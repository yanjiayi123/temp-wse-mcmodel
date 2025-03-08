standard library package Observation {
	doc
	/*
	 * This package models a framework for monitoring Boolean conditions and notifying
	 * registered observers when they change from false to true.
	 */
	 
	datatype Boolean;
	feature self;
	 abstract classifier Anything {
            feature self: Anything[1] subsets things chains things.that;
        }

        abstract feature things: Anything [1..*] nonunique {
            feature that : Anything[1];
        }

        abstract assoc Link specializes Anything {
            doc
            /*
             * Link is the most general association between two or more things.
             */

            readonly feature participant: Anything[2..*] nonunique ordered;
        }

        assoc all BinaryLink specializes Link {
            doc
            /*
             * BinaryLink is the most general binary association between exactly two things,
             * nominally directed from source to target.
             */

            feature participant: Anything[2] nonunique ordered redefines Link::participant;

            readonly end feature source: Anything[0..*] nonunique subsets participant;
            readonly end feature target: Anything[0..*] nonunique subsets participant;
        }

        assoc all SelfLink specializes BinaryLink;

        abstract feature links: Link[0..*] nonunique subsets things;

        abstract feature binaryLinks: BinaryLink[0..*] nonunique subsets links;

        abstract feature selfLinks: SelfLink[0..*] nonunique subsets binaryLinks;

    	abstract class Occurrence{
    	    feature self;
    	    feature this;
    	    feature that;
    	    composite feature suboccurrences;
    	    feature timeEnclosedOccurrences;
    	    portion feature spaceBoundary;
    	    feature innerSpaceDimension;
    	    feature isClosed;
            portion feature spaceSlices;
            feature unionsOf;
    	}
    	abstract feature occurrences;
    	assoc HappensLink;
    	assoc SelfSameLifeLink;
    	assoc all WithinBoth;
    	abstract behavior Performance;
    	abstract step performances;
    	function isEmpty;
    	function notEmpty;
    	function union;
    	function contains;
    	datatype Integer;
    	datatype Natural;
    	abstract class Life;
    	abstract feature onOccurrence;
    	feature afterValues;
    	feature beforeValues;
    	interaction TransferBefore;
    	feature outgoingTransfersFromSelf;
    	behavior BooleanEvaluationResultToMonitorPerformance{
            doc
            /*
             * A BooleanEvaluationResultMonitorPerformance is a EvaluationResultMonitorPerformance
             * that waits for changes in the result of a BooleanEvaluation identified by onOccurrence.
             */

            in bool redefines onOccurrence ;
            out redefines afterValues : Boolean [1];
            out redefines beforeValues : Boolean [1];
                                                          	}
    	abstract behavior IfThenPerformance{
    	    in ifTest : BooleanEvaluation;
    	    in thenClause : Occurrence[0..1];
    	}
    	abstract predicate BooleanEvaluation{
    	    return : Boolean[1];
    	}
    	abstract behavior FeatureWritePerformance{
    	inout feature values : Anything [*] nonunique {
        			doc
        			/*
        			 * Values of the referenced feature, as specified in specializations of this behavior.
        			 */
        		}
    	    in abstract feature onOccurrence : Occurrence [1] {
            			doc
            			/*
            			 * Occurrence with values for the referenced feature in specializations of this behavior.
            			 */
            			 abstract feature startingAt{
            			    abstract feature accessedFeature : Anything [*] nonunique;
            			 }
            		}
            inout feature replacementValues : Anything redefines values [*] nonunique;
    	}

    struct ChangeSignal {
    		doc
    		/*
    		 * A ChangeSignal is a signal to be sent when the Boolean result of its
    		 * changeCondition Expression changes from false to true.
    		 */

    		bool signalCondition {
    			doc
    			/*
    			 * A BooleanExpression whose result is being monitored.
    			 */
    		}

    		feature signalMonitor  {
    			doc
    			/*
    			 * The ChangeMonitor responsible for monitoring the signalCondition.
    			 */
    		}
    	}
    private behavior ObserveChange {
    		doc
    		/*
    		 * Each Performance of ObserveChange waits for the result of the Boolean
    		 * condition of a given ChangeSignal to change from false to true, and, when
    		 * it does, sends the ChangeSignal to a given observer Occurrence.
    		 */

    		in feature changeObserver : Occurrence[1];
    		in feature changeSignal : ChangeSignal[1];

    		composite step wait : IfThenPerformance {
    			doc
    			/*
    			 * If the result of the changeSignal.signalCondition is false, then wait for
    			 * it to become true.
    			 */

    			in bool redefines ifTest {
                				not changeSignal.signalCondition()
                			}
    			in step redefines thenClause : BooleanEvaluationResultToMonitorPerformance {
    				in bool onOccurrence = changeSignal.signalCondition;
    			}
    		}

    	}
    	function including{ in seq: Anything[0..*] ordered nonunique; in values: Anything[0..*] ordered nonunique;
        		return : Anything[0..*] ordered nonunique = union(seq, values);
        	}
    		struct ChangeMonitor {
        		doc
        		/*
        		 * A ChangeMonitor is a collection of ongoing ChangeSignal observations
        		 * for various observer Occurrences. It provides convenient operations for
        		 * starting and canceling the observations it manages.
        		 */

        		private thisMonitor : ChangeMonitor redefines self;
        		private composite feature observations[0..*] : ObserveChange;

        		private behavior AssignObservations specializes FeatureWritePerformance {
        			doc
        			/*
        			 * Assign a replacement set of observations as those being managed by a
        			 * given ChangeMonitor.
        			 */

        			in feature monitor : ChangeMonitor redefines onOccurrence {
        				feature redefines startingAt {
        					feature redefines accessedFeature, observations;
        				}
        			}
        			inout feature redefines replacementValues[0..*] : ObserveChange;
        		}

        		step startObservation {
        			doc
        			/*
        			 * Start an observation of a given ChangeSignal for a given Occurrence.
        			 */

        			in observer : Occurrence[1];
        			in signal : ChangeSignal[1];
        			private composite step observation : ObserveChange {
        				in changeObserver = observer;
        				in changeSignal = signal;
        			}
        			private composite step addObservation : AssignObservations[1] {
        				in monitor = thisMonitor;
        				inout replacementValues = observations->including(observation);
        			}
        		}

        		step cancelObservation {
        			doc
        			/*
        			 * Cancel all observations of a given ChangeSignal for a given Occurrence.
        			 */

        			in observer : Occurrence[1];
        			in signal : ChangeSignal[1];
        			private feature observations[0..*] : ObserveChange =
        				observations->select{in observation : ObserveChange;
        					observation.changeObserver == observer and observation.changeSignal == signal
        				};
        			private composite step removeObservation : AssignObservations[1] {
        				in monitor = thisMonitor;
        				inout replacementValues = observations->excluding(observations);
        			}
        		}
        	}
        	abstract function select;
        	abstract function excluding;
    	private struct DefaultMonitorLife[1] :> ChangeMonitor, Life {
                doc
                /*
                 * DefaultMonitorLife is the classifier of the singleton Life of the defaultMonitor.
                 */
            }

        	readonly feature defaultMonitor[1] : DefaultMonitorLife {
        		doc
        		/*
        		 * defaultMonitor is a single ChangeMonitor that can be used as a default.
        		 */
        	}

}