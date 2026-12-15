package lk.ijse.drras.service.rescue.impl;

import lk.ijse.drras.enums.victim.AssistanceType;
import lk.ijse.drras.enums.rescue.TeamType;
import lk.ijse.drras.exception.CustomException;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

final class TeamAssignmentPolicy {

    private static final Map<AssistanceType, Set<TeamType>> SUITABLE_TEAMS = Map.of(
            AssistanceType.MEDICAL, EnumSet.of(TeamType.MEDICAL),
            AssistanceType.RESCUE, EnumSet.of(TeamType.FIRE_RESCUE, TeamType.POLICE, TeamType.MILITARY, TeamType.VOLUNTEER),
            AssistanceType.EVACUATION, EnumSet.of(TeamType.FIRE_RESCUE, TeamType.POLICE, TeamType.MILITARY, TeamType.VOLUNTEER),
            AssistanceType.SHELTER, EnumSet.of(TeamType.NGO, TeamType.VOLUNTEER),
            AssistanceType.BASIC_NEEDS, EnumSet.of(TeamType.NGO, TeamType.VOLUNTEER),
            AssistanceType.TRANSPORT, EnumSet.of(TeamType.NGO, TeamType.VOLUNTEER, TeamType.POLICE, TeamType.MILITARY),
            AssistanceType.OTHER, EnumSet.allOf(TeamType.class)
    );

    private TeamAssignmentPolicy() {
    }

    static Set<TeamType> suitableTypes(AssistanceType assistanceType) {
        if (assistanceType == null || !SUITABLE_TEAMS.containsKey(assistanceType)) {
            throw new CustomException("Victim request assistance type is required");
        }
        return SUITABLE_TEAMS.get(assistanceType);
    }

    static void requireSuitable(TeamType teamType, AssistanceType assistanceType) {
        if (!suitableTypes(assistanceType).contains(teamType)) {
            throw new CustomException("Rescue team is not suitable for this assistance type");
        }
    }
}
