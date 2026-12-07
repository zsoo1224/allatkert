package hu.unideb.inf.allatkert.data.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "ALLAT")
public class AllatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nev;

    /** "hím" vagy "nőstény" */
    @Column(length = 10)
    private String nem;

    @Column(name = "szuldat")
    private LocalDate szuletesiDatum;

    @Column(name = "erkezes")
    private LocalDate erkezesDatum;

    @Column(length = 1000)
    private String megjegyzes;

    @ManyToOne(optional = false)
    @JoinColumn(name = "faj_id")
    private FajEntity faj;

    @ManyToOne(optional = false)
    @JoinColumn(name = "kifuto_id")
    private KifutoEntity kifuto;

    @ManyToMany
    @JoinTable(name = "ALLAT_CIMKE",
            joinColumns = @JoinColumn(name = "allat_id"),
            inverseJoinColumns = @JoinColumn(name = "cimke_id"))
    private Set<CimkeEntity> cimkek = new HashSet<>();

    public AllatEntity() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }
    public String getNem() { return nem; }
    public void setNem(String nem) { this.nem = nem; }
    public LocalDate getSzuletesiDatum() { return szuletesiDatum; }
    public void setSzuletesiDatum(LocalDate szuletesiDatum) { this.szuletesiDatum = szuletesiDatum; }
    public LocalDate getErkezesDatum() { return erkezesDatum; }
    public void setErkezesDatum(LocalDate erkezesDatum) { this.erkezesDatum = erkezesDatum; }
    public String getMegjegyzes() { return megjegyzes; }
    public void setMegjegyzes(String megjegyzes) { this.megjegyzes = megjegyzes; }
    public FajEntity getFaj() { return faj; }
    public void setFaj(FajEntity faj) { this.faj = faj; }
    public KifutoEntity getKifuto() { return kifuto; }
    public void setKifuto(KifutoEntity kifuto) { this.kifuto = kifuto; }
    public Set<CimkeEntity> getCimkek() { return cimkek; }
    public void setCimkek(Set<CimkeEntity> cimkek) { this.cimkek = cimkek; }
}
