package hu.unideb.inf.allatkert.data.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "CIMKE")
public class CimkeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String nev;

    /** Megjelenítési szín, pl. "#c0392b" */
    @Column(nullable = false, length = 7)
    private String szin;

    public CimkeEntity() {
    }

    public CimkeEntity(String nev, String szin) {
        this.nev = nev;
        this.szin = szin;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNev() { return nev; }
    public void setNev(String nev) { this.nev = nev; }
    public String getSzin() { return szin; }
    public void setSzin(String szin) { this.szin = szin; }
}
