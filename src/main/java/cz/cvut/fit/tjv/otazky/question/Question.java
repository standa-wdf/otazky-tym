package cz.cvut.fit.tjv.otazky.question;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
public class Question {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String text;

    @Column(nullable = false, length = 50)
    private String author;

    private int votes;

    @Column(nullable = false)
    private Instant createdAt;

    protected Question() {}

    public Question(String text, String author) {
        this.text = text;
        this.author = author;
        this.createdAt = Instant.now();
    }

    public void vote() {
        votes++;
    }

    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getAuthor() {
        return author;
    }

    public int getVotes() {
        return votes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
