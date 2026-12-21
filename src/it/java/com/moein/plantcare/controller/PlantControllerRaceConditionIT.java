package com.moein.plantcare.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.bson.Document;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.moein.plantcare.view.PlantView;

public class PlantControllerRaceConditionIT {

	private static final String DB_NAME = "plantcare-test";
	private static final String COLLECTION_NAME = "plant";

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	@Mock
	private PlantView plantView;

	private PlantRepository plantRepository;

	private AutoCloseable closeable;

	private MongoClient client;

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);

		client = MongoClients.create(mongo.getReplicaSetUrl());

		MongoDatabase database = client.getDatabase(DB_NAME);

		database.drop();

		MongoCollection<Document> plantCollection = database.getCollection(COLLECTION_NAME);

		plantCollection.createIndex(Indexes.ascending("id"), new IndexOptions().unique(true));

		plantRepository = new PlantMongoRepository(client, DB_NAME, COLLECTION_NAME);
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
	public void testNewPlantConcurrent() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		List<Thread> threads = IntStream.range(0, 10).mapToObj(i -> new Thread(() -> {
			try {
				new PlantController(plantView, plantRepository).newPlant(plant);
			} catch (MongoWriteException e) {
				e.printStackTrace();
			}
		})).peek(t -> t.start()).collect(Collectors.toList());

		await().atMost(10, TimeUnit.SECONDS).until(() -> threads.stream().noneMatch(t -> t.isAlive()));

		assertThat(plantRepository.findAll()).containsExactly(plant);
	}
}