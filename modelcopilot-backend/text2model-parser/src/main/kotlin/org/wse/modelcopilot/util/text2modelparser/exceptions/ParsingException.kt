package org.wse.modelcopilot.util.text2modelparser.exceptions

class ParsingException(ruleName: String, lineNumber: Int? = null) : Exception(
    if (lineNumber != null)
        "Line $lineNumber: Parsing error in rule $ruleName, parsing logic conflicts with syntax rules."
    else
        "Parsing error in rule $ruleName: parsing logic conflicts with syntax rules."
)