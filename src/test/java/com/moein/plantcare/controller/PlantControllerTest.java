package com.moein.plantcare.controller;

import static java.util.Arrays.asList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.ignoreStubs;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.DuplicatePlantIdException;
import com.moein.plantcare.repository.PlantRepository;
import com.moein.plantcare.view.PlantView;

public class PlantControllerTest {

	@Mock
	private PlantRepository plantRepository;

	@Mock
	private PlantView plantView;

	@InjectMocks
	private PlantController plantController;

	private AutoCloseable closeable;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}

	@Test
	public void testAllPlants() {
		List<Plant> plants = asList(new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3)));

		when(plantRepository.findAll()).thenReturn(plants);

		plantController.allPlants();

		verify(plantView).showAllPlants(same(plants));
	}

	@Test
	public void testNewPlantWhenPlantDoesNotAlreadyExist() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		when(plantRepository.findById("P001")).thenReturn(null);

		plantController.newPlant(plant);

		InOrder inOrder = inOrder(plantRepository, plantView);

		inOrder.verify(plantRepository).save(same(plant));
		inOrder.verify(plantView).plantAdded(same(plant));
	}

	@Test
	public void testNewPlantWhenPlantAlreadyExists() {
		Plant plantToAdd = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		Plant existingPlant = new Plant("P001", "Cactus", "Bedroom", 14, LocalDate.of(2000, 1, 4));

		when(plantRepository.findById("P001")).thenReturn(existingPlant);

		plantController.newPlant(plantToAdd);

		verify(plantView).showError(eq("Already existing plant with id P001"), same(existingPlant));

		verifyNoMoreInteractions(ignoreStubs(plantRepository));
	}

	@Test
	public void testNewPlantWhenSaveThrowsDuplicatePlantIdException() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		when(plantRepository.findById("P001")).thenReturn(null);

		doThrow(new DuplicatePlantIdException(new RuntimeException())).when(plantRepository).save(same(plant));

		plantController.newPlant(plant);

		verify(plantView).showError(eq("Already existing plant with id P001"), same(plant));

		verifyNoMoreInteractions(plantView);
	}

	@Test
	public void testDeletePlantWhenPlantExists() {
		Plant plantToDelete = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		when(plantRepository.findById("P001")).thenReturn(plantToDelete);

		plantController.deletePlant(plantToDelete);

		InOrder inOrder = inOrder(plantRepository, plantView);

		inOrder.verify(plantRepository).delete("P001");
		inOrder.verify(plantView).plantRemoved(same(plantToDelete));
	}

	@Test
	public void testDeletePlantWhenPlantDoesNotExist() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		when(plantRepository.findById("P001")).thenReturn(null);

		plantController.deletePlant(plant);

		verify(plantView).showError(eq("No existing plant with id P001"), same(plant));

		verifyNoMoreInteractions(ignoreStubs(plantRepository));
	}
}