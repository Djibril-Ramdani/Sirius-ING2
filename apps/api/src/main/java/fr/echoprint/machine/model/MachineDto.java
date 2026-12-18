package fr.echoprint.machine.model;

/** Représentation JSON d'une machine renvoyée par l'API. */
public record MachineDto(Long id, String nom, String type, String site, Integer puissanceW, boolean critique) {

    public static MachineDto from(Machine m) {
        return new MachineDto(m.getId(), m.getNom(), m.getType(), m.getSite(), m.getPuissanceW(), m.isCritique());
    }
}
