package com.moein.plantcare.controller;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.moein.plantcare.view.PlantView;

public class PlantControllerIT {

	private static final String DB_NAME = "plantcare-test";
	private static final String COLLECTION_NAME = "plant";

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	@Mock
	private PlantView plantView;

	@Captor
	private ArgumentCaptor<List<Plant>> plantsCaptor;

	private AutoCloseable closeable;

	private MongoClient client;

	private PlantMongoRepository plantRepository;

	private PlantController plantController;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);

		client = MongoClients.create(mongo.getReplicaSetUrl());

		plantRepository = new PlantMongoRepository(client, DB_NAME, COLLECTION_NAME);

		for (Plant plant : plantRepository.findAll()) {
			plantRepository.delete(plant.getId());
		}

		plantController = new PlantController(plantView, plantRepository);
	}

	@After
	public void tearDown() throws Exception {
		try {
			client.close();
		} finally {
			closeable.close();
		}
	}

	@Test
	public void testAllPlants() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		plantRepository.save(plant);

		plantController.allPlants();

		verify(plantView).showAllPlants(plantsCaptor.capture());

		List<Plant> plants = plantsCaptor.getValue();

		assertEquals(1, plants.size());

		Plant retrievedPlant = plants.get(0);

		assertEquals("P001", retrievedPlant.getId());
		assertEquals("Monstera", retrievedPlant.getName());
		assertEquals("Living Room", retrievedPlant.getLocation());
		assertEquals(7, retrievedPlant.getWateringIntervalDays());
		assertEquals(LocalDate.of(2000, 1, 3), retrievedPlant.getLastWateredDate());
	}

	@Test
	public void testNewPlant() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		plantController.newPlant(plant);

		verify(plantView).plantAdded(same(plant));
	}

	@Test
	public void testDeletePlant() {
		Plant plantToDelete = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		plantRepository.save(plantToDelete);

		plantController.deletePlant(plantToDelete);

		verify(plantView).plantRemoved(same(plantToDelete));
	}
}