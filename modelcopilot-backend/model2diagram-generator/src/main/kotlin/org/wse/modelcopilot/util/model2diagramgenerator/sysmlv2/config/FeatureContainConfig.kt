package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.config

class FeatureContainConfig {
    companion object {
        val containTree = mapOf(
            "members" to listOf("variants", "directed features", "features"),
            "features" to listOf("attributes", "occurrences", "individuals", "timeslices", "snapshots", "result", "subject"),
            "attributes" to listOf("enums"),
            "occurrences" to listOf("items", "ports", "ends", "actions", "constraints", "require constraints", "assume constraints"),
            "items" to listOf("parts", "actors", "stakeholders"),
            "parts" to listOf("connections", "views", "rending"),
            "connections" to listOf("interfaces", "allocations"),
            "actions" to listOf("flows", "perform actions", "states", "state transition", "calcs"),
            "states" to listOf("exhibit states"),
            "calcs" to listOf("analyses", "verifications", "use cases"),
            "use cases" to listOf("include use cases"),
            "constraints" to listOf("assert constraints", "requirements", "objective", "verifies"),
            "requirements" to listOf("satisfy requirements", "frames", "concerns"),
            "relationships" to listOf("successions"),
            "result" to listOf("calcs")
        )

        val defaultShowingFeatures = setOf("members", "variants", "directed features", "features", "attributes",
            "enums", "occurrences", "items", "parts", "connections", "interfaces", "allocations", "views",
            "rendering", "actors", "stakeholders", "ports", "ends", "actions", "flows", "perform actions",
            "states", "exhibit states", "state transition", "calcs", "analyses", "verifications", "use cases",
            "include use cases", "constraints", "assert constraints", "requirements", "satisfy requirements", "frames",
            "concerns", "objective", "verifies", "require constraints", "assume constraints", "individuals", "timeslices",
            "snapshots", "result", "subject", "relationships", "successions", "docs"
        )
    }
}