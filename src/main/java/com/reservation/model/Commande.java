package com.reservation.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Commande {
    private String reference;
    private String etudiantId;
    private String produitId;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private long duree;
    private BigDecimal montantLocation;
    private BigDecimal caution;
    private BigDecimal montantTotal;

    public Commande(String reference, String etudiantId, String produitId,
                    LocalDate dateDebut, LocalDate dateFin, long duree,
                    BigDecimal montantLocation, BigDecimal caution, BigDecimal montantTotal) {
        this.reference = reference;
        this.etudiantId = etudiantId;
        this.produitId = produitId;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.duree = duree;
        this.montantLocation = montantLocation;
        this.caution = caution;
        this.montantTotal = montantTotal;
    }

    public String getReference() { return reference; }
    public String getEtudiantId() { return etudiantId; }
    public String getProduitId() { return produitId; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public long getDuree() { return duree; }
    public BigDecimal getMontantLocation() { return montantLocation; }
    public BigDecimal getCaution() { return caution; }
    public BigDecimal getMontantTotal() { return montantTotal; }
}