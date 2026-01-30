// Implemented from scratch by me after restarting the project.
// Logic written based on Udacity requirements and official Spring documentation.
package com.udacity.jdnd.course3.critter.user;

import com.udacity.jdnd.course3.critter.pet.Pet;
import com.udacity.jdnd.course3.critter.pet.PetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final PetRepository petRepository;

    @Autowired
    public UserService(CustomerRepository customerRepository,
                       EmployeeRepository employeeRepository,
                       PetRepository petRepository) {
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.petRepository = petRepository;
    }

    // ==== CUSTOMER METHODS ====

    public Customer saveCustomer(Customer customer, List<Long> petIds) {
        Customer savedCustomer = customerRepository.save(customer);

        // Associate pets with customer if petIds provided
        if (petIds != null && !petIds.isEmpty()) {
            for (Long petId : petIds) {
                Pet pet = petRepository.findById(petId)
                        .orElseThrow(() -> new RuntimeException("Pet not found with id: " + petId));
                pet.setOwner(savedCustomer);
                petRepository.save(pet);
            }
        }

        return savedCustomer;
    }

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        List<Customer> customers = customerRepository.findAll();

        // Force loading of pets for each customer
        for (Customer customer : customers) {
            // This triggers lazy loading
            customer.getPets().size();
        }

        return customers;
    }

    public Customer getCustomerById(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    public Customer getCustomerByPetId(Long petId) {
        Customer customer = customerRepository.findCustomerByPetId(petId);
        if (customer == null) {
            throw new RuntimeException("No customer found for pet id: " + petId);
        }
        return customer;
    }

    // ==== EMPLOYEE METHODS ====

    public Employee saveEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    public Employee getEmployeeById(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public void setEmployeeAvailability(Set<DayOfWeek> daysAvailable, Long employeeId) {
        Employee employee = getEmployeeById(employeeId);
        employee.setDaysAvailable(daysAvailable);
        employeeRepository.save(employee);
    }

    public List<Employee> findEmployeesForService(DayOfWeek day, Set<EmployeeSkill> skills) {
        List<Employee> availableEmployees = employeeRepository.findAllByDaysAvailableContaining(day);

        return availableEmployees.stream()
                .filter(employee -> employee.getSkills() != null && employee.getSkills().containsAll(skills))
                .collect(Collectors.toList());
    }
}