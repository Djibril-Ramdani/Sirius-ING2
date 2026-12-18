package fr.echoprint.machine.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Machine du parc informatique (table machine). */
@Entity
@Table(name = "machine")
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String site;

    @Column(name = "puissance_w", nullable = false)
    private Integer puissanceW;

    @Column(nullable = false)
    private boolean critique;

    protected Machine() {
        // requis par JPA
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getType() { return type; }
    public String getSite() { return site; }
    public Integer getPuissanceW() { return puissanceW; }
    public boolean isCritique() { return critique; }
}
