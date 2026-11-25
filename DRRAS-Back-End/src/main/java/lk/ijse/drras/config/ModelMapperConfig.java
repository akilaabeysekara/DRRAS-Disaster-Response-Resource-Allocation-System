package lk.ijse.drras.config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        // Entity ids are UUID. DTO ids and foreign ids stay String. Copying a request
        // string such as "GEO001" onto a UUID field throws and would become HTTP 500.
        // Skipping UUID destinations leaves those fields null so the service can assign them.
        // UUID values still map out to DTO strings.
        mapper.getConfiguration().setPropertyCondition(
                context -> !UUID.class.equals(context.getDestinationType()));
        return mapper;
    }

}
