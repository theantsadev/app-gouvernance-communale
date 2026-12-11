package com.commune.app.socle.dto;

import java.time.LocalDate;
import java.util.List;

import com.commune.app.socle.entity.Intervention;

/**
 * PlanificationResponse
 */
public record PlanificationResponse(String idIntervention, LocalDate datePrevue, List<AgentResponse> agents) {

    public static PlanificationResponse fromEntity(Intervention intervention) {
        return new PlanificationResponse(intervention.getIdIntervention(), intervention.getDatePrevue(),
                intervention.getAgents().stream().map(AgentResponse::fromEntity).toList());
    }
}
// export type PlanificationResponse = {
// idIntervention: string;
// datePrevue: string
// agents: AgentResponse[];
// };
