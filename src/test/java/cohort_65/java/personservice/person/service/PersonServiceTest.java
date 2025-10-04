package cohort_65.java.personservice.person.service;

import cohort_65.java.personservice.person.dao.PersonRepository;
import cohort_65.java.personservice.person.dto.*;
import cohort_65.java.personservice.person.dto.exception.PersonNotFoundException;
import cohort_65.java.personservice.person.model.Address;
import cohort_65.java.personservice.person.model.Child;
import cohort_65.java.personservice.person.model.Employee;
import cohort_65.java.personservice.person.model.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PersonServiceTest {

    private PersonRepository personRepository;
    private ModelMapper modelMapper;
    private PersonModelDtoMapper mapper;
    private PersonServiceImpl personService;

    // Предсозданные объекты для всех тестов
    private Person p1, p2, p3;
    private Child c1, c2;
    private Employee e1, e2;

    @BeforeEach
    void setUp() {
        personRepository = Mockito.mock(PersonRepository.class);
        modelMapper = new ModelMapper();
        mapper = Mockito.mock(PersonModelDtoMapper.class);
        personService = new PersonServiceImpl(personRepository, modelMapper, mapper);

        // Создание объектов
        p1 = new Person(1,"John",LocalDate.of(1995,5,10), new Address("NY","Street 1",100));
        p2 = new Person(2,"Alice",LocalDate.of(1990,3,15), new Address("NY","Street 2",200));
        p3 = new Person(3,"Mary",LocalDate.of(1997,4,15), new Address("LA","Street 3",300));

        c1 = new Child(1,"Tommy", LocalDate.of(2013,5,10), new Address("NY","Street 1",100),"Sunshine");
        c2 = new Child(2,"Tom", LocalDate.of(2013,5,10), new Address("NY","Street 2",100),"Sunset");

        e1 = new Employee(1,"John",LocalDate.of(1995,5,10), new Address("NY","Street 1",100),"TechCorp",5000);
        e2 = new Employee(2,"Johny",LocalDate.of(1995,5,10), new Address("NY","Street 2",100),"TechCorp",6000);
    }

    @Test
    void addPerson_Positive() {
        PersonDto dto = new PersonDto();
        dto.setId(1);
        when(personRepository.existsById(1)).thenReturn(false);
        when(mapper.mapToModel(dto)).thenReturn(p1);

        boolean result = personService.addPerson(dto);

        assertThat(result).isTrue();
        verify(personRepository).save(p1);
    }

    @Test
    void addPerson_AlreadyExists() {
        PersonDto dto = new PersonDto();
        dto.setId(1);
        when(personRepository.existsById(1)).thenReturn(true);

        boolean result = personService.addPerson(dto);

        assertThat(result).isFalse();
        verify(personRepository, never()).save(any());
    }

    @Test
    void findPersonById_Positive() {
        when(personRepository.findById(1)).thenReturn(Optional.of(p1));
        when(mapper.mapToDto(p1)).thenReturn(new PersonDto());

        PersonDto dto = personService.findPersonById(1);

        assertThat(dto).isNotNull();
        verify(personRepository).findById(1);
    }

    @Test
    void findPersonById_NotFound() {
        when(personRepository.findById(10)).thenReturn(Optional.empty());
        assertThrows(PersonNotFoundException.class, () -> personService.findPersonById(10));
        verify(personRepository).findById(10);
    }

    @Test
    void removePersonById_Positive() {
        when(personRepository.findById(1)).thenReturn(Optional.of(p1));

        PersonDto dto = personService.removePersonById(1);

        assertThat(dto).isNotNull();
        verify(personRepository).delete(p1);
    }

    @Test
    void updatePersonName_Positive() {
        when(personRepository.findById(1)).thenReturn(Optional.of(p1));
        when(personRepository.save(p1)).thenReturn(p1);

        PersonDto dto = personService.updatePersonName(1, "Johnny");

        assertThat(dto.getName()).isEqualTo("Johnny");
        verify(personRepository).save(p1);
    }

    @Test
    void updatePersonAddress_Positive() {
        AddressDto newAddressDto = new AddressDto();
        newAddressDto.setCity("LA");
        newAddressDto.setStreet("Street 2");
        newAddressDto.setBuilding(200);

        when(personRepository.findById(1)).thenReturn(Optional.of(p1));
        when(personRepository.save(p1)).thenReturn(p1);

        PersonDto dto = personService.updatePersonAddress(1, newAddressDto);

        assertThat(dto.getAddress().getCity()).isEqualTo("LA");
        assertThat(dto.getAddress().getBuilding()).isEqualTo(200);
        verify(personRepository).save(p1);
    }

    @Test
    void findPersonsByCity_Positive() {
        when(personRepository.findByAddressCityIgnoreCase("NY")).thenReturn(List.of(p1,p2));

        PersonDto[] dtos = personService.findPersonsByCity("NY");

        assertThat(dtos).hasSize(2);
        assertThat(dtos[0].getAddress().getCity()).isEqualTo("NY");
    }

    @Test
    void findPersonsByName_Positive() {
        when(personRepository.findByNameIgnoreCase("John")).thenReturn(List.of(p1));

        PersonDto[] dtos = personService.findPersonsByName("John");

        assertThat(dtos).hasSize(1);
        assertThat(dtos[0].getName()).isEqualTo("John");
    }

    @Test
    void findPersonsBetweenAge_Positive() {
        when(personRepository.findByBirthDateBetween(any(),any())).thenReturn(List.of(p1,p2));

        PersonDto[] dtos = personService.findPersonsBetweenAge(20,35);

        assertThat(dtos).hasSize(2);
        assertThat(dtos[0].getName()).isEqualTo("John");
        assertThat(dtos[1].getName()).isEqualTo("Alice");
    }

    @Test
    void getCityPopulation_Positive() {
        CityPopulationDto dto1 = new CityPopulationDto("NY",5L);
        CityPopulationDto dto2 = new CityPopulationDto("LA",3L);
        when(personRepository.getCityPopulation()).thenReturn(List.of(dto1,dto2));

        Iterable<CityPopulationDto> result = personService.getCityPopulation();

        assertThat(result).hasSize(2);
    }

    @Test
    void findEmployeeBySalary_Positive() {
        when(personRepository.getEmployeesBySalary(4000,6000))
                .thenReturn(List.of(modelMapper.map(e1,EmployeeDto.class)));

        Iterable<EmployeeDto> dtos = personService.findEmployeeBySalary(4000,6000);

        assertThat(dtos).hasSize(1);
        assertThat(dtos.iterator().next().getSalary()).isEqualTo(5000);
    }

    @Test
    void findAllChildren_Positive() {
        when(personRepository.findAllChildren()).thenReturn(List.of(c1,c2));

        Iterable<ChildDto> children = personService.findAllChildren();

        ChildDto childDto1 = children.iterator().next();
        assertThat(childDto1.getName()).isEqualTo("Tommy");
        assertThat(childDto1.getKindergarten()).isEqualTo("Sunshine");
        assertThat(childDto1.getAddress().getCity()).isEqualTo("NY");
    }

    // Негативные тесты
    @Test
    void removePersonById_NotFound() {
        when(personRepository.findById(10)).thenReturn(Optional.empty());
        assertThrows(PersonNotFoundException.class, () -> personService.removePersonById(10));
    }

    @Test
    void updatePersonName_NotFound() {
        when(personRepository.findById(10)).thenReturn(Optional.empty());
        assertThrows(PersonNotFoundException.class, () -> personService.updatePersonName(10,"Name"));
    }

    @Test
    void updatePersonAddress_NotFound() {
        when(personRepository.findById(10)).thenReturn(Optional.empty());
        assertThrows(PersonNotFoundException.class, () -> personService.updatePersonAddress(10,new AddressDto()));
    }
}
