package com.example.application.services;

import com.example.application.data.SampleBook;
import com.example.application.data.SampleBookRepository;
import com.example.application.data.SamplePerson;
import com.example.application.data.SamplePersonRepository;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SampleBookService {

    private final SampleBookRepository repository;
    private final SamplePersonRepository samplePersonRepository;

    public SampleBookService(SampleBookRepository repository, SamplePersonRepository samplePersonRepository) {
        this.repository = repository;
        this.samplePersonRepository = samplePersonRepository;
    }

    public Optional<SampleBook> get(Long id) {
        return repository.findById(id);
    }

    public SampleBook save(SampleBook entity) {
        return repository.save(entity);
    }

    @Transactional
    public void delete(Long id) {
        SampleBook book = repository.findById(id).orElseThrow();
        Set<SamplePerson> persons = book.getSamplePersons();
        if (persons != null) {
            for (SamplePerson person : persons) {
                person.getSampleBooks().remove(book);
                samplePersonRepository.save(person);
            }
        }
        repository.deleteById(id);
    }

    public Page<SampleBook> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<SampleBook> list(Pageable pageable, Specification<SampleBook> filter) {
        return repository.findAll(filter, pageable);
    }

    public int count() {
        return (int) repository.count();
    }
}