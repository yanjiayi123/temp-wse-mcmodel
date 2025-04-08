// /** Mandatory Services and Systems */
library package AHFCoreLib {
	private import AHFProfileLib::*;
	private import ScalarValues::*;
	private import AHFProfileMetadata::*;

	port def ServiceDiscovery {
		// The functionalities as Requests (Operations) cannot be defined yet
		// We could consider using flows to designate the functionalities
	}
	
	port def ServiceDiscoveryDD :> ServiceDiscovery{
	}
		
	port def Authorisation {
		attribute publickey:String; // just as examples
	}

	port def AuthorisationDD :> Authorisation{
	}

	
	ArrowheadCore{
		// /** Design Level */
		// First the system definitions (SysD) of core systems
		
		service_registry {
			#service serviceDiscovery : ServiceDiscovery ;
		}
		
		authorization{
			#service authorisation : Authorisation;
			attribute protocol:String = "HTTP";
		}
		
		orchestrationDesign; // just indicated for now
		
		// /** Design Description level */		
		service_registry_DD :> service_registry{
			#servicedd :>> serviceDiscovery:ServiceDiscoveryDD {
				#idd serviceDiscovery_HTTP ;// nested port for HTTP protocol
				// here we refer the functionalities like operation Register etc.
				#idd serviceDiscovery_MQTT ; // nested port for MQTT protocol
			}
		}
		
		authorization_DD :> authorization{
			#servicedd :>> authorisation {
				#idd authorisation_HTTP ; // nested port for HTTP protocol
				#idd authorisation_MQTT ; // nested port for MQTT protocol
			}
			action Echo_behavior :> ServiceMethod;
		}
	}
}