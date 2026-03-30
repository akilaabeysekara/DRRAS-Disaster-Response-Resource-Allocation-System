package lk.ijse.drras.service.aid.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.aid.aidpackage.*;
import lk.ijse.drras.entity.aid.AidPackage;
import lk.ijse.drras.mapper.aid.AidPackageMapper;
import lk.ijse.drras.repository.aid.AidPackageRepository;
import lk.ijse.drras.service.aid.AidPackageService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AidPackageServiceImpl implements AidPackageService {

    private final AidPackageRepository repository;
    private final AidPackageMapper mapper;
    private final IdGenerator idGenerator;


    //Create new aid package
    @Override
    public AidPackageResponseDTO create(AidPackageCreateDTO dto) {

        AidPackage aidPackage = mapper.toEntity(dto);

        //Generate ID
        aidPackage.setId(idGenerator.generate("aid_package","APK"));

        repository.save(aidPackage);

        return mapper.toResponse(aidPackage);
    }


    //Update aid package
    @Override
    public AidPackageResponseDTO update(String id, AidPackageUpdateDTO dto) {

        AidPackage aidPackage = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("AidPackage not found"));

        mapper.updateEntity(aidPackage, dto);

        repository.save(aidPackage);

        return mapper.toResponse(aidPackage);
    }


    //Get aid package by ID
    @Override
    public AidPackageResponseDTO getById(String id) {

        AidPackage aidPackage = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("AidPackage not found"));

        return mapper.toResponse(aidPackage);
    }


    //Get all aid packages
    @Override
    public List<AidPackageResponseDTO> getAll() {

        List<AidPackage> aidPackages = repository.findAll();

        return mapper.toResponseList(aidPackages);
    }


    //Delete aid package
    @Override
    public void delete(String id) {

        if(!repository.existsById(id)){
            throw new RuntimeException("AidPackage not found");
        }

        repository.deleteById(id);
    }
}