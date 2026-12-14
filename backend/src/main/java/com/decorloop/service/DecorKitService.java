package com.decorloop.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.decorloop.dto.CreateDecorKitRequest;
import com.decorloop.dto.DecorKitResponse;
import com.decorloop.dto.PagedResponse;
import com.decorloop.dto.UpdateDecorKitRequest;
import com.decorloop.entity.DecorKit;
import com.decorloop.entity.KitCategory;
import com.decorloop.exception.ResourceNotFoundException;
import com.decorloop.repository.DecorKitRepository;

import jakarta.persistence.criteria.Predicate;

@Service
public class DecorKitService {

        private final DecorKitRepository kitRepository;

        public DecorKitService(DecorKitRepository kitRepository) {
                this.kitRepository = kitRepository;
        }

        private DecorKitResponse toResponse(DecorKit kit) {
                return new DecorKitResponse(kit.getId(), kit.getTitle(), kit.getCategory(), kit.getPricePerDay(),
                                kit.getSecurityDeposit(), kit.getCity());
        }

        @Transactional(readOnly = true)
        public PagedResponse<DecorKitResponse> getKits(String city, KitCategory category, String search,
                        Pageable pageable) {

                Specification<DecorKit> spec = (root, query, cb) -> {

                        List<Predicate> predicates = new ArrayList<>();

                        if (city != null && !city.isBlank()) {
                                predicates.add(
                                                cb.equal(
                                                                cb.lower(root.get("city")),
                                                                city.trim().toLowerCase()));
                        }

                        if (category != null) {
                                predicates.add(
                                                cb.equal(root.get("category"), category));
                        }

                        if (search != null && !search.isBlank()) {
                                predicates.add(cb.like(cb.lower(root.get("title")),
                                                "%" + search.trim().toLowerCase() + "%"));
                        }

                        return cb.and(predicates.toArray(new Predicate[0]));

                };

                Page<DecorKitResponse> page =  kitRepository.findAll(spec,pageable).map(this::toResponse);

                return new PagedResponse<>(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),page.isLast());

        }

        @Transactional(readOnly = true)
        public DecorKitResponse getKitById(Long id) {

                return kitRepository.findById(id).map(this::toResponse)
                                .orElseThrow(() -> new ResourceNotFoundException("Kit not found with id: " + id));
        }

        @Transactional
        public DecorKitResponse createKit(CreateDecorKitRequest request) {

                DecorKit kit = new DecorKit(request.title(), request.category(), request.pricePerDay(),
                                request.securityDeposit(), request.city());

                DecorKit savedKit = kitRepository.save(kit);

                return toResponse(savedKit);

        }

        @Transactional
        public DecorKitResponse updateKit(Long id, UpdateDecorKitRequest request) {

                DecorKit kit = kitRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Kit not found with id: " + id));

                kit.setCategory(request.category());

                kit.setCity(request.city());
                kit.setPricePerDay(request.pricePerDay());
                kit.setSecurityDeposit(request.securityDeposit());
                kit.setTitle(request.title());

                return toResponse(kit);

        }

        @Transactional
        public void deleteKit(Long id) {
                DecorKit kit = kitRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Kit not found with id: " + id));

                kitRepository.delete(kit);

        }

}
