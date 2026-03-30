package lk.ijse.drras.repository.resource;

import lk.ijse.drras.entity.resource.ResourceAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResourceAllocationRepository extends JpaRepository<ResourceAllocation, String> {

}