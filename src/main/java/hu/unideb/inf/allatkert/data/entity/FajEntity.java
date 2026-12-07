package hu.unideb.inf.allatkert.data.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "FAJ")
public class FajEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nev;

    @Column(name = "latin_nev", length = 100)
    private String latinNev;

    /** Természetvédelmi státusz (IUCN), pl. "Sebezhető" */
    @Column(nullable = false, length = 40)
    private String statusz;

    /** Pl. ragadozó, növényevő, mindenevő */
    @Column(nullable = false, length = 30)
    private String taplalkozas;

    @Column(length = 1000)
    private String leiras;

    public FajEntity() {
    }

    public FajEntity(String nev, String latinNev, String statusz, String taplalkozas, String leiras) {
        this.nev = nev;
        this.latinNev = latinNev;
        this.statusz = statusz;
        this.taplalkozas = taplalkozas;
        this.leiras = leiras;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }
    public String getLatinNev() { return latinNev; }
    public void setLatinNev(String latinNev) { this.latinNev = latinNev; }
    public String getStatusz() { return statusz; }
    public void setStatusz(String statusz) { this.statusz = statusz; }
    public String getTaplalkozas() { return taplalkozas; }
    public void setTaplalkozas(String taplalkozas) { this.taplalkozas = taplalkozas; }
    public String getLeiras() { return leiras; }
    public void setLeiras(String leiras) { this.leiras = leiras; }
}
