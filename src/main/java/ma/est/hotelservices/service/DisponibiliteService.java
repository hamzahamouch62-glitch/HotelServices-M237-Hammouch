
package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/** Vérifie si une chambre peut accepter une demande. */
public class DisponibiliteService {

    /**
     * Vérifie si une chambre est disponible pour une demande.
     *
     * @param chambre la chambre demandée
     * @param demande la demande de réservation
     * @param reservations la liste des réservations existantes
     * @return true si la chambre est disponible
     */
    public boolean disponible(Chambre chambre, Demande demande,
            List<Reservation> reservations) {

        if (chambre == null || demande == null) {
            return false;
        }

        if (!demandeValide(chambre, demande)) {
            return false;
        }

        if (aUnConflit(chambre, demande, reservations)) {
            return false;
        }

        return true;
    }

    /**
     * Vérifie si les informations de la demande sont valides.
     *
     * @param chambre la chambre concernée
     * @param demande la demande à vérifier
     * @return true si la demande est valide
     */
    private boolean demandeValide(Chambre chambre, Demande demande) {
        return demande.datesValides()
                && capaciteValide(chambre, demande);
    }

    /**
     * Vérifie si le nombre de personnes respecte la capacité.
     *
     * @param chambre la chambre concernée
     * @param demande la demande à vérifier
     * @return true si le nombre de personnes est valide
     */
    private boolean capaciteValide(Chambre chambre, Demande demande) {
        int nombrePersonnes = demande.getNombrePersonnes();

        return nombrePersonnes > 0
                && nombrePersonnes <= chambre.getCapacite();
    }

    /**
     * Vérifie si une réservation existante entre en conflit.
     *
     * @param chambre la chambre concernée
     * @param demande la demande à vérifier
     * @param reservations les réservations existantes
     * @return true si un conflit existe
     */
    private boolean aUnConflit(Chambre chambre, Demande demande,
            List<Reservation> reservations) {

        if (reservations == null) {
            return false;
        }

        for (Reservation reservation : reservations) {
            if (reservation.estEnConflit(chambre, demande)) {
                return true;
            }
        }

        return false;
    }
}
