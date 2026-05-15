package com.example.application.services;

import com.example.application.data.SampleBook;
import com.example.application.data.SamplePerson;
import com.example.application.data.SamplePersonRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SamplePersonService {

    private final SamplePersonRepository repository;

    public SamplePersonService(SamplePersonRepository repository) {
        this.repository = repository;
    }

    public Optional<SamplePerson> get(Long id) {
        return repository.findById(id);
    }

    public SamplePerson save(SamplePerson entity) {
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Page<SamplePerson> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<SamplePerson> list(Pageable pageable, Specification<SamplePerson> filter) {
        return repository.findAll(filter, pageable);
    }

    public int count() {
        return (int) repository.count();
    }

    public Set<SamplePerson> getAll() {
        return new HashSet<>(repository.findAll());
    }

    @Transactional
    public void addBookToPerson(Long personId, SampleBook book) {
        SamplePerson person = repository.findById(personId).orElseThrow();
        if (person.getSampleBooks() == null) {
            person.setSampleBooks(new HashSet<>());
        }
        person.getSampleBooks().add(book);
        repository.save(person);
    }
}