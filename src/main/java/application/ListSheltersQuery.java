package application;

import domain.Shelter;
import gateway.ShelterGateway;

import java.util.List;

public class ListSheltersQuery {

    private final ShelterGateway shelterGateway;

    public ListSheltersQuery(ShelterGateway shelterGateway) {
        this.shelterGateway = shelterGateway;
    }

    public List<Shelter> execute() {
        return shelterGateway.listShelters();
    }
}