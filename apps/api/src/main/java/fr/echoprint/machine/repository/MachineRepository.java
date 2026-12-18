package fr.echoprint.machine.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.echoprint.machine.model.Machine;

public interface MachineRepository extends JpaRepository<Machine, Long> {

    List<Machine> findAllByOrderByIdAsc();
}
