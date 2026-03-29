//package lk.ijse.drras.service.impl;
//
//import lombok.RequiredArgsConstructor;
//import lk.ijse.drras.dto.request.DisasterRequestDTO;
//import lk.ijse.drras.dto.response.DisasterResponseDTO;
//import lk.ijse.drras.entity.disaster.DisasterEvent;
//import lk.ijse.drras.exception.CustomException;
//import lk.ijse.drras.mapper.DisasterMapper;
//import lk.ijse.drras.repository.DisasterEventRepository;
//import lk.ijse.drras.service.DisasterService;
//import lk.ijse.drras.util.IdGenerator;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//@Transactional
//public class DisasterServiceImpl implements DisasterService {
//
//    private final DisasterEventRepository disasterRepo;
//    private final DisasterMapper mapper;
//
//    @Override
//    public DisasterResponseDTO createDisaster(DisasterRequestDTO dto) {
//
//        DisasterEvent disaster = mapper.toEntity(dto);
//
//        disaster.setId(IdGenerator.generate("DIS"));
//        disaster.setStartTime(LocalDateTime.now());
//        disaster.setIsActive(true);
//
//        disasterRepo.save(disaster);
//
//        return mapper.toResponse(disaster);
//    }
//
//    @Override
//    public DisasterResponseDTO getDisaster(String id) {
//
//        DisasterEvent disaster = disasterRepo.findById(id)
//                .orElseThrow(() -> new CustomException("Disaster not found"));
//
//        return mapper.toResponse(disaster);
//    }
//
//    @Override
//    public List<DisasterResponseDTO> getAllDisasters() {
//
//        return disasterRepo.findAll()
//                .stream()
//                .map(mapper::toResponse)
//                .toList();
//    }
//
//    @Override
//    public void closeDisaster(String id) {
//
//        DisasterEvent disaster = disasterRepo.findById(id)
//                .orElseThrow(() -> new CustomException("Disaster not found"));
//
//        disaster.setIsActive(false);
//        disaster.setEndTime(LocalDateTime.now());
//    }
//}