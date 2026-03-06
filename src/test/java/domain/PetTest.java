package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PetTest {

    @Test
    void shouldCreateValidPet() {
        Pet pet = new Pet(
                1L,
                PetType.GATO,
                new PetName("Mimi"),
                "SRD",
                new AgeYears(2),
                "Branco",
                new WeightKg(3.2)
        );

        assertEquals(1L, pet.id());
        assertEquals(PetType.GATO, pet.type());
        assertEquals("Mimi", pet.name().value());
    }

    @Test
    void shouldRejectNullBreed() {
        assertThrows(IllegalArgumentException.class, () -> new Pet(
                1L,
                PetType.GATO,
                new PetName("Mimi"),
                null, // cobre branch breed == null
                new AgeYears(2),
                "Branco",
                new WeightKg(3.2)
        ));
    }

    @Test
    void shouldRejectBlankBreed() {
        assertThrows(IllegalArgumentException.class, () -> new Pet(
                1L,
                PetType.GATO,
                new PetName("Mimi"),
                " ",
                new AgeYears(2),
                "Branco",
                new WeightKg(3.2)
        ));
    }

    @Test
    void shouldRejectNullColor() {
        assertThrows(IllegalArgumentException.class, () -> new Pet(
                1L,
                PetType.GATO,
                new PetName("Mimi"),
                "SRD",
                new AgeYears(2),
                null, // cobre branch color == null
                new WeightKg(3.2)
        ));
    }

    @Test
    void shouldRejectBlankColor() {
        assertThrows(IllegalArgumentException.class, () -> new Pet(
                1L,
                PetType.GATO,
                new PetName("Mimi"),
                "SRD",
                new AgeYears(2),
                " ",
                new WeightKg(3.2)
        ));
    }
}