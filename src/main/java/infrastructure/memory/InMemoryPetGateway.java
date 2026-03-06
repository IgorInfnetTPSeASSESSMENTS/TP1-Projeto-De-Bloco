package infrastructure.memory;

import domain.*;
import exception.EntityNotFoundException;
import exception.InvalidUserInputException;
import gateway.PetGateway;
import gateway.ShelterGateway;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/*
 * InMemoryPetGateway: implementação em memória simples de PetGateway usada em testes e demo.
 * Notas de design:
 * - Usa Maps e Lists para agrupar pets por id de abrigo e permitir lookup por id do pet.
 * - `petSequence` é um AtomicLong para gerar ids únicos; a classe não é pensada para uso concorrente pesado,
 *   mas a sequência é segura para geração de ids concorrente.
 * - Persistência é efêmera: os dados existem apenas em memória do processo.
 * - Importação/exportação CSV seguem um formato específico (ver implementations de importPets/exportPets).
 */
public class InMemoryPetGateway implements PetGateway {

    private final ShelterGateway shelterGateway;
    private final AtomicLong petSequence = new AtomicLong(1);

    // shelterId -> pets
    private final Map<Long, List<Pet>> petsByShelterId = new HashMap<>();
    // petId -> shelterId
    private final Map<Long, Long> shelterIdByPetId = new HashMap<>();
    // petId -> pet
    private final Map<Long, Pet> byId = new LinkedHashMap<>();

    public InMemoryPetGateway(ShelterGateway shelterGateway) {
        this.shelterGateway = shelterGateway;
    }

    @Override
    public List<Pet> listPets(String shelterIdOrName) {
        long shelterId = resolveShelterId(shelterIdOrName);
        return List.copyOf(petsByShelterId.getOrDefault(shelterId, List.of()));
    }

    @Override
    public Optional<Pet> findById(Long petId) {
        if (petId == null) return Optional.empty();
        return Optional.ofNullable(byId.get(petId));
    }

    @Override
    public Pet registerPet(String shelterIdOrName, Pet pet) {
        long shelterId = resolveShelterId(shelterIdOrName);

        long id = petSequence.getAndIncrement();
        Pet created = new Pet(
                id,
                pet.type(),
                pet.name(),
                pet.breed(),
                pet.age(),
                pet.color(),
                pet.weight()
        );

        byId.put(id, created);
        shelterIdByPetId.put(id, shelterId);
        petsByShelterId.computeIfAbsent(shelterId, k -> new ArrayList<>()).add(created);

        return created;
    }

    @Override
    public Pet updatePet(Long petId, Pet updated) {
        Pet existing = byId.get(petId);
        if (existing == null) {
            throw new EntityNotFoundException("Pet não encontrado (id=" + petId + ").");
        }

        // mantém o mesmo ID
        Pet newPet = new Pet(
                existing.id(),
                updated.type(),
                updated.name(),
                updated.breed(),
                updated.age(),
                updated.color(),
                updated.weight()
        );

        byId.put(existing.id(), newPet);

        Long shelterId = shelterIdByPetId.get(existing.id());
        if (shelterId != null) {
            List<Pet> list = petsByShelterId.getOrDefault(shelterId, new ArrayList<>());
            for (int i = 0; i < list.size(); i++) {
                if (Objects.equals(list.get(i).id(), existing.id())) {
                    list.set(i, newPet);
                    break;
                }
            }
        }

        return newPet;
    }

    @Override
    public void deletePet(Long petId) {
        Pet existing = byId.remove(petId);
        if (existing == null) {
            throw new EntityNotFoundException("Pet não encontrado (id=" + petId + ").");
        }

        Long shelterId = shelterIdByPetId.remove(petId);
        if (shelterId != null) {
            List<Pet> list = petsByShelterId.getOrDefault(shelterId, new ArrayList<>());
            list.removeIf(p -> Objects.equals(p.id(), petId));
        }
    }

    @Override
    public int importPets(String shelterIdOrName, String csvFileName) {
        long shelterId = resolveShelterId(shelterIdOrName);

        try (BufferedReader reader = new BufferedReader(new FileReader(csvFileName))) {
            int created = 0;
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] parts = line.split(",");
                if (parts.length < 6) {
                    throw new InvalidUserInputException("CSV inválido: esperado 6 colunas.");
                }

                String type = parts[0].trim();
                String name = parts[1].trim();
                String breed = parts[2].trim();
                int age = Integer.parseInt(parts[3].trim());
                String color = parts[4].trim();
                double weight = Double.parseDouble(parts[5].trim());

                Pet pet = new Pet(
                        null,
                        PetType.from(type),
                        new PetName(name),
                        breed,
                        new AgeYears(age),
                        color,
                        new WeightKg(weight)
                );

                // Create local
                long id = petSequence.getAndIncrement();
                Pet createdPet = new Pet(id, pet.type(), pet.name(), pet.breed(), pet.age(), pet.color(), pet.weight());

                byId.put(id, createdPet);
                shelterIdByPetId.put(id, shelterId);
                petsByShelterId.computeIfAbsent(shelterId, k -> new ArrayList<>()).add(createdPet);

                created++;
            }

            return created;
        } catch (InvalidUserInputException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidUserInputException("Falha ao importar CSV: " + (e.getMessage() == null ? "erro desconhecido" : e.getMessage()));
        }
    }

    private long resolveShelterId(String shelterIdOrName) {
        if (shelterIdOrName == null || shelterIdOrName.isBlank()) {
            throw new InvalidUserInputException("Id ou nome do abrigo não pode ser vazio.");
        }

        String raw = shelterIdOrName.trim();

        // tenta parsear como id
        try {
            long id = Long.parseLong(raw);
            if (shelterGateway.findById(id).isEmpty()) {
                throw new EntityNotFoundException("Abrigo não encontrado (id=" + id + ").");
            }
            return id;
        } catch (NumberFormatException ignored) {
            // tenta por nome
            return shelterGateway.findByName(raw)
                    .map(Shelter::id)
                    .orElseThrow(() -> new EntityNotFoundException("Abrigo não encontrado (nome=" + raw + ")."));
        }
    }

    @Override
    public int exportPets(String shelterIdOrName, String csvFileName) {
        long shelterId = resolveShelterId(shelterIdOrName);

        try (java.io.BufferedWriter writer = java.nio.file.Files.newBufferedWriter(
                java.nio.file.Path.of(csvFileName),
                java.nio.charset.StandardCharsets.UTF_8
        )) {
            List<Pet> pets = petsByShelterId.getOrDefault(shelterId, List.of());

            writer.write("tipo,nome,raca,idade,cor,peso");
            writer.newLine();

            for (Pet p : pets) {
                String line = String.format(java.util.Locale.US,
                        "%s,%s,%s,%d,%s,%.2f",
                        p.type().name(),
                        p.name().value(),
                        p.breed(),
                        p.age().value(),
                        p.color(),
                        p.weight().value()
                );
                writer.write(line);
                writer.newLine();
            }

            return pets.size();

        } catch (Exception e) {
            throw new InvalidUserInputException(
                    "Falha ao exportar CSV: " + (e.getMessage() == null ? "erro desconhecido" : e.getMessage())
            );
        }
    }
}
