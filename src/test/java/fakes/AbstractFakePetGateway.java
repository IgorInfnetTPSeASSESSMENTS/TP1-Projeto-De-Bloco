package fakes;

import domain.Pet;
import gateway.PetGateway;

import java.util.List;
import java.util.Optional;

public abstract class AbstractFakePetGateway implements PetGateway {
    @Override public List<Pet> listPets(String shelterIdOrName) { throw new UnsupportedOperationException(); }
    @Override public Optional<Pet> findById(Long petId) { throw new UnsupportedOperationException(); }
    @Override public Pet registerPet(String shelterIdOrName, Pet pet) { throw new UnsupportedOperationException(); }
    @Override public Pet updatePet(Long petId, Pet updated) { throw new UnsupportedOperationException(); }
    @Override public void deletePet(Long petId) { throw new UnsupportedOperationException(); }
    @Override public int importPets(String shelterIdOrName, String csvFileName) { throw new UnsupportedOperationException(); }
    @Override public int exportPets(String shelterIdOrName, String csvFileName) { throw new UnsupportedOperationException(); }
}
