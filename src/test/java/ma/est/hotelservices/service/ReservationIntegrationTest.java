
package ma.est.hotelservices.service;


import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationIntegrationTest {

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {

        // Arrange: create real services
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15),
                2
        );

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14),
                2
        );

        // Act: two clients try to reserve the same room
        Reservation r1 = reservationService.reserver(
                ch101, demandeC01, "C01");

        Reservation r2 = reservationService.reserver(
                ch101, demandeC02, "C02");

        // Assert: first reservation succeeds, second is refused
        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }



@Test
void annulationLibereLaChambre_pourUnAutreClient() {

    // Arrange
    DisponibiliteService dispo = new DisponibiliteService();
    NotificationService notif = new NotificationService();
    ReservationService reservationService =
            new ReservationService(dispo, notif);

    Chambre ch101 = new Chambre("CH101", 2);

    Demande demandeC01 = new Demande(
            LocalDate.of(2027, 7, 10),
            LocalDate.of(2027, 7, 15),
            2
    );

    Demande demandeC02 = new Demande(
            LocalDate.of(2027, 7, 12),
            LocalDate.of(2027, 7, 14),
            2
    );

    // Act
    Reservation r1 = reservationService.reserver(
            ch101, demandeC01, "C01");

    Reservation r2 = reservationService.reserver(
            ch101, demandeC02, "C02");

    boolean annulation = reservationService.annuler(
            r1.getId(), "RECEPTION", true);

    Reservation r3 = reservationService.reserver(
            ch101, demandeC02, "C02");

    // Assert
    assertNotNull(r1);
    assertNull(r2);
    assertTrue(annulation);
    assertNotNull(r3);
    assertTrue(reservationService.getReservations().contains(r3));
    assertEquals(3, notif.getNotifications().size());
}


    @Test
void consultationClient_filtreUniquementSesReservations() {

    // Arrange
    DisponibiliteService dispo = new DisponibiliteService();
    NotificationService notif = new NotificationService();
    ReservationService reservationService =
            new ReservationService(dispo, notif);

    Chambre ch101 = new Chambre("CH101", 2);
    Chambre ch102 = new Chambre("CH102", 2);

    Demande demande1 = new Demande(
            LocalDate.of(2027, 8, 1),
            LocalDate.of(2027, 8, 5),
            2
    );

    Demande demande2 = new Demande(
            LocalDate.of(2027, 8, 10),
            LocalDate.of(2027, 8, 15),
            2
    );

    Demande demande3 = new Demande(
            LocalDate.of(2027, 8, 1),
            LocalDate.of(2027, 8, 5),
            2
    );

    // Act
    Reservation r1 = reservationService.reserver(ch101, demande1, "C01");
    Reservation r2 = reservationService.reserver(ch102, demande2, "C01");
    Reservation r3 = reservationService.reserver(ch102, demande3, "C02");
    Reservation consultationC01 = reservationService.consulter(r1.getId(), "C01", false);

    Reservation consultationC02 = reservationService.consulter(r3.getId(), "C02", false);

    Reservation consultationInterdite = reservationService.consulter(r2.getId(), "C02", false);

    // Assert
    assertNotNull(consultationC01);
    assertNotNull(consultationC02);
    assertNull(consultationInterdite);
    assertEquals(3, reservationService.getReservations().size());
}
}
