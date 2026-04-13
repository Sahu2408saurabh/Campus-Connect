package com.campus.repository;

import com.campus.model.Note;
import com.campus.model.NoteRating;
import com.campus.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface NoteRatingRepository extends JpaRepository<NoteRating, Long> {
    Optional<NoteRating> findByNoteAndUser(Note note, User user);
    long countByNote(Note note);
    Double findAverageRatingByNote(Note note);
}