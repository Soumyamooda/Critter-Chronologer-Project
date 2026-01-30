package com.udacity.jdnd.course3.critter.pet;

import com.udacity.jdnd.course3.critter.user.Customer;
import com.udacity.jdnd.course3.critter.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PetService {

    private final PetRepository petRepository;
    private final UserService userService;

    @Autowired
    public PetService(PetRepository petRepository, UserService userService) {
        this.petRepository = petRepository;
        this.userService = userService;
    }

    public Pet savePet(Pet pet, Long ownerId) {
        // Set owner if provided
        if (ownerId != null) {
            Customer owner = userService.getCustomerById(ownerId);
            pet.setOwner(owner);
            // The customer's pets list will be updated through cascade
        }

        Pet savedPet = petRepository.save(pet);

        // If owner was set, ensure the relationship is saved
        if (ownerId != null && savedPet.getOwner() != null) {
            // Refresh to ensure bidirectional relationship
            Customer owner = savedPet.getOwner();
            if (!owner.getPets().contains(savedPet)) {
                owner.getPets().add(savedPet);
            }
        }

        return savedPet;
    }

    public Pet getPetById(Long petId) {
        return petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet not found"));
    }

    public List<Pet> getAllPets() {
        return petRepository.findAll();
    }

    public List<Pet> getPetsByOwnerId(Long ownerId) {
        return petRepository.findAllByOwnerId(ownerId);
    }
}