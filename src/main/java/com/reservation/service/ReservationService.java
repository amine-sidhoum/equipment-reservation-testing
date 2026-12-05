package com.reservation.service;

import com.reservation.exception.ReservationException;
import com.reservation.model.Commande;
import com.reservation.model.Etudiant;
import com.reservation.model.Produit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReservationService {
    private List<Etudiant> etudiants = new ArrayList<>();
    private List<Produit> produits = new ArrayList<>();
    private List<Commande> commandes = new ArrayList<>();

    public void ajouterEtudiant(Etudiant e) { etudiants.add(e); }
    public void ajouterProduit(Produit p) { produits.add(p); }
    public List<Commande> getCommandes() { return commandes; }

    public Commande reserver(String etudiantId, String produitId, LocalDate dateDebut, LocalDate dateFin, LocalDate dateCourante) {

        // RG01: Paramètres obligatoires
        if (etudiantId == null || etudiantId.trim().isEmpty() ||
                produitId == null || produitId.trim().isEmpty() ||
                dateDebut == null || dateFin == null) {
            throw new ReservationException("RG01: Identifiants et dates obligatoires.");
        }

        // RG02: Date de début >= date courante
        if (dateDebut.isBefore(dateCourante)) {
            throw new ReservationException("RG02: La date de début doit être postérieure ou égale à la date courante.");
        }

        // RG03: Date de fin >= date de début
        if (dateFin.isBefore(dateDebut)) {
            throw new ReservationException("RG03: La date de fin doit être postérieure ou égale à la date de début.");
        }

        // RG04: Durée en jours calendaires incluses
        long duree = ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;

        // RG06: Durée maximale = 7 jours
        if (duree > 7) {
            throw new ReservationException("RG06: La durée maximale est de 7 jours.");
        }

        // RG05: Existence de l'étudiant et du produit en mémoire
        Etudiant etudiant = etudiants.stream().filter(e -> e.getId().equals(etudiantId)).findFirst()
                .orElseThrow(() -> new ReservationException("RG05: Étudiant introuvable."));

        Produit produit = produits.stream().filter(p -> p.getId().equals(produitId)).findFirst()
                .orElseThrow(() -> new ReservationException("RG05: Produit introuvable."));

        // RG07: Max 2 commandes en cours ou à venir
        long activeCount = commandes.stream()
                .filter(c -> c.getEtudiantId().equals(etudiantId))
                .filter(c -> !c.getDateFin().isBefore(dateCourante))
                .count();
        if (activeCount >= 2) {
            throw new ReservationException("RG07: L'étudiant a déjà 2 commandes en cours ou à venir.");
        }

        // RG08: Vérification de la disponibilité (pas de chevauchement)
        for (Commande c : commandes) {
            if (c.getProduitId().equals(produitId)) {
                // التحقق من عدم التداخل بطريقة مبسطة جداً لـ JaCoCo
                boolean overlap = !dateFin.isBefore(c.getDateDebut()) && !dateDebut.isAfter(c.getDateFin());
                if (overlap) {
                    throw new ReservationException("RG08: Le produit n'est pas disponible sur cette période.");
                }
            }
        }

        // RG10, RG11, RG12: Calculs monétaires (BigDecimal + HALF_UP)
        BigDecimal montantLocation = produit.getTarifJournalier()
                .multiply(BigDecimal.valueOf(duree))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal montantTotal = montantLocation.add(produit.getCaution())
                .setScale(2, RoundingMode.HALF_UP);

        // RG13: Référence unique
        String reference = "CMD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Commande nouvelleCommande = new Commande(reference, etudiantId, produitId, dateDebut, dateFin, duree, montantLocation, produit.getCaution(), montantTotal);

        // RG14: Ajout à la liste seulement si tout est valide (aucune modification en cas d'erreur)
        commandes.add(nouvelleCommande);

        return nouvelleCommande;
    }
}