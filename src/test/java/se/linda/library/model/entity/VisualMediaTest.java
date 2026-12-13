package se.linda.library.model.entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class VisualMediaTest {

    @Test
    public void toString_shouldNotThrow_whenActorsIsNull(){

        Film film = new Film();
        film.setTitle("Title");
        film.setActors(null);

        assertDoesNotThrow(film::toString);
    }

    @Test
    public void toString_shouldNotContainActors_whenActorsIsNull(){
        Film film = new Film();
        film.setActors(null);
        assertFalse(film.toString().contains("Actors: "));
    }

    @Test
    public void toString_shouldContainActors_whenActorsHasValues(){
        Film film = new Film();
        film.setActors(List.of("Anna"));
        assertTrue(film.toString().contains("Actors: "));
    }
}
