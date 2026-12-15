package lk.ijse.drras.dto;
import lk.ijse.drras.dto.rescue.RescueTeamDTO;


import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import lk.ijse.drras.enums.rescue.TeamType;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RescueTeamDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsTheSamePhoneFormatsAsTheTeamEntity() {
        assertThat(violations("0712345678")).isEmpty();
        assertThat(violations("+0712345678")).isEmpty();
    }

    @Test
    void rejectsPhonesThatAreNotAnOptionalPlusAndTenDigits() {
        assertThat(violations("071234567")).extracting(ConstraintViolation::getMessage)
                .containsExactly("Invalid phone number format");
        assertThat(violations("07123456789")).extracting(ConstraintViolation::getMessage)
                .containsExactly("Invalid phone number format");
        assertThat(violations("\\0712345678")).extracting(ConstraintViolation::getMessage)
                .containsExactly("Invalid phone number format");
        assertThat(violations("")).extracting(ConstraintViolation::getMessage)
                .contains("Phone number is required");
    }

    private Set<ConstraintViolation<RescueTeamDTO>> violations(String phone) {
        RescueTeamDTO dto = new RescueTeamDTO();
        dto.setTeamName("Clinic");
        dto.setOrganization("DRRAS");
        dto.setPhone(phone);
        dto.setTeamType(TeamType.MEDICAL);
        dto.setCapacity(5);
        return validator.validate(dto);
    }
}
