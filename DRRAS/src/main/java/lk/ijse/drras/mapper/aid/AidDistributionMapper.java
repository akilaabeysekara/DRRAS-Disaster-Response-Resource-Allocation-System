package lk.ijse.drras.mapper.aid;

import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionInternalDTO;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionCreateDTO;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionUpdateDTO;
import lk.ijse.drras.dto.aid.aiddistribution.AidDistributionResponseDTO;
import lk.ijse.drras.entity.aid.AidDistribution;
import lk.ijse.drras.entity.aid.AidPackage;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.person.Recipient;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.aid.ReliefCenter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AidDistributionMapper {

    // RequestDTO >>>> Entity

    public AidDistribution toEntity(AidDistributionCreateDTO dto) {

        AidDistribution distribution = new AidDistribution();

        distribution.setPackageCount(dto.getPackageCount());

        if (dto.getLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getLocationId());
            distribution.setLocation(location);
        }

        if (dto.getRecipientId() != null) {
            Recipient recipient = new Recipient();
            recipient.setId(dto.getRecipientId());
            distribution.setRecipient(recipient);
        }

        if (dto.getAidPackageId() != null) {
            AidPackage aidPackage = new AidPackage();
            aidPackage.setId(dto.getAidPackageId());
            distribution.setAidPackage(aidPackage);
        }

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            distribution.setRescueTeam(team);
        }

        if (dto.getReliefCenterId() != null) {
            ReliefCenter center = new ReliefCenter();
            center.setId(dto.getReliefCenterId());
            distribution.setReliefCenter(center);
        }

        return distribution;
    }


    // Entity >>>> ResponseDTO

    public AidDistributionResponseDTO toResponse(AidDistribution distribution) {

        AidDistributionResponseDTO dto = new AidDistributionResponseDTO();

        dto.setId(distribution.getId());
        dto.setPackageCount(distribution.getPackageCount());

        if (distribution.getLocation() != null) {
            dto.setLocationId(distribution.getLocation().getId());
        }

        if (distribution.getRecipient() != null) {
            dto.setRecipientId(distribution.getRecipient().getId());
        }

        if (distribution.getAidPackage() != null) {
            dto.setAidPackageId(distribution.getAidPackage().getId());
        }

        if (distribution.getRescueTeam() != null) {
            dto.setRescueTeamId(distribution.getRescueTeam().getId());
        }

        if (distribution.getReliefCenter() != null) {
            dto.setReliefCenterId(distribution.getReliefCenter().getId());
        }

        dto.setCreatedAt(distribution.getCreatedAt());
        dto.setUpdatedAt(distribution.getUpdatedAt());

        return dto;
    }


    // Entity >>>> Internal DTO

    public AidDistributionInternalDTO toDTO(AidDistribution distribution) {

        AidDistributionInternalDTO dto = new AidDistributionInternalDTO();

        dto.setId(distribution.getId());
        dto.setPackageCount(distribution.getPackageCount());

        if (distribution.getLocation() != null) {
            dto.setLocationId(distribution.getLocation().getId());
        }

        if (distribution.getRecipient() != null) {
            dto.setRecipientId(distribution.getRecipient().getId());
        }

        if (distribution.getAidPackage() != null) {
            dto.setAidPackageId(distribution.getAidPackage().getId());
        }

        if (distribution.getRescueTeam() != null) {
            dto.setRescueTeamId(distribution.getRescueTeam().getId());
        }

        if (distribution.getReliefCenter() != null) {
            dto.setReliefCenterId(distribution.getReliefCenter().getId());
        }

        return dto;
    }


    // UpdateDTO >>>> Entity

    public void updateEntity(AidDistribution distribution, AidDistributionUpdateDTO dto) {

        if (dto.getPackageCount() != null) {
            distribution.setPackageCount(dto.getPackageCount());
        }

        if (dto.getLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getLocationId());
            distribution.setLocation(location);
        }

        if (dto.getRecipientId() != null) {
            Recipient recipient = new Recipient();
            recipient.setId(dto.getRecipientId());
            distribution.setRecipient(recipient);
        }

        if (dto.getAidPackageId() != null) {
            AidPackage aidPackage = new AidPackage();
            aidPackage.setId(dto.getAidPackageId());
            distribution.setAidPackage(aidPackage);
        }

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            distribution.setRescueTeam(team);
        }

        if (dto.getReliefCenterId() != null) {
            ReliefCenter center = new ReliefCenter();
            center.setId(dto.getReliefCenterId());
            distribution.setReliefCenter(center);
        }
    }


    public List<AidDistributionResponseDTO> toResponseList(List<AidDistribution> distributions) {
        return distributions.stream()
                .map(this::toResponse)
                .toList();
    }
}