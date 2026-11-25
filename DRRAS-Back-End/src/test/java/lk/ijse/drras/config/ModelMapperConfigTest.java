package lk.ijse.drras.config;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ModelMapperConfigTest {

    private final org.modelmapper.ModelMapper mapper = new ModelMapperConfig().modelMapper();

    @Test
    void requestStringsAreNotCopiedOntoUuidFields() {
        Incoming incoming = new Incoming();
        incoming.setId("USR001");
        incoming.setLocationId("GEO001");
        incoming.setDescription("flood");

        Stored stored = mapper.map(incoming, Stored.class);

        assertThat(stored.getId()).isNull();
        assertThat(stored.getLocation()).isNull();
        assertThat(stored.getDescription()).isEqualTo("flood");
    }

    @Test
    void entityUuidMapsToDtoString() {
        UUID id = UUID.fromString("123e4567-e89b-42d3-a456-426614174000");
        Stored stored = new Stored();
        stored.setId(id);
        stored.setDescription("flood");

        Incoming incoming = mapper.map(stored, Incoming.class);

        assertThat(incoming.getId()).isEqualTo("123e4567-e89b-42d3-a456-426614174000");
        assertThat(incoming.getDescription()).isEqualTo("flood");
    }

    public static class Location {
        private UUID id;

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }
    }

    public static class Stored {
        private UUID id;
        private String description;
        private Location location;

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Location getLocation() {
            return location;
        }

        public void setLocation(Location location) {
            this.location = location;
        }
    }

    public static class Incoming {
        private String id;
        private String description;
        private String locationId;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getLocationId() {
            return locationId;
        }

        public void setLocationId(String locationId) {
            this.locationId = locationId;
        }
    }
}
