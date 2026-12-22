package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import java.time.Duration;
import java.util.ArrayList;
import org.junit.jupiter.api.Assertions;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HotelServicesSystemTest {

    @Test
    void parcoursCompletClientEtReception() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4)
        );

        Demande sejour = new Demande(
                LocalDate.of(2027, 8, 10),
                LocalDate.of(2027, 8, 15),
                2
        );

        // 1. Recherche initiale
        List<Chambre> dispoAvant = recherche.rechercher(
                catalogue,
                sejour,
                reservationService.getReservations(),
                dispo
        );

        // 2. Premier client réserve
        Reservation r1 = reservationService.reserver(
                dispoAvant.get(0), sejour, "C01"
        );

        // 3. Deuxième client tente de réserver la même chambre
        Reservation r2 = reservationService.reserver(
                catalogue.get(0), sejour, "C02"
        );

        // 4. La réception annule la première réservation
        boolean annulee = reservationService.annuler(
                r1.getId(), "RECEPTION", true
        );

        // 5. Nouvelle recherche après annulation
        List<Chambre> dispoApres = recherche.rechercher(
                catalogue,
                sejour,
                reservationService.getReservations(),
                dispo
        );

        // Assertions
        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService =
            new ReservationService(dispo, notif);

        List<Chambre> catalogue = List.of(
            new Chambre("CH101", 2),
            new Chambre("CH102", 4)
        );

        // 1. Demande avec des dates invalides
        Demande demandeInvalide = new Demande(
            LocalDate.of(2027, 9, 15),
            LocalDate.of(2027, 9, 10),
            4
        );

        List<Chambre> resultatInvalide = recherche.rechercher(
            catalogue,
            demandeInvalide,
            reservationService.getReservations(),
            dispo
        );

        // 2. Demande corrigée pour 4 personnes
        Demande demandeCorrecte = new Demande(
            LocalDate.of(2027, 9, 10),
            LocalDate.of(2027, 9, 14),
            4
        );

        List<Chambre> resultatCorrect = recherche.rechercher(
            catalogue,
            demandeCorrecte,
            reservationService.getReservations(),
            dispo
        );

        // 3. Tentative sur une chambre trop petite
        Reservation reservationInvalide = reservationService.reserver(
            catalogue.get(0), demandeCorrecte, "C03"
        );

        // 4. Réservation sur la bonne chambre
        Reservation reservationCorrecte = reservationService.reserver(
            catalogue.get(1), demandeCorrecte, "C03"
        );

        // Assertions
        assertAll(
            () -> assertTrue(resultatInvalide.isEmpty()),
            () -> assertEquals(1, resultatCorrect.size()),
            () -> assertSame(catalogue.get(1), resultatCorrect.get(0)),
            () -> assertNull(reservationInvalide),
            () -> assertNotNull(reservationCorrecte),
            () -> assertEquals(1, notif.getNotifications().size())
        );
    }


    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService =
            new ReservationService(dispo, notif);

        List<Chambre> catalogue = new ArrayList<>();

        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(
                String.format("CH%03d", i), 2
            ));
        }

        Demande demande = new Demande(
            LocalDate.of(2027, 10, 1),
            LocalDate.of(2027, 10, 5),
            2
        );

        for (int i = 0; i < 200; i++) {
            reservationService.reserver(
                catalogue.get(i), demande, "C" + (i + 1)
            );
        }

        // Act
        List<Chambre> resultat = Assertions.assertTimeout(
            Duration.ofMillis(100),
            () -> recherche.rechercher(
                    catalogue,
                    demande,
                    reservationService.getReservations(),
                    dispo
            )
        );

        // Assert
        assertEquals(300, resultat.size());
    }
}