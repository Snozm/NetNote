package server.database;

import commons.Note;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    Optional<Note> findByTitle(String title);
    List<Note> findByTitleContaining(String title);
    List<Note> findByTextContaining(String text);
}
