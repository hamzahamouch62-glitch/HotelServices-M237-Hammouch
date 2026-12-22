
package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RechercheIntegrationTest {

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {

        // Création des vrais services
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        NotificationService notificationService = new NotificationService();
        ReservationService reservationService =
                new ReservationService(disponibiliteService, notificationService);
        RechercheService rechercheService = new RechercheService();

        // Création des chambres
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);

        List<Chambre> chambres = List.of(ch101, ch102, ch103);

        // Réservation de CH101
        Demande demandeReservation = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5),
                2
        );

        Reservation reservation = reservationService.reserver(
                ch101, demandeReservation, "C01"
        );

        assertNotNull(reservation);

        // Recherche pour 2 personnes
        Demande demandeDeuxPersonnes = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                2
        );

        List<Chambre> resultatDeuxPersonnes = rechercheService.rechercher(
                chambres,
                demandeDeuxPersonnes,
                reservationService.getReservations(),
                disponibiliteService
        );

        assertEquals(
                List.of("CH102", "CH103"),
                resultatDeuxPersonnes.stream()
                        .map(Chambre::getNumero)
                        .toList()
        );

        // Recherche pour 3 personnes
        Demande demandeTroisPersonnes = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                3
        );

        List<Chambre> resultatTroisPersonnes = rechercheService.rechercher(
                chambres,
                demandeTroisPersonnes,
                reservationService.getReservations(),
                disponibiliteService
        );

        assertEquals(
                List.of("CH102"),
                resultatTroisPersonnes.stream()
                        .map(Chambre::getNumero)
                        .toList()
        );
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {

        // Création des vrais services
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        NotificationService notificationService = new NotificationService();
        ReservationService reservationService =
                new ReservationService(disponibiliteService, notificationService);
        RechercheService rechercheService = new RechercheService();

        // Création des chambres
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);

        List<Chambre> chambres = List.of(ch101, ch102, ch103);

        // Réservation de CH101
        Demande demandeReservation = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5),
                2
        );

        Reservation reservation = reservationService.reserver(
                ch101, demandeReservation, "C01"
        );

        assertNotNull(reservation);

        // Annulation de la réservation
        boolean annulation = reservationService.annuler(
                reservation.getId(), "C01", false
        );

        assertTrue(annulation);

        // Nouvelle recherche après annulation
        Demande demandeRecherche = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                2
        );

        List<Chambre> resultat = rechercheService.rechercher(
                chambres,
                demandeRecherche,
                reservationService.getReservations(),
                disponibiliteService
        );

        assertEquals(
                List.of("CH101", "CH102", "CH103"),
                resultat.stream()
                        .map(Chambre::getNumero)
                        .toList()
        );
    }
}
