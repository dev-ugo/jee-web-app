package com.s4m.jee.studentmanagement.persistence;

import com.s4m.jee.studentmanagement.domain.Chambre;

/**
 * Interface d'accès aux données pour l'entité {@link Chambre}.
 */
public interface ChambreRepository extends GenericDao<Chambre, Integer> {

    /**
     * Met à jour une chambre, y compris un éventuel changement de numéro propagé en cascade
     * vers {@code eleve.no}.
     *
     * @param originalNo le numéro actuel de la chambre
     * @param updated les nouvelles propriétés de la chambre
     * @return {@code true} si la mise à jour a réussi
     */
    boolean update(int originalNo, Chambre updated);

    /**
     * Met à jour l'occupant de référence ({@code chambre.num}) afin de rester synchronisé
     * avec les élèves logés dans la chambre.
     *
     * @param roomNo le numéro de chambre
     * @param primaryStudentNumber le numéro d'un occupant courant ou {@code null}
     */
    void syncPrimaryOccupant(int roomNo, String primaryStudentNumber);
}
