package com.commune.app.signalement.service;

import com.commune.app.commun.AuthException;
import com.commune.app.commun.Statuts;
import com.commune.app.commun.TypeObjet;
import com.commune.app.signalement.dto.DelaiHebdomadaireResponse;
import com.commune.app.signalement.dto.StatistiqueCategorieResponse;
import com.commune.app.signalement.dto.StatistiquesSignalementResponse;
import com.commune.app.signalement.entity.Signalement;
import com.commune.app.signalement.repository.SignalementRepository;
import com.commune.app.socle.entity.Fkt;
import com.commune.app.socle.entity.Intervention;
import com.commune.app.socle.entity.TypeSignalement;
import com.commune.app.socle.repository.FktRepository;
import com.commune.app.socle.repository.InterventionRepository;
import com.commune.app.socle.repository.TypeSignalementRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatistiquesSignalementService {

    private static final String SIGNALEMENT_CLOTURE = Statuts.Signalement.CLOTURE.idStatut();
    private static final String SIGNALEMENT_EN_ATTENTE = Statuts.Signalement.EN_ATTENTE.idStatut();
    private static final String SIGNALEMENT_ANNULE = Statuts.Signalement.ANNULE.idStatut();

    private final SignalementRepository signalementRepository;
    private final SignalementService signalementService;
    private final InterventionRepository interventionRepository;
    private final FktRepository fktRepository;
    private final TypeSignalementRepository typeSignalementRepository;

    public StatistiquesSignalementService(
            SignalementRepository signalementRepository,
            SignalementService signalementService,
            InterventionRepository interventionRepository,
            FktRepository fktRepository,
            TypeSignalementRepository typeSignalementRepository) {
        this.signalementRepository = signalementRepository;
        this.signalementService = signalementService;
        this.interventionRepository = interventionRepository;
        this.fktRepository = fktRepository;
        this.typeSignalementRepository = typeSignalementRepository;
    }

    @Transactional(readOnly = true)
    public StatistiquesSignalementResponse calculer(
            LocalDate dateReceptionDebut,
            LocalDate dateReceptionFin,
            String idFkt,
            String idTypeSignalement,
            String idStatut,
            String idServiceUtilisateur) {
        validerPeriode(dateReceptionDebut, dateReceptionFin);

        Specification<Signalement> specification = signalementService.construireSpecification(
                null,
                idStatut,
                idFkt,
                idTypeSignalement,
                null,
                null,
                dateReceptionDebut,
                dateReceptionFin,
                idServiceUtilisateur);
        List<Signalement> signalements = signalementRepository.findAll(specification);
        List<Signalement> clotures = signalements.stream()
                .filter(signalement -> SIGNALEMENT_CLOTURE.equals(signalement.getIdStatut()))
                .toList();

        long totalJoursOuvres = clotures.stream()
                .mapToLong(signalement -> compterJoursOuvres(
                        signalement.getDateReception(),
                        signalement.getDateModification().toLocalDate()))
                .sum();

        Set<String> idsSignalements = signalements.stream()
                .map(Signalement::getIdSignalement)
                .collect(Collectors.toSet());
        List<Intervention> interventions = idsSignalements.isEmpty()
                ? List.of()
                : interventionRepository.findByTypeObjetAndIdObjetIn(
                        TypeObjet.SIGNALEMENT.name(),
                        idsSignalements);

        Map<String, String> libellesFkt = chargerLibellesFkt(signalements);
        Map<String, String> libellesTypes = chargerLibellesTypes(signalements);

        return new StatistiquesSignalementResponse(
                dateReceptionDebut,
                dateReceptionFin,
                signalements.size(),
                clotures.size(),
                signalements.stream()
                        .filter(signalement -> !estStatutFinal(signalement.getIdStatut()))
                        .filter(signalement -> !SIGNALEMENT_EN_ATTENTE.equals(signalement.getIdStatut()))
                        .count(),
                signalements.stream()
                        .filter(signalement -> SIGNALEMENT_EN_ATTENTE.equals(signalement.getIdStatut()))
                        .count(),
                signalements.stream()
                        .filter(signalement -> SIGNALEMENT_ANNULE.equals(signalement.getIdStatut()))
                        .count(),
                calculerMoyenne(totalJoursOuvres, clotures.size()),
                repartir(signalements.stream().collect(Collectors.groupingBy(
                        Signalement::getIdFkt,
                        Collectors.counting())), libellesFkt),
                repartir(signalements.stream().collect(Collectors.groupingBy(
                        signalement -> valeurType(signalement.getIdTypeSignalement()),
                        Collectors.counting())), libellesTypes),
                calculerDelaisHebdomadaires(clotures, dateReceptionDebut),
                repartirInterventions(interventions));
    }

    private void validerPeriode(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut != null && dateFin != null && dateFin.isBefore(dateDebut)) {
            throw AuthException.formulaire(
                    "La date de fin doit être postérieure ou égale à la date de début.",
                    "dateReceptionFin");
        }
    }

    private boolean estStatutFinal(String idStatut) {
        return SIGNALEMENT_CLOTURE.equals(idStatut) || SIGNALEMENT_ANNULE.equals(idStatut);
    }

    private Map<String, String> chargerLibellesFkt(List<Signalement> signalements) {
        Set<String> ids = signalements.stream()
                .map(Signalement::getIdFkt)
                .collect(Collectors.toSet());
        Map<String, String> libelles = new HashMap<>();
        for (Fkt fkt : fktRepository.findAllById(ids)) {
            libelles.put(fkt.getIdFkt(), fkt.getNom());
        }
        return libelles;
    }

    private Map<String, String> chargerLibellesTypes(List<Signalement> signalements) {
        Set<String> ids = signalements.stream()
                .map(Signalement::getIdTypeSignalement)
                .filter(id -> id != null && !id.isBlank())
                .collect(Collectors.toSet());
        Map<String, String> libelles = new HashMap<>();
        for (TypeSignalement type : typeSignalementRepository.findAllById(ids)) {
            libelles.put(type.getIdTypeSignalement(), type.getLibelle());
        }
        libelles.put("SANS_TYPE", "Non qualifié");
        return libelles;
    }

    private String valeurType(String idType) {
        return idType == null || idType.isBlank() ? "SANS_TYPE" : idType;
    }

    private List<StatistiqueCategorieResponse> repartir(
            Map<String, Long> nombres,
            Map<String, String> libelles) {
        return nombres.entrySet().stream()
                .map(entree -> new StatistiqueCategorieResponse(
                        entree.getKey(),
                        libelles.getOrDefault(entree.getKey(), entree.getKey()),
                        entree.getValue()))
                .sorted(Comparator.comparingLong(StatistiqueCategorieResponse::nombre)
                        .reversed()
                        .thenComparing(StatistiqueCategorieResponse::libelle))
                .toList();
    }

    private List<StatistiqueCategorieResponse> repartirInterventions(List<Intervention> interventions) {
        Map<String, Long> nombres = new HashMap<>();
        nombres.put("EN_ATTENTE", 0L);
        nombres.put("EN_COURS", 0L);
        nombres.put("REALISEE", 0L);
        nombres.put("ANNULEE", 0L);
        nombres.put("AUTRE", 0L);

        for (Intervention intervention : interventions) {
            String statut = intervention.getIdStatut();
            String categorie;
            if (Statuts.Intervention.PLANIFIEE.idStatut().equals(statut)) {
                categorie = "EN_ATTENTE";
            } else if (Statuts.Intervention.EN_COURS.idStatut().equals(statut)) {
                categorie = "EN_COURS";
            } else if (Statuts.Intervention.REALISEE.idStatut().equals(statut)
                    || Statuts.Intervention.CLOTUREE.idStatut().equals(statut)) {
                categorie = "REALISEE";
            } else if (Statuts.Intervention.ANNULEE.idStatut().equals(statut)) {
                categorie = "ANNULEE";
            } else {
                categorie = "AUTRE";
            }
            nombres.compute(categorie, (cle, nombre) -> nombre + 1);
        }

        return List.of(
                new StatistiqueCategorieResponse("EN_ATTENTE", "En attente (planifiées)", nombres.get("EN_ATTENTE")),
                new StatistiqueCategorieResponse("EN_COURS", "En cours", nombres.get("EN_COURS")),
                new StatistiqueCategorieResponse("REALISEE", "Réalisées", nombres.get("REALISEE")),
                new StatistiqueCategorieResponse("ANNULEE", "Annulées", nombres.get("ANNULEE")),
                new StatistiqueCategorieResponse("AUTRE", "Autres", nombres.get("AUTRE")));
    }

    private List<DelaiHebdomadaireResponse> calculerDelaisHebdomadaires(
            List<Signalement> clotures,
            LocalDate dateReceptionDebut) {
        Map<LocalDate, AccumulateurDelai> delaisParSemaine = new TreeMap<>();
        for (Signalement signalement : clotures) {
            LocalDate semaine = signalement.getDateReception()
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            long delai = compterJoursOuvres(
                    signalement.getDateReception(),
                    signalement.getDateModification().toLocalDate());
            delaisParSemaine.computeIfAbsent(semaine, cle -> new AccumulateurDelai()).ajouter(delai);
        }
        if (delaisParSemaine.isEmpty()) {
            return List.of();
        }

        LocalDate premiereSemaine = dateReceptionDebut == null
                ? delaisParSemaine.keySet().iterator().next()
                : dateReceptionDebut.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<DelaiHebdomadaireResponse> resultat = new ArrayList<>();
        for (Map.Entry<LocalDate, AccumulateurDelai> entree : delaisParSemaine.entrySet()) {
            long numeroSemaine = ChronoUnit.WEEKS.between(premiereSemaine, entree.getKey()) + 1;
            resultat.add(new DelaiHebdomadaireResponse(
                    "S" + numeroSemaine,
                    entree.getValue().moyenne()));
        }
        return resultat;
    }

    private long compterJoursOuvres(LocalDate debut, LocalDate fin) {
        if (fin.isBefore(debut)) {
            throw AuthException.statutIncompatible(
                    "La date de résolution ne peut pas précéder la date de réception.");
        }
        long nombreJours = ChronoUnit.DAYS.between(debut, fin);
        long semainesCompletes = nombreJours / 7;
        long joursOuvres = semainesCompletes * 5;
        LocalDate reste = debut.plusWeeks(semainesCompletes).plusDays(1);
        for (long jour = 0; jour < nombreJours % 7; jour++) {
            if (!estJourOuvre(reste.plusDays(jour))) {
                continue;
            }
            joursOuvres++;
        }
        return joursOuvres;
    }

    private boolean estJourOuvre(LocalDate date) {
        return date.getDayOfWeek() != DayOfWeek.SATURDAY
                && date.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    private BigDecimal calculerMoyenne(long total, long nombre) {
        return nombre == 0
                ? null
                : BigDecimal.valueOf(total).divide(BigDecimal.valueOf(nombre), 1, RoundingMode.HALF_UP);
    }

    private static class AccumulateurDelai {
        private long total;
        private long nombre;

        void ajouter(long delai) {
            total += delai;
            nombre++;
        }

        BigDecimal moyenne() {
            return BigDecimal.valueOf(total).divide(BigDecimal.valueOf(nombre), 1, RoundingMode.HALF_UP);
        }
    }
}
