package org.wse.modelcopilot.util.text2modelparser.exceptions

class ParsingException(ruleName: String) : Exception(
    "Parsing error in rule $ruleName : parsing logic conflicts with syntax rules."
)