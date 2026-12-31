package fr.echoprint.machine.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.echoprint.machine.model.MachineDto;
import fr.echoprint.machine.service.MachineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/machines")
@Tag(name = "machine", description = "Le parc informatique")
public class MachineController {

    private final MachineService machineService;

    public MachineController(MachineService machineService) {
        this.machineService = machineService;
    }

    @GetMapping
    @Operation(summary = "Lister les machines du parc")
    @ApiResponse(responseCode = "200", description = "La liste des machines, triée par identifiant")
    public List<MachineDto> lister() {
        return machineService.listerMachines();
    }
}