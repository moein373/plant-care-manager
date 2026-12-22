package com.moein.plantcare.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.timing.Pause.pause;
import static org.assertj.swing.timing.Timeout.timeout;
import static org.awaitility.Awaitility.await;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.assertj.swing.timing.Condition;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

@RunWith(GUITestRunner.class)
public class PlantSwingViewIT extends AssertJSwingJUnitTestCase {

	private static final long TIMEOUT = 5000;

	private static final String DB_NAME = "plantcare-test";
	private static final String COLLECTION_NAME = "plant";

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient mongoClient;

	private FrameFixture window;
	private PlantSwingView plantSwingView;
	private PlantController plantController;
	private PlantMongoRepository plantRepository;

	@BeforeClass
	public static void setupServer() {
		server = new MongoServer(new MemoryBackend());
		serverAddress = server.bind();
	}

	@AfterClass
	public static void shutdownServer() {
		server.shutdown();
	}

	@Override
	protected void onSetUp() {
		mongoClient = MongoClients.create("mongodb://localhost:" + serverAddress.getPort());

		plantRepository = new PlantMongoRepository(mongoClient, DB_NAME, COLLECTION_NAME);

		for (Plant plant : plantRepository.findAll()) {
			plantRepository.delete(plant.getId());
		}

		GuiActionRunner.execute(() -> {
			plantSwingView = new PlantSwingView();

			plantController = new PlantController(plantSwingView, plantRepository);

			plantSwingView.setPlantController(plantController);

			return plantSwingView;
		});

		window = new FrameFixture(robot(), plantSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	@GUITest
	public void testAllPlants() {
		Plant plant1 = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		Plant plant2 = new Plant("P002", "Cactus", "Bedroom", 14, LocalDate.of(2000, 1, 5));

		plantRepository.save(plant1);
		plantRepository.save(plant2);

		GuiActionRunner.execute(() -> plantController.allPlants());

		assertThat(window.list("plantList").contents()).containsExactly(plant1.toString(), plant2.toString());
	}

	@Test
	@GUITest
	public void testAddButtonSuccess() {
		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-03");

		window.button(JButtonMatcher.withText("Add")).click();

		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(
						new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3)).toString()));
	}

	@Test
	@GUITest
	public void testAddButtonError() {
		Plant existingPlant = new Plant("P001", "Cactus", "Bedroom", 14, LocalDate.of(2000, 1, 5));

		plantRepository.save(existingPlant);

		window.textBox("idTextBox").enterText("P001");
		window.textBox("nameTextBox").enterText("Monstera");
		window.textBox("locationTextBox").enterText("Living Room");
		window.textBox("wateringIntervalTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-03");

		window.button(JButtonMatcher.withText("Add")).click();

		pause(new Condition("Error label to contain text") {
			@Override
			public boolean test() {
				return !window.label("errorMessageLabel").text().trim().isEmpty();
			}
		}, timeout(TIMEOUT));

		assertThat(window.list("plantList").contents()).isEmpty();

		window.label("errorMessageLabel").requireText("Already existing plant with id P001: " + existingPlant);
	}

	@Test
	@GUITest
	public void testDeleteButtonSuccess() {
		GuiActionRunner.execute(() -> plantController
				.newPlant(new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3))));

		window.list("plantList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected")).click();

		await().atMost(TIMEOUT, TimeUnit.MILLISECONDS)
				.untilAsserted(() -> assertThat(window.list("plantList").contents()).isEmpty());
	}

	@Test
	@GUITest
	public void testDeleteButtonError() {
		Plant plant = new Plant("P001", "Monstera", "Living Room", 7, LocalDate.of(2000, 1, 3));

		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));

		window.list("plantList").selectItem(0);

		window.button(JButtonMatcher.withText("Delete Selected")).click();

		pause(new Condition("Error label to contain text") {
			@Override
			public boolean test() {
				return !window.label("errorMessageLabel").text().trim().isEmpty();
			}
		}, timeout(TIMEOUT));

		assertThat(window.list("plantList").contents()).containsExactly(plant.toString());

		window.label("errorMessageLabel").requireText("No existing plant with id P001: " + plant);
	}
}