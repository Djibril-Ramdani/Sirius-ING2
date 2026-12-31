package fr.echoprint.common.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Vérifie que le back tourne, sans dépendre de la BDD (utilisé par le smoke test Jenkins). */
@RestController
@Tag(name = "health", description = "État du backend")
public class HealthController {

    @GetMapping("/api/health")
    @Operation(summary = "Vérifier que le backend tourne")
    @ApiResponse(responseCode = "200", description = "Le backend répond")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}