package com.commune.app.socle.service;

import com.commune.app.commun.AuthException;
import com.commune.app.socle.entity.Canal;
import com.commune.app.socle.dto.OptionResponse;
import com.commune.app.socle.entity.Fkt;
import com.commune.app.socle.entity.Risque;
import com.commune.app.socle.entity.ServiceCommunal;
import com.commune.app.socle.entity.Statut;
import com.commune.app.socle.entity.TypeSignalement;
import com.commune.app.socle.entity.Urgence;
import com.commune.app.socle.repository.CanalRepository;
import com.commune.app.socle.repository.FktRepository;
import com.commune.app.socle.repository.RisqueRepository;
import com.commune.app.socle.repository.ServiceCommunalRepository;
import com.commune.app.socle.repository.StatutRepository;
import com.commune.app.socle.repository.TypeSignalementRepository;
import com.commune.app.socle.repository.UrgenceRepository;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferentielService {

    private final ServiceCommunalRepository serviceCommunalRepository;
    private final FktRepository fktRepository;
    private final CanalRepository canalRepository;
    private final TypeSignalementRepository typeSignalementRepository;
    private final UrgenceRepository urgenceRepository;
    private final RisqueRepository risqueRepository;
    private final StatutRepository statutRepository;

    public ReferentielService(
            ServiceCommunalRepository serviceCommunalRepository,
            FktRepository fktRepository,
            CanalRepository canalRepository,
            TypeSignalementRepository typeSignalementRepository,
            UrgenceRepository urgenceRepository,
            RisqueRepository risqueRepository,
            StatutRepository statutRepository) {
        this.serviceCommunalRepository = serviceCommunalRepository;
        this.fktRepository = fktRepository;
        this.canalRepository = canalRepository;
        this.typeSignalementRepository = typeSignalementRepository;
        this.urgenceRepository = urgenceRepository;
        this.risqueRepository = risqueRepository;
        this.statutRepository = statutRepository;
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

    // Métier : types de signalement actifs d'un service, pour la liste déroulante.
    @Transactional(readOnly = true)
    public List<OptionResponse> listerTypesSignalement(String idService) {
        List<TypeSignalement> types = idService == null || idService.isBlank()
                ? typeSignalementRepository.findByActifTrueOrderByLibelleAsc()
                : typeSignalementRepository.findByActifTrueAndService_IdServiceOrderByLibelleAsc(idService);
        return types
                .stream()
                .map(type -> new OptionResponse(type.getIdTypeSignalement(), type.getLibelle()))
                .toList();
    }

    // Métier : urgences actives, de la moins urgente à la plus urgente.
    @Transactional(readOnly = true)
    public List<OptionResponse> listerUrgences() {
        return urgenceRepository.findByActifTrueOrderByNiveauAsc()
                .stream()
                .map(urgence -> new OptionResponse(urgence.getIdUrgence(), urgence.getLibelle()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OptionResponse> listerRisques() {
        return risqueRepository.findByActifTrueOrderByLibelleAsc()
                .stream()
                .map(risque -> new OptionResponse(risque.getIdRisque(), risque.getLibelle()))
                .toList();
    }

    // Métier : statuts actifs d'un type d'objet pour les listes déroulantes.
    @Transactional(readOnly = true)
    public List<OptionResponse> listerStatuts(String typeObjet) {
        return statutRepository.findByTypeObjetAndActifTrueOrderByCodeAsc(typeObjet)
                .stream()
                .map(statut -> new OptionResponse(statut.getIdStatut(), statut.getLibelle()))
                .toList();
    }

    public TypeSignalement findTypeSignalementActif(String idTypeSignalement) {
        return typeSignalementRepository.findById(idTypeSignalement)
                .filter(TypeSignalement::isActif)
                .orElseThrow(() -> AuthException.formulaire(
                        "Type de signalement introuvable ou désactivé.",
                        "idTypeSignalement"));
    }

    public Urgence findUrgenceActive(String idUrgence) {
        return urgenceRepository.findById(idUrgence)
                .filter(Urgence::isActif)
                .orElseThrow(() -> AuthException.formulaire(
                        "Urgence introuvable ou désactivée.",
                        "idUrgence"));
    }

    // Métier : tous les risques demandés doivent exister et être actifs.
    public Set<Risque> findRisquesActifs(Set<String> idRisques) {
        Set<Risque> risques = risqueRepository.findAllById(idRisques).stream()
                .filter(Risque::isActif)
                .collect(Collectors.toSet());
        if (risques.size() != idRisques.size()) {
            throw AuthException.formulaire("Un risque est introuvable ou désactivé.", "idRisques");
        }
        return risques;
    }

    // Métier : recherche un statut. Son absence est une erreur de configuration
    // (données initiales non chargées).
    public Statut findStatut(String idStatut) {
        return statutRepository.findById(idStatut)
                .orElseThrow(() -> new IllegalStateException(
                        "Statut absent de la base : " + idStatut + " (données initiales non chargées ?)"));
    }

    public String libelleFkt(String idFkt) {
        if (idFkt == null) {
            return null;
        }
        return fktRepository.findById(idFkt)
                .map(Fkt::getNom)
                .orElse(idFkt);
    }

    public String libelleService(String idService) {
        if (idService == null) {
            return null;
        }
        return serviceCommunalRepository.findById(idService)
                .map(ServiceCommunal::getNom)
                .orElse(idService);
    }

    public String libelleCanal(String idCanal) {
        if (idCanal == null) {
            return null;
        }
        return canalRepository.findById(idCanal)
                .map(Canal::getLibelle)
                .orElse(idCanal);
    }

    public String libelleTypeSignalement(String idTypeSignalement) {
        if (idTypeSignalement == null) {
            return null;
        }
        return typeSignalementRepository.findById(idTypeSignalement)
                .map(TypeSignalement::getLibelle)
                .orElse(idTypeSignalement);
    }

    public String libelleUrgence(String idUrgence) {
        if (idUrgence == null) {
            return null;
        }
        return urgenceRepository.findById(idUrgence)
                .map(Urgence::getLibelle)
                .orElse(idUrgence);
    }

    public List<String> libellesRisques(Set<String> idRisques) {
        Map<String, String> libelles = risqueRepository.findAllById(idRisques).stream()
                .collect(Collectors.toMap(Risque::getIdRisque, Risque::getLibelle));
        return idRisques.stream()
                .map(idRisque -> libelles.getOrDefault(idRisque, idRisque))
                .sorted()
                .toList();
    }
}