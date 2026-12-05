package com.reservation;
import com.reservation.service.ReservationService;

import com.reservation.exception.ReservationException;
import com.reservation.model.Commande;
import com.reservation.model.Etudiant;
import com.reservation.model.Produit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    private ReservationService service;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        service = new ReservationService();
        today = LocalDate.of(2026, 11, 15);

        service.ajouterEtudiant(new Etudiant("E01", "Sidhoum", "Amine"));
        service.ajouterEtudiant(new Etudiant("E02", "simo", "live"));
        service.ajouterProduit(new Produit("P01", "PC Portable", BigDecimal.valueOf(10.00), BigDecimal.valueOf(100.00)));
        service.ajouterProduit(new Produit("P02", "Projecteur", BigDecimal.valueOf(15.00), BigDecimal.valueOf(50.00)));
    }

    // =========================================================================
    // TC01 - TC06 : RG01 (Paramètres obligatoires)
    // =========================================================================

    @Test
    void TC01_idEtudiantNull_ThrowsException() {
        assertThrows(ReservationException.class, () ->
                service.reserver(null, "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), today));
        assertEquals(0, service.getCommandes().size());
    }

    @Test
    void TC02_idEtudiantEmpty_ThrowsException() {
        assertThrows(ReservationException.class, () ->
                service.reserver("", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), today));
        assertEquals(0, service.getCommandes().size());
    }

    @Test
    void TC03_idEtudiantBlankSpaces_ThrowsException() {
        assertThrows(ReservationException.class, () ->
                service.reserver("   ", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), today));
        assertEquals(0, service.getCommandes().size());
    }

    @Test
    void TC04_idProduitNullOrEmpty_ThrowsException() {
        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), today));
        assertThrows(ReservationException.class, () ->
                service.reserver("E01", null, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), today));
    }

    @Test
    void TC05_dateDebutNull_ThrowsException() {
        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "P01", null, LocalDate.of(2026, 12, 12), today));
    }

    @Test
    void TC06_dateFinNull_ThrowsException() {
        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), null, today));
    }

    // =========================================================================
    // TC07 - TC09 : RG02 (Date de début vs date courante)
    // =========================================================================

    @Test
    void TC07_dateDebutAnterieureDateCourante_ThrowsException() {
        LocalDate dateDebut = LocalDate.of(2026, 11, 30); // 30/11/2026 < 01/12/2026
        LocalDate dateCouranteCustom = LocalDate.of(2026, 12, 1);
        LocalDate dateFin = LocalDate.of(2026, 12, 5);

        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "P01", dateDebut, dateFin, dateCouranteCustom));
    }

    @Test
    void TC08_dateDebutEgaleDateCourante_Accepted() {
        LocalDate dateDebut = LocalDate.of(2026, 12, 1);
        LocalDate dateCouranteCustom = LocalDate.of(2026, 12, 1);
        LocalDate dateFin = LocalDate.of(2026, 12, 3);

        assertDoesNotThrow(() ->
                service.reserver("E01", "P01", dateDebut, dateFin, dateCouranteCustom));
    }

    @Test
    void TC09_dateDebutFuture_Accepted() {
        LocalDate dateDebut = LocalDate.of(2026, 12, 2);
        LocalDate dateCouranteCustom = LocalDate.of(2026, 12, 1);
        LocalDate dateFin = LocalDate.of(2026, 12, 5);

        assertDoesNotThrow(() ->
                service.reserver("E01", "P01", dateDebut, dateFin, dateCouranteCustom));
    }

    // =========================================================================
    // TC10 - TC11 : RG03 (Date de fin vs date de début)
    // =========================================================================

    @Test
    void TC10_dateFinAnterieureDebut_ThrowsException() {
        LocalDate debut = LocalDate.of(2026, 12, 5);
        LocalDate fin = LocalDate.of(2026, 12, 4);

        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "P01", debut, fin, today));
    }

    @Test
    void TC11_dateFinEgaleDebut_AcceptedDurationOneDay() {
        LocalDate debut = LocalDate.of(2026, 12, 10);
        LocalDate fin = LocalDate.of(2026, 12, 10);

        Commande cmd = service.reserver("E01", "P01", debut, fin, today);
        assertEquals(1, cmd.getDuree());
    }

    // =========================================================================
    // TC12 - TC13 : RG04 (Calcul de la durée)
    // =========================================================================

    @Test
    void TC12_dureeUnJour() {
        Commande cmd = service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10), today);
        assertEquals(1, cmd.getDuree());
    }

    @Test
    void TC13_dureeCinqJours() {
        Commande cmd = service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14), today);
        assertEquals(5, cmd.getDuree());
    }

    // =========================================================================
    // TC14 - TC15 : RG05 (Existence en mémoire)
    // =========================================================================

    @Test
    void TC14_etudiantInconnu_ThrowsException() {
        assertThrows(ReservationException.class, () ->
                service.reserver("INCONNU", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), today));
    }

    @Test
    void TC15_produitInconnu_ThrowsException() {
        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "INCONNU", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), today));
    }

    // =========================================================================
    // TC16 - TC17 : RG06 (Durée maximale de 7 jours)
    // =========================================================================

    @Test
    void TC16_dureeExacteSeptJours_Accepted() {
        LocalDate debut = LocalDate.of(2026, 12, 10);
        LocalDate fin = LocalDate.of(2026, 12, 16); // 7 jours
        assertDoesNotThrow(() -> service.reserver("E01", "P01", debut, fin, today));
    }

    @Test
    void TC17_dureeHuitJours_ThrowsException() {
        LocalDate debut = LocalDate.of(2026, 12, 10);
        LocalDate fin = LocalDate.of(2026, 12, 17); // 8 jours
        assertThrows(ReservationException.class, () -> service.reserver("E01", "P01", debut, fin, today));
    }

    // =========================================================================
    // TC18 - TC21 : RG07 (Quota max 2 commandes en cours ou à venir)
    // =========================================================================

    @Test
    void TC18_quotaMaxDeuxCommandesValides() {
        service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11), today);
        assertDoesNotThrow(() ->
                service.reserver("E01", "P02", LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 13), today));
    }

    @Test
    void TC19_depassementQuotaDeuxCommandes_ThrowsException() {
        service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11), today);
        service.reserver("E01", "P02", LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 13), today);

        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "P01", LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 16), today));
    }

    @Test
    void TC20_ancienneCommandePasseeNonComptabilisee() {
        service.getCommandes().clear();

        Commande ancienneCmd = new Commande(
                "CMD-OLD", "E01", "P01",
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10),
                5, BigDecimal.valueOf(50), BigDecimal.valueOf(100), BigDecimal.valueOf(150)
        );
        service.getCommandes().add(ancienneCmd);

        assertDoesNotThrow(() ->
                service.reserver("E01", "P01", LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 17), today));

        assertDoesNotThrow(() ->
                service.reserver("E01", "P02", LocalDate.of(2026, 11, 18), LocalDate.of(2026, 11, 19), today));
    }

    @Test
    void TC21_commandeFinEgaleDateCouranteComptabilisee() {
        service.reserver("E01", "P01", LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 10), today);
        service.reserver("E01", "P02", LocalDate.of(2026, 12, 11), LocalDate.of(2026, 12, 12), today);

        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "P01", LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 16), today));
    }

    // =========================================================================
    // TC22 - TC25 : RG08 (Disponibilité et chevauchement)
    // =========================================================================

    @Test
    void TC22_chevauchementPeriodeProduit_ThrowsException() {
        service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14), today);

        assertThrows(ReservationException.class, () ->
                service.reserver("E02", "P01", LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 15), today));
    }

    @Test
    void TC23_chevauchementBornesIncluses_ThrowsException() {
        service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), today);

        assertThrows(ReservationException.class, () ->
                service.reserver("E02", "P01", LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 15), today));
    }

    @Test
    void TC24_periodesAdjacentesSansJourCommun_Accepted() {
        service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11), today);

        assertDoesNotThrow(() ->
                service.reserver("E02", "P01", LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 14), today));
    }

    @Test
    void TC25_autreProduitMemePeriode_Accepted() {
        service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14), today);

        assertDoesNotThrow(() ->
                service.reserver("E02", "P02", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14), today));
    }

    @Test
    void TC38_periodeAvantReservationExistante_Accepted() {

        // Reservation existante : du 13 au 14 decembre
        service.reserver(
                "E01",
                "P01",
                LocalDate.of(2026, 12, 13),
                LocalDate.of(2026, 12, 14),
                today
        );

        // Nouvelle reservation : du 10 au 12 decembre
        // Elle se termine avant le debut de la reservation existante
        Commande cmd = assertDoesNotThrow(() ->
                service.reserver(
                        "E02",
                        "P01",
                        LocalDate.of(2026, 12, 10),
                        LocalDate.of(2026, 12, 12),
                        today
                )
        );

        assertNotNull(cmd);
        assertEquals(2, service.getCommandes().size());
    }

    // =========================================================================
    // TC26 - TC29 : RG09 (Critères de création du produit)
    // =========================================================================

    @Test
    void TC26_produitTarifZero_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Produit("P_ERR", "Test", BigDecimal.ZERO, BigDecimal.valueOf(100)));
    }

    @Test
    void TC27_produitTarifNegatif_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Produit("P_ERR", "Test", BigDecimal.valueOf(-5), BigDecimal.valueOf(100)));
    }

    @Test
    void TC28_produitCautionNulle_Accepted() {
        Produit p = assertDoesNotThrow(() ->
                new Produit("P_OK", "Test", BigDecimal.valueOf(10), BigDecimal.ZERO));
        assertEquals(0, BigDecimal.ZERO.compareTo(p.getCaution()));
    }

    @Test
    void TC29_produitCautionNegative_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new Produit("P_ERR", "Test", BigDecimal.valueOf(10), BigDecimal.valueOf(-10)));
    }

    // =========================================================================
    // TC30 - TC33 : RG10, RG11, RG12 (Calculs monétaires & Half_Up)
    // =========================================================================

    @Test
    void TC30_montantLocationCalcul() {
        // Tarif = 10.00, Duree = 5 -> Location = 50.00
        Commande cmd = service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14), today);
        assertEquals(0, BigDecimal.valueOf(50.00).setScale(2).compareTo(cmd.getMontantLocation()));
    }

    @Test
    void TC31_montantTotalCalcul() {
        // Location = 50.00, Caution = 100.00 -> Total = 150.00
        Commande cmd = service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14), today);
        assertEquals(0, BigDecimal.valueOf(150.00).setScale(2).compareTo(cmd.getMontantTotal()));
    }

    @Test
    void TC32_arrondiHalfUpDecimales() {
        service.ajouterProduit(new Produit("P_DEC", "Decimal", BigDecimal.valueOf(10.005), BigDecimal.ZERO));
        Commande cmd = service.reserver("E01", "P_DEC", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10), today);

        // 10.005 * 1 = 10.005 -> Arrondi HALF_UP à deux décimales donne 10.01
        assertEquals(0, new BigDecimal("10.01").compareTo(cmd.getMontantLocation()));
        assertEquals(0, new BigDecimal("10.01").compareTo(cmd.getMontantTotal()));
    }

    @Test
    void TC33_arrondiEtAdditionCaution() {
        service.ajouterProduit(new Produit("P_MIX", "Mix", BigDecimal.valueOf(3.333), BigDecimal.valueOf(15.50)));
        Commande cmd = service.reserver("E01", "P_MIX", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12), today);
        // Location = 3.333 * 3 = 9.999 -> Arrondi à 10.00
        // Total = 10.00 + 15.50 = 25.50
        assertEquals(0, new BigDecimal("10.00").compareTo(cmd.getMontantLocation()));
        assertEquals(0, new BigDecimal("25.50").compareTo(cmd.getMontantTotal()));
    }

    // =========================================================================
    // TC34 : RG13 (Référence unique)
    // =========================================================================

    @Test
    void TC34_referenceUniqueEtNonNulle() {
        Commande cmd1 = service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10), today);
        Commande cmd2 = service.reserver("E02", "P01", LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 12), today);

        assertNotNull(cmd1.getReference());
        assertNotNull(cmd2.getReference());
        assertNotEquals(cmd1.getReference(), cmd2.getReference());
    }

    // =========================================================================
    // TC35 - TC36 : RG14 (Immuabilité de la liste en cas d'erreur)
    // =========================================================================

    @Test
    void TC35_listeInchangeeEnCasErreurValidation() {
        int sizeBefore = service.getCommandes().size();

        LocalDate debutInvalide = LocalDate.of(2026, 11, 10);
        LocalDate fin = LocalDate.of(2026, 11, 18);

        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "P01", debutInvalide, fin, today));

        assertEquals(sizeBefore, service.getCommandes().size());
    }

    @Test
    void TC36_listeInchangeeEnCasErreurQuotaOuDispo() {
        service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11), today);
        service.reserver("E01", "P02", LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 13), today);

        int sizeBefore = service.getCommandes().size();

        assertThrows(ReservationException.class, () ->
                service.reserver("E01", "P01", LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 16), today));

        assertEquals(sizeBefore, service.getCommandes().size());
    }

    // =========================================================================
    // TC37 : Cas Nominal Global (RG01-RG14)
    // =========================================================================

    @Test
    void TC37_reservationValideGlobaleNominale() {
        Commande cmd = assertDoesNotThrow(() ->
                service.reserver("E01", "P01", LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 14), today));

        assertNotNull(cmd.getReference());
        assertEquals(5, cmd.getDuree());
        assertEquals(0, BigDecimal.valueOf(50.00).setScale(2).compareTo(cmd.getMontantLocation()));
        assertEquals(0, BigDecimal.valueOf(100.00).setScale(2).compareTo(cmd.getCaution()));
        assertEquals(0, BigDecimal.valueOf(150.00).setScale(2).compareTo(cmd.getMontantTotal()));
        assertEquals(1, service.getCommandes().size());
    }

    @Test
    void testGettersEtConstructeursModeles() {
        Etudiant etudiant = new Etudiant("E01", "Sidhoum", "Amine");
        assertEquals("Sidhoum", etudiant.getNom());
        assertEquals("Amine", etudiant.getPrenom());

        Produit produit = new Produit("P01", "PC Portable", BigDecimal.valueOf(10), BigDecimal.valueOf(100));
        assertEquals("PC Portable", produit.getLibelle());
        assertEquals(BigDecimal.valueOf(10), produit.getTarifJournalier());
        assertEquals(BigDecimal.valueOf(100), produit.getCaution());

        assertThrows(IllegalArgumentException.class, () -> new Produit("P02", "Test", BigDecimal.ZERO, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new Produit("P03", "Test", BigDecimal.valueOf(-5), BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new Produit("P04", "Test", BigDecimal.TEN, BigDecimal.valueOf(-1)));
    }
    @Test
    void testCouvertureCompleteModelesEtBranches() {
        Etudiant etudiant = new Etudiant("E01", "Sidhoum", "Amine");
        assertEquals("Sidhoum", etudiant.getNom());
        assertEquals("Amine", etudiant.getPrenom());

        Produit produit = new Produit("P01", "PC Portable", BigDecimal.valueOf(10), BigDecimal.valueOf(100));
        assertEquals("PC Portable", produit.getLibelle());
        assertEquals(BigDecimal.valueOf(10), produit.getTarifJournalier());
        assertEquals(BigDecimal.valueOf(100), produit.getCaution());

        assertThrows(IllegalArgumentException.class, () -> new Produit("P02", "Test", null, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new Produit("P03", "Test", BigDecimal.ZERO, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new Produit("P04", "Test", BigDecimal.valueOf(-1), BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> new Produit("P05", "Test", BigDecimal.TEN, null));
        assertThrows(IllegalArgumentException.class, () -> new Produit("P06", "Test", BigDecimal.TEN, BigDecimal.valueOf(-5)));

        Produit produitCautionZero = new Produit("P07", "Kit", BigDecimal.TEN, BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, produitCautionZero.getCaution());
    }

}