package com.commune.app.socle.controller;


import com.commune.app.socle.dto.AgentRequest;
import com.commune.app.socle.dto.AgentResponse;
import com.commune.app.socle.service.AgentService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/socle/agents")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    // Intégration : exposition de la liste des agents.
    @GetMapping
    public ResponseEntity<List<AgentResponse>> listerAgents() {
        return ResponseEntity.ok(agentService.listerAgents());
    }

    // Intégration : exposition de la consultation d'un agent.
    @GetMapping("/{idAgent}")
    public ResponseEntity<AgentResponse> consulterAgent(@PathVariable String idAgent) {
        return ResponseEntity.ok(agentService.consulterAgent(idAgent));
    }

    // Intégration : exposition de la création d'un agent.
    @PostMapping
    public ResponseEntity<AgentResponse> creerAgent(@RequestBody AgentRequest requete) {
        return ResponseEntity.ok(agentService.creerAgent(requete));
    }

    // Intégration : exposition de la modification d'un agent.
    @PutMapping("/{idAgent}")
    public ResponseEntity<AgentResponse> modifierAgent(
            @PathVariable String idAgent,
            @RequestBody AgentRequest requete) {
        return ResponseEntity.ok(agentService.modifierAgent(idAgent, requete));
    }

    // Intégration : exposition de la désactivation d'un agent.
    @PatchMapping("/{idAgent}/desactivation")
    public ResponseEntity<Void> desactiverAgent(@PathVariable String idAgent) {
        agentService.desactiverAgent(idAgent);
        return ResponseEntity.noContent().build();
    }

     @GetMapping("/personnes")
    public ResponseEntity<List<AgentResponse>> rechercherAgents(
            @RequestParam String recherche) {
        return ResponseEntity.ok(agentService.rechercherAgents(recherche));
    }

}