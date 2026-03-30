package lk.ijse.drras.service.aid.impl;

import lk.ijse.drras.dto.aid.aidpackageitem.*;
import lk.ijse.drras.entity.aid.AidPackageItem;
import lk.ijse.drras.mapper.aid.AidPackageItemMapper;
import lk.ijse.drras.repository.aid.AidPackageItemRepository;
import lk.ijse.drras.service.aid.AidPackageItemService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AidPackageItemServiceImpl implements AidPackageItemService {

    private final AidPackageItemRepository repository;
    private final AidPackageItemMapper mapper;
    private final IdGenerator idGenerator;

    //Create new aid package item
    @Override
    public AidPackageItemResponseDTO create(AidPackageItemCreateDTO dto) {

        AidPackageItem entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("aid_package_item", "API"));

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Update existing item
    @Override
    public AidPackageItemResponseDTO update(String id, AidPackageItemUpdateDTO dto) {

        AidPackageItem entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("AidPackageItem not found"));

        //Update entity fields
        mapper.updateEntity(dto, entity);

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Get single item
    @Override
    public AidPackageItemResponseDTO getById(String id) {

        AidPackageItem entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("AidPackageItem not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all items
    @Override
    public List<AidPackageItemResponseDTO> getAll() {

        return mapper.toResponseDTOList(repository.findAll());
    }

    //Delete item
    @Override
    public void delete(String id) {

        if (!repository.existsById(id)) {
            throw new RuntimeException("AidPackageItem not found");
        }

        repository.deleteById(id);
    }

    //Get items by package
    @Override
    public List<AidPackageItemResponseDTO> getByAidPackage(String aidPackageId) {

        return mapper.toResponseDTOList(
                repository.findByAidPackage_Id(aidPackageId)
        );
    }
}