package com.example.person.controller;

import com.example.person.model.Person;
import com.example.person.model.Weather;
import com.example.person.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/person")
public class PersonController {

    @Autowired
    private PersonRepository repository;

    @Autowired
    private RestTemplate restTemplate = new RestTemplate();


    @Autowired
    public PersonController(PersonRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;

        if (repository.count() == 0) {
            repository.save(new Person("Ингеборга", "Латышевна", "Дапкунайте", LocalDate.of(1986, 4, 26), "Penza"));
            repository.save(new Person("Наталья", "Пехотовна", "Морская", LocalDate.of(1964, 2, 13), "Saransk"));
        }
    }

    @GetMapping
    public List<Person> findAll() {
        return (List<Person>) repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Person> getPersonById(@PathVariable int id) {
        Optional<Person> person = repository.findById(id);
        return person.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Person> createPerson(@RequestBody Person person) {
        Person saved = repository.save(person);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Person> updatePersonByID(@PathVariable int id, @RequestBody Person personDetails) {
        Optional<Person> existingOpt = repository.findById(id);
        if (existingOpt.isPresent()) {
            Person existing = existingOpt.get();
            existing.setFirstname(personDetails.getFirstname());
            existing.setSurname(personDetails.getSurname());
            existing.setLastname(personDetails.getLastname());
            existing.setBirthday(personDetails.getBirthday());
            existing.setLocation(personDetails.getLocation());

            Person updated = repository.save(existing);
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePersonByID(@PathVariable int id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/weather")
    public ResponseEntity<Weather> getPersonWeatherByID(@PathVariable int id) {
        Optional<Person> personOptional = repository.findById(id);

        if (personOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Person p = personOptional.get();
        String locName = p.getLocation();

        String url = "http://location-service/location/weather?name=" + locName;

        try {
            Weather w = restTemplate.getForObject(url, Weather.class);

            if (w == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(w);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }
}