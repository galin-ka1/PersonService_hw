package cohort_65.java.personservice.person.dao;

import cohort_65.java.personservice.person.dto.CityPopulationDto;
import cohort_65.java.personservice.person.dto.EmployeeDto;
import cohort_65.java.personservice.person.model.Child;
import cohort_65.java.personservice.person.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PersonRepository extends JpaRepository<Person, Integer> {
    List<Person> findByAddressCityIgnoreCase(String city);

    List<Person> findByNameIgnoreCase(String name);

    List<Person> findByBirthDateBetween(LocalDate birthDateAfter, LocalDate birthDateBefore);

    @Query("SELECT new cohort_65.java.personservice.person.dto.CityPopulationDto" +
            "(p.address.city, COUNT(p)) " +
            "FROM Person p GROUP BY p.address.city")
    List<CityPopulationDto> getCityPopulation();

    @Query("SELECT new cohort_65.java.personservice.person.dto.EmployeeDto(e.company, e.salary) FROM Employee e WHERE e.salary BETWEEN :min AND :max")
    List<EmployeeDto> getEmployeesBySalary(Integer min, Integer max);


    @Query("SELECT c FROM Child c")
    List<Child> findAllChildren();

    Object findByAgeLessThan(int i);

    Object findBySalaryGreaterThan(int i);

    Object countByCity(String ny);

    Object findByAgeBetween(int i, int i1);

    Object findByName(String john);

    Object findByCity(String ny);
}
