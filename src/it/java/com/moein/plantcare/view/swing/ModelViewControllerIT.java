package com.moein.plantcare.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;

@RunWith(GUITestRunner.class)
public class ModelViewControllerIT extends AssertJSwingJUnitTestCase {

	private static final long TIMEOUT = 5000;

	private static final String DB_NAME = "plantcare-test";
	private static final String COLLECTION_NAME = "plant";

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	private MongoClient mongoClient;

	private FrameFixture window;
	private PlantController plantController;
	private PlantMongoRepository plantRepository;

	@Override
	protected void onSetUp() {
		mongoClient = MongoClients.create(mongo.getReplicaSetUrl());

		plantRepository = new PlantMongoRepository(mongoClient, DB_NAME, COLLECTION_NAME);

		for (Plant plant : plantRepository.findAll()) {
			plantRepository.delete(plant.getId());
		}

		window = new FrameFixture(robot(), GuiActionRunner.execute(() -> {
			PlantSwingView plantSwingView = new PlantSwingView();

			plantController = new PlantController(plantSwingView, plantRepository);

			plantSwingView.setPlantController(plantController);

			return plantSwingView;
		}));

		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	public void testAddPlant() {
		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-03");

		window.button(JButtonMatcher.withText("Add")).click();

		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS).untilAsserted(() -> {
			Plant retrievedPlant = plantRepository.findById("P001");

			assertThat(retrievedPlant).isNotNull();
			assertThat(retrievedPlant.getId()).isEqualTo("P001");
			assertThat(retrievedPlant.getName()).isEqualTo("Monstera");
			assertThat(retrievedPlant.getLocation()).isEqualTo("Living Room");
			assertThat(retrievedPlant.getWateringIntervalDays()).isEqualTo(7);
			assertThat(retrievedPlant.getLastWateredDate()).isEqualTo(LocalDate.of(2000, 1, 3));
		});
	}

	@Test
	public void testDeletePlant() {
		plantRepository.save(new Plant("P099", "Cactus", "Bedroom", 14, LocalDate.of(2000, 1, 5)));

		GuiActionRunner.execute(() -> plantController.allPlants());

		window.list("plantList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected")).click();

		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS)
				.untilAsserted(() -> assertThat(plantRepository.findById("P099")).isNull());
	}
}