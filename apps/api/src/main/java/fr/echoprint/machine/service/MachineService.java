package fr.echoprint.machine.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.echoprint.machine.model.MachineDto;
import fr.echoprint.machine.repository.MachineRepository;

@Service
public class MachineService {

    private final MachineRepository machineRepository;

    public MachineService(MachineRepository machineRepository) {
        this.machineRepository = machineRepository;
    }

    @Transactional(readOnly = true)
    public List<MachineDto> listerMachines() {
        return machineRepository.findAllByOrderByIdAsc().stream()
                .map(MachineDto::from)
                .toList();
    }
}
