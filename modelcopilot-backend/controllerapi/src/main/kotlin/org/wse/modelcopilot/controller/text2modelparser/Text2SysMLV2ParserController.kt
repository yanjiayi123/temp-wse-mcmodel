package org.wse.modelcopilot.controller.text2modelparser

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.wse.modelcopilot.controller.text2modelparser.dto.SysMLV2ModelDto
import org.wse.modelcopilot.controller.text2modelparser.dto.TextModelsDto


@RestController
@RequestMapping(path = ["/api/text2model"])
class Text2SysMLV2ParserController {

    @PostMapping(path = ["/submit"])
    fun submit(@RequestBody textModelsDto: TextModelsDto) : ResponseEntity<SysMLV2ModelDto>{


        return ResponseEntity.status(400).build()
    }


    @GetMapping(path = ["/test/{x}"])
    fun test(@PathVariable("x") x : String) : ResponseEntity<String>{


        return ResponseEntity.ok("Welcome ModelCopilot $x")
    }

}