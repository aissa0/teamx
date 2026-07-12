package com.boutique.maison.service;

import com.boutique.maison.model.HeroSlide;
import com.boutique.maison.repository.HeroSlideRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HeroSlideService {

    private final HeroSlideRepository heroSlideRepository;

    public HeroSlideService(HeroSlideRepository heroSlideRepository) {
        this.heroSlideRepository = heroSlideRepository;
    }

    public List<HeroSlide> getActiveSlides() {
        return heroSlideRepository.findByActiveTrueOrderBySortOrderAsc();
    }

    public List<HeroSlide> findAll() {
        return heroSlideRepository.findAllByOrderBySortOrderAsc();
    }

    public Optional<HeroSlide> findById(Long id) {
        return heroSlideRepository.findById(id);
    }

    public HeroSlide save(HeroSlide slide) {
        return heroSlideRepository.save(slide);
    }

    public void delete(Long id) {
        heroSlideRepository.deleteById(id);
    }

    public long count() {
        return heroSlideRepository.count();
    }
}