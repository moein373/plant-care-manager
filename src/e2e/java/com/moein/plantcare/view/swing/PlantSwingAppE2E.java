package com.moein.plantcare.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.swing.launcher.ApplicationLauncher.application;
import static org.assertj.swing.timing.Pause.pause;
import static org.assertj.swing.timing.Timeout.timeout;

import java.util.regex.Pattern;

import javax.swing.JFrame;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.assertj.swing.timing.Condition;
import org.bson.Document;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.MongoDBContainer;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.model.Filters;

@RunWith(GUITestRunner.class)
public class PlantSwingAppE2E extends AssertJSwingJUnitTestCase {

	private static final long TIMEOUT = 5000;

	private static final String DB_NAME = "plantcare-e2e-test";
	private static final String COLLECTION_NAME = "plants-e2e";

	private static final String PLANT_FIXTURE_1_ID = "P001";
	private static final String PLANT_FIXTURE_1_NAME = "Monstera";

	private static final String PLANT_FIXTURE_2_ID = "P002";
	private static final String PLANT_FIXTURE_2_NAME = "Cactus";

	@ClassRule
	public static final MongoDBContainer mongo = new MongoDBContainer("mongo:4.4.3");

	private MongoClient mongoClient;

	private FrameFixture window;

	@Override
	protected void onSetUp() {

		String containerHost = mongo.getHost();
		Integer mappedPort = mongo.getFirstMappedPort();

		mongoClient = MongoClients.create(mongo.getReplicaSetUrl());

		// Always start with an empty test database.
		mongoClient.getDatabase(DB_NAME).drop();

		// Add test fixtures directly to MongoDB.
		addTestPlantToDatabase(PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME, "Living Room", 7, "2000-01-03");

		addTestPlantToDatabase(PLANT_FIXTURE_2_ID, PLANT_FIXTURE_2_NAME, "Bedroom", 14, "2000-01-05");

		// Start the application through its main method.
		application("com.moein.plantcare.app.swing.PlantSwingApp").withArgs("--mongo-host=" + containerHost,
				"--mongo-port=" + mappedPort, "--db-name=" + DB_NAME, "--db-collection=" + COLLECTION_NAME).start();

		// Find the application window by its title.
		window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {

			@Override
			protected boolean isMatching(JFrame frame) {

				return "Plant Care Manager".equals(frame.getTitle()) && frame.isShowing();
			}
		}).using(robot());

		pause(new Condition("Initial plants to be shown") {
			@Override
			public boolean test() {
				return window.list("plantList").contents().length == 2;
			}
		}, timeout(TIMEOUT));
	}

	@Override
	protected void onTearDown() {

		if (mongoClient != null) {
			mongoClient.close();
		}
	}

	private void addTestPlantToDatabase(String id, String name, String location, int wateringIntervalDays,
			String lastWateredDate) {

		mongoClient.getDatabase(DB_NAME).getCollection(COLLECTION_NAME)
				.insertOne(new Document().append("id", id).append("name", name).append("location", location)
						.append("wateringIntervalDays", wateringIntervalDays)
						.append("lastWateredDate", lastWateredDate));
	}

	private void removeTestPlantFromDatabase(String id) {

		mongoClient.getDatabase(DB_NAME).getCollection(COLLECTION_NAME).deleteOne(Filters.eq("id", id));
	}

	@Test
	@GUITest
	public void testOnStartAllDatabaseElementsAreShown() {

		assertThat(window.list("plantList").contents()).hasSize(2)
				.anySatisfy(e -> assertThat(e).contains(PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME, "Living Room",
						"7 days", "2000-01-03"))
				.anySatisfy(e -> assertThat(e).contains(PLANT_FIXTURE_2_ID, PLANT_FIXTURE_2_NAME, "Bedroom", "14 days",
						"2000-01-05"));
	}

	@Test
	@GUITest
	public void testAddButtonSuccess() {

		window.textBox("idTextBox").enterText("P003");
		window.textBox("nameTextBox").enterText("Aloe Vera");
		window.textBox("locationTextBox").enterText("Kitchen");
		window.textBox("wateringIntervalTextBox").enterText("10");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-10");

		window.button(JButtonMatcher.withText("Add")).click();

		pause(new Condition("New plant to be shown") {
			@Override
			public boolean test() {
				return window.list("plantList").contents().length == 3;
			}
		}, timeout(TIMEOUT));

		assertThat(window.list("plantList").contents()).hasSize(3)
				.anySatisfy(e -> assertThat(e).contains("P003", "Aloe Vera", "Kitchen", "10 days", "2000-01-10"));
	}

	@Test
	@GUITest
	public void testAddButtonError() {

		window.textBox("idTextBox").enterText(PLANT_FIXTURE_1_ID);
		window.textBox("nameTextBox").enterText("Duplicate Plant");
		window.textBox("locationTextBox").enterText("Kitchen");
		window.textBox("wateringIntervalTextBox").enterText("10");
		window.textBox("lastWateredDateTextBox").enterText("2000-01-10");

		window.button(JButtonMatcher.withText("Add")).click();

		pause(new Condition("Error label to contain text") {
			@Override
			public boolean test() {
				return !window.label("errorMessageLabel").text().trim().isEmpty();
			}
		}, timeout(TIMEOUT));

		assertThat(window.label("errorMessageLabel").text()).contains("Already existing plant with id",
				PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME);
	}

	@Test
	@GUITest
	public void testDeleteButtonSuccess() {

		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));

		window.button(JButtonMatcher.withText("Delete Selected")).click();

		pause(new Condition("Selected plant to be removed") {
			@Override
			public boolean test() {
				return window.list("plantList").contents().length == 1;
			}
		}, timeout(TIMEOUT));

		assertThat(window.list("plantList").contents()).hasSize(1).noneMatch(e -> e.contains(PLANT_FIXTURE_1_NAME))
				.anySatisfy(e -> assertThat(e).contains(PLANT_FIXTURE_2_ID, PLANT_FIXTURE_2_NAME));
	}

	@Test
	@GUITest
	public void testDeleteButtonError() {

		// Select the plant in the GUI.
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));

		// Remove the selected plant directly from MongoDB.
		removeTestPlantFromDatabase(PLANT_FIXTURE_1_ID);

		// Attempt to delete the plant through the GUI.
		window.button(JButtonMatcher.withText("Delete Selected")).click();

		pause(new Condition("Error label to contain text") {
			@Override
			public boolean test() {
				return !window.label("errorMessageLabel").text().trim().isEmpty();
			}
		}, timeout(TIMEOUT));

		// Verify that the expected error is displayed.
		assertThat(window.label("errorMessageLabel").text()).contains("No existing plant with id", PLANT_FIXTURE_1_ID,
				PLANT_FIXTURE_1_NAME);
	}
}