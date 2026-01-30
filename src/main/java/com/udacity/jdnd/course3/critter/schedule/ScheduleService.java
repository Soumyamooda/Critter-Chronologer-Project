// Implemented from scratch after restarting the project.
// Logic written based on Udacity requirements and official documentation.
package com.udacity.jdnd.course3.critter.schedule;

import com.udacity.jdnd.course3.critter.pet.Pet;
import com.udacity.jdnd.course3.critter.pet.PetService;
import com.udacity.jdnd.course3.critter.user.Employee;
import com.udacity.jdnd.course3.critter.user.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final UserService userService;
    private final PetService petService;

    public ScheduleService(ScheduleRepository scheduleRepository,
                           UserService userService,
                           PetService petService) {
        this.scheduleRepository = scheduleRepository;
        this.userService = userService;
        this.petService = petService;
    }

    // Create a new schedule
    public Schedule createSchedule(Schedule schedule, List<Long> employeeIds, List<Long> petIds) {
        // Save schedule first
        Schedule savedSchedule = scheduleRepository.save(schedule);

        // Initialize lists if null
        if (savedSchedule.getEmployees() == null) {
            savedSchedule.setEmployees(new ArrayList<>());
        }
        if (savedSchedule.getPets() == null) {
            savedSchedule.setPets(new ArrayList<>());
        }

        // Handle employees
        if (employeeIds != null && !employeeIds.isEmpty()) {
            List<Employee> employees = new ArrayList<>();
            for (Long employeeId : employeeIds) {
                Employee employee = userService.getEmployeeById(employeeId);
                employees.add(employee);
                // Initialize employee's schedules if null
                if (employee.getSchedules() == null) {
                    employee.setSchedules(new ArrayList<>());
                }
                employee.getSchedules().add(savedSchedule);
            }
            savedSchedule.setEmployees(employees);
        }

        // Handle pets
        if (petIds != null && !petIds.isEmpty()) {
            List<Pet> pets = new ArrayList<>();
            for (Long petId : petIds) {
                Pet pet = petService.getPetById(petId);
                pets.add(pet);
                // Initialize pet's schedules if null
                if (pet.getSchedules() == null) {
                    pet.setSchedules(new ArrayList<>());
                }
                pet.getSchedules().add(savedSchedule);
            }
            savedSchedule.setPets(pets);
        }

        // Save and return
        return scheduleRepository.save(savedSchedule);
    }
    // Get all schedules
    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    // Get schedules for a pet
    public List<Schedule> getSchedulesForPet(Long petId) {
        return scheduleRepository.findAllByPetsId(petId);
    }

    // Get schedules for an employee
    public List<Schedule> getSchedulesForEmployee(Long employeeId) {
        return scheduleRepository.findAllByEmployeesId(employeeId);
    }

    // Get schedules for a customer (all schedules for all pets of the customer)
    public List<Schedule> getSchedulesForCustomer(Long customerId) {
        // Get all pets of the customer
        List<Pet> customerPets = petService.getPetsByOwnerId(customerId);

        // Collect all schedules for these pets
        List<Schedule> customerSchedules = new ArrayList<>();
        for (Pet pet : customerPets) {
            customerSchedules.addAll(scheduleRepository.findAllByPetsId(pet.getId()));
        }

        return customerSchedules;
    }

    // Get schedule by ID with details
    public Schedule getScheduleById(Long scheduleId) {
        return scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + scheduleId));
    }
}