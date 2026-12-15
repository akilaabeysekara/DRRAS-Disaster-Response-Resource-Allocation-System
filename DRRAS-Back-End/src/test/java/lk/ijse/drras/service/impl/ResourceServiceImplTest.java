package lk.ijse.drras.service.impl;
import lk.ijse.drras.service.resource.ResourceServiceImpl;


import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.exception.ConflictException;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.ResourceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResourceServiceImplTest {

    @Mock private ResourceRepository resourceRepository;
    @Mock private InventoryRepository inventoryRepository;

    private ResourceServiceImpl service;

    private final UUID resourceId = UUID.fromString("44444444-4444-4444-4444-444444444444");

    @BeforeEach
    void setUp() {
        service = new ResourceServiceImpl(resourceRepository, inventoryRepository);
    }

    @Test
    void missingResourceIsNotFound() {
        when(resourceRepository.findById(resourceId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getResourceById(resourceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Resource not found")
                .extracting(thrown -> ((ResourceNotFoundException) thrown).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThatThrownBy(() -> service.deleteResource(resourceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Resource not found");
        verify(resourceRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void deleteIsRejectedWhileInventoryReferencesTheResource() {
        Resource resource = new Resource();
        resource.setId(resourceId);
        when(resourceRepository.findById(resourceId)).thenReturn(Optional.of(resource));
        when(inventoryRepository.existsByResource_Id(resourceId)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteResource(resourceId))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Resource cannot be deleted while inventory records reference it")
                .extracting(thrown -> ((ConflictException) thrown).getStatus())
                .isEqualTo(HttpStatus.CONFLICT);

        verify(resourceRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void deleteRemovesAResourceThatHasNoInventory() {
        Resource resource = new Resource();
        resource.setId(resourceId);
        when(resourceRepository.findById(resourceId)).thenReturn(Optional.of(resource));
        when(inventoryRepository.existsByResource_Id(resourceId)).thenReturn(false);

        service.deleteResource(resourceId);

        verify(resourceRepository).delete(resource);
    }
}
