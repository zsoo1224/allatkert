package hu.unideb.inf.allatkert.data.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "EGESZSEGUGYI_BEJEGYZES")
public class EgeszsegugyiBejegyzesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "allat_id")
    private AllatEntity allat;

    /** A bejegyzést rögzítő állatorvos */
    @ManyToOne(optional = false)
    @JoinColumn(name = "allatorvos_id")
    private FelhasznaloEntity allatorvos;

    @Column(nullable = false)
    private LocalDate datum;

    @Column(nullable = false, length = 200)
    private String diagnozis;

    @Column(length = 1000)
    private String kezeles;

    @Column(name = "kovetkezo_vizsgalat")
    private LocalDate kovetkezoVizsgalat;

    public EgeszsegugyiBejegyzesEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public AllatEntity getAllat() { return allat; }
    public void setAllat(AllatEntity allat) { this.allat = allat; }
    public FelhasznaloEntity getAllatorvos() { return allatorvos; }
    public void setAllatorvos(FelhasznaloEntity allatorvos) { this.allatorvos = allatorvos; }
    public LocalDate getDatum() { return datum; }
    public void setDatum(LocalDate datum) { this.datum = datum; }
    public String getDiagnozis() { return diagnozis; }
    public void setDiagnozis(String diagnozis) { this.diagnozis = diagnozis; }
    public String getKezeles() { return kezeles; }
    public void setKezeles(String kezeles) { this.kezeles = kezeles; }
    public LocalDate getKovetkezoVizsgalat() { return kovetkezoVizsgalat; }
    public void setKovetkezoVizsgalat(LocalDate kovetkezoVizsgalat) { this.kovetkezoVizsgalat = kovetkezoVizsgalat; }
}
