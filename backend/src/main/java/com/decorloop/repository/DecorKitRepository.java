package com.decorloop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.decorloop.entity.DecorKit;

@Repository
public interface DecorKitRepository extends JpaRepository<DecorKit, Long>, JpaSpecificationExecutor<DecorKit> {

}
