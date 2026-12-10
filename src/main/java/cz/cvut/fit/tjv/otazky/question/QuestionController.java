package cz.cvut.fit.tjv.otazky.question;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    public record NewQuestion(
            @NotBlank @Size(max = 300) String text, @Size(max = 50) String author) {}

    private final QuestionRepository repository;

    public QuestionController(QuestionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Question> list() {
        return repository.findAllByOrderByVotesDescCreatedAtDesc();
    }

    @PostMapping
    public ResponseEntity<Question> create(@Valid @RequestBody NewQuestion body) {
        String author =
                body.author() == null || body.author().isBlank() ? "anonym" : body.author().strip();
        Question saved = repository.save(new Question(body.text().strip(), author));
        var location =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(saved.getId())
                        .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PostMapping("/{id}/vote")
    @Transactional
    public Question vote(@PathVariable Long id) {
        Question question =
                repository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Otázka " + id + " neexistuje."));
        question.vote();
        return question;
    }
}
