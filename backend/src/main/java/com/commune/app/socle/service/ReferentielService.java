package com.commune.app.socle.service;

import com.commune.app.commun.AuthException;
import com.commune.app.socle.entity.Canal;
import com.commune.app.socle.dto.OptionResponse;
import com.commune.app.socle.entity.Fkt;
import com.commune.app.socle.entity.ServiceCommunal;
import com.commune.app.socle.repository.CanalRepository;
import com.commune.app.socle.repository.FktRepository;
import com.commune.app.socle.repository.ServiceCommunalRepository;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferentielService {

    private final ServiceCommunalRepository serviceCommunalRepository;
    private final FktRepository fktRepository;
    private final CanalRepository canalRepository;

    public ReferentielService(
            ServiceCommunalRepository serviceCommunalRepository,
            FktRepository fktRepository,
            CanalRepository canalRepository) {
        this.serviceCommunalRepository = serviceCommunalRepository;
        this.fktRepository = fktRepository;
        this.canalRepository = canalRepository;
    }

    // Métier : services actifs pour les listes déroulantes.
    @Transactional(readOnly = true)
    public List<OptionResponse> listerServices() {
        return serviceCommunalRepository.findByActifTrueOrderByNomAsc()
                .stream()
                .map(service -> new OptionResponse(service.getIdService(), service.getNom()))
                .toList();
    }

    // Métier : FKT actifs pour les listes déroulantes.
    @Transactional(readOnly = true)
    public List<OptionResponse> listerFkt() {
        return fktRepository.findByActifTrueOrderByNomAsc()
                .stream()
                .map(fkt -> new OptionResponse(fkt.getIdFkt(), fkt.getNom()))
                .toList();
    }

    // Métier : canaux actifs pour les listes déroulantes.
    @Transactional(readOnly = true)
    public List<OptionResponse> listerCanaux() {
        return canalRepository.findByActifTrueOrderByLibelleAsc()
                .stream()
                .map(canal -> new OptionResponse(canal.getIdCanal(), canal.getLibelle()))
                .toList();
    }

    // Métier : recherche un service actif (obligatoire).
    public ServiceCommunal findServiceActif(String idService) {
        return serviceCommunalRepository.findById(idService)
                .filter(ServiceCommunal::isActif)
                .orElseThrow(() -> AuthException.formulaire(
                        "Service introuvable ou désactivé.",
                        "idService"));
    }

    // Métier : recherche un FKT actif (facultatif, null si aucun FKT n'est
    // demandé).
    public Fkt findFktActifOuNull(String idFkt) {
        if (idFkt == null) {
            return null;
        }
        return fktRepository.findById(idFkt)
                .filter(Fkt::isActif)
                .orElseThrow(() -> AuthException.formulaire(
                        "FKT introuvable ou désactivé.",
                        "idFkt"));
    }

    public Canal findCanalActif(String idCanal) {
        return canalRepository.findById(idCanal)
                .filter(Canal::isActif)
                .orElseThrow(AuthException::canalIntrouvable);
    }
}